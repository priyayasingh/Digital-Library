package com.library.digital_library.migration;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import org.sqlite.SQLiteConfig;

@Component
@ConditionalOnProperty(name = "app.migration.enabled", havingValue = "true")
public class SqliteToPostgresMigrationRunner implements ApplicationRunner {

    private static final Logger logger = LoggerFactory.getLogger(SqliteToPostgresMigrationRunner.class);

    private static final List<String> TABLE_ORDER =
            List.of("students", "books", "book_issues", "library_records");

    private static final Map<String, List<String>> COLUMNS = Map.of(
            "students", List.of("id", "name", "usn", "department"),
            "books", List.of("id", "title", "author", "isbn", "total_copies", "available_copies"),
            "book_issues", List.of(
                    "id", "student_id", "book_id", "issue_date", "due_date",
                    "actual_return_date", "returned", "late_days", "fine"),
            "library_records", List.of(
                    "id", "student_id", "student_name", "book_id", "book_title",
                    "issue_date", "due_date", "return_date", "late_days", "fine"));

    private static final Map<String, Set<String>> DATE_COLUMNS = Map.of(
            "book_issues", Set.of("issue_date", "due_date", "actual_return_date"),
            "library_records", Set.of("issue_date", "due_date", "return_date"));

    private static final Map<String, String> UNIQUE_COLUMNS =
            Map.of("books", "isbn", "students", "usn");

    private final DataSource dataSource;
    private final Path sqlitePath;

    public SqliteToPostgresMigrationRunner(
            DataSource dataSource,
            @Value("${SQLITE_DB_PATH:digitallibrary.db}") String sqlitePath) {
        this.dataSource = dataSource;
        this.sqlitePath = Path.of(sqlitePath).toAbsolutePath().normalize();
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (!Files.isRegularFile(sqlitePath)) {
            throw new IllegalStateException("SQLite source database not found: " + sqlitePath);
        }

        SQLiteConfig sqliteConfig = new SQLiteConfig();
        sqliteConfig.setReadOnly(true);

        try (Connection source = DriverManager.getConnection(
                     "jdbc:sqlite:" + sqlitePath, sqliteConfig.toProperties());
                Connection target = dataSource.getConnection()) {
            if (!"PostgreSQL".equalsIgnoreCase(target.getMetaData().getDatabaseProductName())) {
                throw new IllegalStateException("Migration target must be PostgreSQL.");
            }

            Map<String, List<Object[]>> sourceRows = readSourceRows(source);
            Map<String, Integer> inserted = new HashMap<>();
            Map<String, Integer> alreadyMatching = new HashMap<>();
            TABLE_ORDER.forEach(table -> {
                inserted.put(table, 0);
                alreadyMatching.put(table, 0);
            });

            target.setAutoCommit(false);
            try {
                validateTargetSchema(target);

                for (String table : TABLE_ORDER) {
                    for (Object[] row : sourceRows.get(table)) {
                        if (insertOrConfirm(target, table, row)) {
                            inserted.compute(table, (key, value) -> value + 1);
                        } else {
                            alreadyMatching.compute(table, (key, value) -> value + 1);
                        }
                    }
                }

                verifyTargetRows(target, sourceRows);
                synchronizeSequences(target);
                target.commit();
            } catch (Exception exception) {
                try {
                    target.rollback();
                } catch (SQLException rollbackFailure) {
                    exception.addSuppressed(rollbackFailure);
                }
                throw exception;
            }

            int total = 0;
            for (String table : TABLE_ORDER) {
                int count = sourceRows.get(table).size();
                total += count;
                logger.info(
                        "Migration verified: table={}, source={}, inserted={}, alreadyMatching={}",
                        table, count, inserted.get(table), alreadyMatching.get(table));
            }
            logger.info("Migration verified successfully: {} of {} source records.", total, total);
        }
    }

    private Map<String, List<Object[]>> readSourceRows(Connection source) throws SQLException {
        try (Statement statement = source.createStatement();
                ResultSet foreignKeyErrors = statement.executeQuery("PRAGMA foreign_key_check")) {
            if (foreignKeyErrors.next()) {
                throw new SQLException("SQLite source contains a foreign-key violation.");
            }
        }

        Map<String, List<Object[]>> rowsByTable = new LinkedHashMap<>();
        for (String table : TABLE_ORDER) {
            List<String> columns = COLUMNS.get(table);
            String sql = "SELECT " + quotedColumns(columns) + " FROM \"" + table + "\" ORDER BY id";
            List<Object[]> rows = new ArrayList<>();
            try (Statement statement = source.createStatement();
                    ResultSet resultSet = statement.executeQuery(sql)) {
                while (resultSet.next()) {
                    Object[] row = new Object[columns.size()];
                    for (int index = 0; index < columns.size(); index++) {
                        String column = columns.get(index);
                        Object value = resultSet.getObject(index + 1);
                        if (value != null && DATE_COLUMNS.getOrDefault(table, Set.of()).contains(column)) {
                            value = Date.valueOf(value.toString().substring(0, 10));
                        } else if ("book_issues".equals(table) && "returned".equals(column)) {
                            value = resultSet.getBoolean(index + 1);
                        }
                        row[index] = value;
                    }
                    rows.add(row);
                }
            }
            rowsByTable.put(table, rows);
        }
        return rowsByTable;
    }

    private boolean insertOrConfirm(Connection target, String table, Object[] sourceRow)
            throws SQLException {
        List<String> columns = COLUMNS.get(table);
        String selection = "SELECT " + quotedColumns(columns) + " FROM \"" + table + "\" WHERE id = ?";
        try (PreparedStatement query = target.prepareStatement(selection)) {
            query.setObject(1, sourceRow[0]);
            try (ResultSet existing = query.executeQuery()) {
                if (existing.next()) {
                    if (!rowsMatch(table, columns, sourceRow, existing)) {
                        throw new SQLException(
                                "Conflicting PostgreSQL record; table=" + table + ", id=" + sourceRow[0]);
                    }
                    return false;
                }
            }
        }

        String uniqueColumn = UNIQUE_COLUMNS.get(table);
        if (uniqueColumn != null) {
            Object uniqueValue = sourceRow[columns.indexOf(uniqueColumn)];
            try (PreparedStatement query = target.prepareStatement(
                    "SELECT id FROM \"" + table + "\" WHERE \"" + uniqueColumn + "\" = ?")) {
                query.setObject(1, uniqueValue);
                try (ResultSet conflict = query.executeQuery()) {
                    if (conflict.next()) {
                        throw new SQLException(
                                "Conflicting unique value in PostgreSQL; table=" + table
                                        + ", column=" + uniqueColumn + ", id=" + conflict.getObject(1));
                    }
                }
            }
        }

        String placeholders = String.join(", ", java.util.Collections.nCopies(columns.size(), "?"));
        String insert = "INSERT INTO \"" + table + "\" (" + quotedColumns(columns)
                + ") VALUES (" + placeholders + ")";
        try (PreparedStatement statement = target.prepareStatement(insert)) {
            for (int index = 0; index < sourceRow.length; index++) {
                statement.setObject(index + 1, sourceRow[index]);
            }
            statement.executeUpdate();
        }
        return true;
    }

    private void validateTargetSchema(Connection target) throws SQLException {
        DatabaseMetaData metadata = target.getMetaData();
        String schema = target.getSchema();
        for (String table : TABLE_ORDER) {
            Set<String> actualColumns = new HashSet<>();
            try (ResultSet columns = metadata.getColumns(target.getCatalog(), schema, table, null)) {
                while (columns.next()) {
                    actualColumns.add(columns.getString("COLUMN_NAME"));
                }
            }
            if (!actualColumns.containsAll(COLUMNS.get(table))) {
                throw new SQLException(
                        "PostgreSQL table is missing required columns: " + table
                                + ". Start the application once against PostgreSQL, then rerun.");
            }

            boolean hasIdPrimaryKey = false;
            try (ResultSet keys = metadata.getPrimaryKeys(target.getCatalog(), schema, table)) {
                while (keys.next()) {
                    hasIdPrimaryKey |= "id".equalsIgnoreCase(keys.getString("COLUMN_NAME"));
                }
            }
            if (!hasIdPrimaryKey) {
                throw new SQLException("PostgreSQL table is missing its id primary key: " + table);
            }
        }

        validateUniqueIndex(metadata, target, schema, "books", "isbn");
        validateUniqueIndex(metadata, target, schema, "students", "usn");
        Set<String> issueRelationships = new HashSet<>();
        try (ResultSet keys = metadata.getImportedKeys(target.getCatalog(), schema, "book_issues")) {
            while (keys.next()) {
                issueRelationships.add(
                        keys.getString("FKCOLUMN_NAME") + "->"
                                + keys.getString("PKTABLE_NAME") + "."
                                + keys.getString("PKCOLUMN_NAME"));
            }
        }
        if (!issueRelationships.contains("student_id->students.id")
                || !issueRelationships.contains("book_id->books.id")) {
            throw new SQLException("PostgreSQL book_issues table is missing student/book relationships.");
        }
    }

    private void validateUniqueIndex(
            DatabaseMetaData metadata, Connection target, String schema, String table, String column)
            throws SQLException {
        try (ResultSet indexes = metadata.getIndexInfo(target.getCatalog(), schema, table, true, false)) {
            while (indexes.next()) {
                if (column.equalsIgnoreCase(indexes.getString("COLUMN_NAME"))) {
                    return;
                }
            }
        }
        throw new SQLException(
                "PostgreSQL table is missing the required unique constraint: " + table + "." + column);
    }

    private void verifyTargetRows(
            Connection target, Map<String, List<Object[]>> sourceRows) throws SQLException {
        for (String table : TABLE_ORDER) {
            List<String> columns = COLUMNS.get(table);
            String sql = "SELECT " + quotedColumns(columns) + " FROM \"" + table + "\" WHERE id = ?";
            try (PreparedStatement query = target.prepareStatement(sql)) {
                for (Object[] sourceRow : sourceRows.get(table)) {
                    query.setObject(1, sourceRow[0]);
                    try (ResultSet resultSet = query.executeQuery()) {
                        if (!resultSet.next() || !rowsMatch(table, columns, sourceRow, resultSet)) {
                            throw new SQLException(
                                    "PostgreSQL verification failed; table=" + table + ", id=" + sourceRow[0]);
                        }
                    }
                }
            }
        }
    }

    private boolean rowsMatch(
            String table, List<String> columns, Object[] sourceRow, ResultSet targetRow)
            throws SQLException {
        for (int index = 0; index < columns.size(); index++) {
            if (!Objects.equals(
                    comparableValue(table, columns.get(index), sourceRow[index]),
                    comparableValue(table, columns.get(index), targetRow.getObject(index + 1)))) {
                return false;
            }
        }
        return true;
    }

    private Object comparableValue(String table, String column, Object value) {
        if (value == null) {
            return null;
        }
        if (DATE_COLUMNS.getOrDefault(table, Set.of()).contains(column)) {
            return value instanceof Date ? value : Date.valueOf(value.toString().substring(0, 10));
        }
        if ("book_issues".equals(table) && "returned".equals(column)) {
            return value instanceof Boolean ? value : ((Number) value).intValue() != 0;
        }
        if (value instanceof Number number) {
            return number.longValue();
        }
        return value;
    }

    private void synchronizeSequences(Connection target) throws SQLException {
        for (String table : TABLE_ORDER) {
            long maximumId;
            try (Statement statement = target.createStatement();
                    ResultSet resultSet = statement.executeQuery(
                            "SELECT COALESCE(MAX(id), 0) FROM \"" + table + "\"")) {
                resultSet.next();
                maximumId = resultSet.getLong(1);
            }

            String sequenceName;
            try (PreparedStatement statement = target.prepareStatement(
                    "SELECT pg_get_serial_sequence(current_schema() || '.' || ?, 'id')")) {
                statement.setString(1, table);
                try (ResultSet resultSet = statement.executeQuery()) {
                    resultSet.next();
                    sequenceName = resultSet.getString(1);
                }
            }
            if (sequenceName == null) {
                throw new SQLException("PostgreSQL id sequence not found for table: " + table);
            }

            try (PreparedStatement statement = target.prepareStatement(
                    "SELECT setval(?::regclass, ?, ?)")) {
                statement.setString(1, sequenceName);
                statement.setLong(2, Math.max(maximumId, 1));
                statement.setBoolean(3, maximumId > 0);
                statement.executeQuery().close();
            }
        }
    }

    private String quotedColumns(List<String> columns) {
        return columns.stream().map(column -> "\"" + column + "\"")
                .collect(java.util.stream.Collectors.joining(", "));
    }
}
