CREATE TABLE IF NOT EXISTS books (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(255) NOT NULL,
    isbn VARCHAR(255) NOT NULL UNIQUE,
    total_copies INTEGER NOT NULL CHECK (total_copies >= 1),
    available_copies INTEGER NOT NULL CHECK (available_copies >= 0)
);

CREATE TABLE IF NOT EXISTS students (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name VARCHAR(255) NOT NULL,
    usn VARCHAR(255) NOT NULL UNIQUE,
    department VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS library_records (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    student_id VARCHAR(255) NOT NULL,
    student_name VARCHAR(255) NOT NULL,
    book_id VARCHAR(255) NOT NULL,
    book_title VARCHAR(255) NOT NULL,
    issue_date DATE NOT NULL,
    due_date DATE NOT NULL,
    return_date DATE NOT NULL,
    late_days BIGINT NOT NULL CHECK (late_days >= 0),
    fine BIGINT NOT NULL CHECK (fine >= 0)
);

CREATE TABLE IF NOT EXISTS book_issues (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    student_id INTEGER NOT NULL,
    book_id INTEGER NOT NULL,
    issue_date DATE NOT NULL,
    due_date DATE NOT NULL,
    actual_return_date DATE,
    returned BOOLEAN NOT NULL DEFAULT FALSE,
    late_days BIGINT NOT NULL DEFAULT 0 CHECK (late_days >= 0),
    fine BIGINT NOT NULL DEFAULT 0 CHECK (fine >= 0),
    FOREIGN KEY (student_id) REFERENCES students(id),
    FOREIGN KEY (book_id) REFERENCES books(id)
);
