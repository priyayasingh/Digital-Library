<div align="center">

# 📚 DIGITAL LIBRARY

### Your Library, Digitally Connected.

A Smart Library Management System with Automated Fine Calculation.

<br>

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-005F0F?style=for-the-badge&logo=thymeleaf&logoColor=white)

<br>

**✨ Simplifying library operations through technology.**

</div>

---

## 🌟 About The Project

Managing a library involves handling books, students, issue records, return dates and overdue fines. Managing these activities manually can be time-consuming and inefficient.

**Digital Library** is a web-based application developed using Java Spring Boot that simplifies everyday library operations through a centralized digital platform.

It helps librarians manage books and students, track issued books, process returns and automatically calculate overdue fines.

The application uses PostgreSQL for persistent data storage and is deployed using Render.

---

## 🚀 Key Features

| Feature | Description |
|:---|:---|
| 📚 **Book Management** | Add, view and manage library books. |
| 👨‍🎓 **Student Management** | Maintain student information and records. |
| 📖 **Book Issuing** | Record book issue details and dates. |
| ↩️ **Book Returns** | Process returns and calculate overdue fines. |
| 💰 **Fine Calculator** | Automatically calculate fines at ₹5 per overdue day. |
| 📋 **Library History** | Maintain records of library transactions. |

---

## 🛠️ Tech Stack

| Technology | Purpose |
|:---|:---|
| Java | Core programming language |
| Spring Boot | Backend application framework |
| Maven | Dependency management and build tool |
| Thymeleaf | Dynamic HTML rendering |
| HTML & CSS | Frontend structure and styling |
| PostgreSQL | Relational database |
| Supabase | Hosted PostgreSQL database |
| Render | Application deployment |

---

## ⚙️ How It Works

```text
       📚 DIGITAL LIBRARY

              │
              ▼
       Manage Books
              │
              ▼
       Register Students
              │
              ▼
        Issue Books
              │
              ▼
        Return Books
              │
              ▼
      Calculate Fine
              │
              ▼
      Update Library Records
```

### 💰 Fine Calculation

The application follows a simple fine calculation rule:

**Fine = Number of Overdue Days × ₹5**

Example:

If a student returns a book 4 days after the due date:

`4 × ₹5 = ₹20`

The application calculates the applicable overdue fine during the return process.

---

## 🏗️ System Architecture

The application follows a layered architecture:

```mermaid
flowchart TD
    A[👤 User] --> B[🌐 Browser]
    B --> C[Spring Boot Application]
    C --> D[Controller Layer]
    D --> E[Service Layer]
    E --> F[Repository Layer]
    F --> G[(PostgreSQL Database)]
    H[Render Hosting] -.-> C
    I[Supabase] -.-> G
```

---

## 📸 Application Preview

Screenshots of the application will be added here.

| Dashboard | Book Management |
|:---:|:---:|
| Add dashboard screenshot | Add books screenshot |

| Student Management | Issue & Return |
|:---:|:---:|
| Add students screenshot | Add issue/return screenshot |

| Fine Calculator | Library History |
|:---:|:---:|
| Add fine calculator screenshot | Add history screenshot |

---

## 💻 Getting Started

Follow these steps to run the project locally.

### Prerequisites

Make sure you have installed:

- Java 21
- Maven
- Git
- An IDE such as IntelliJ IDEA or VS Code

### 1. Clone the Repository

```bash
git clone https://github.com/priyayasingh/Digital-Library.git
```

### 2. Navigate to the Project

```bash
cd Digital-Library
```

### 3. Configure Database

Configure your PostgreSQL database connection in the application configuration.

Keep database credentials private and use environment variables for sensitive information.

### 4. Run the Application

```bash
mvn spring-boot:run
```

### 5. Open in Browser

```text
http://localhost:8080
```

---

## ☁️ Deployment

The application uses:

- **Render** – Hosting the Spring Boot application.
- **Supabase** – PostgreSQL database hosting.

The deployed application connects to the hosted database to maintain persistent library records.

---

## 🔮 Future Enhancements

Some ideas for future development:

- 📧 Email notifications for overdue books.
- 🔍 Advanced book search and filtering.
- 📊 Library analytics dashboard.
- 🔐 Role-based authentication.
- 📱 Improved mobile experience.
- 📄 Downloadable fine receipts.
- 📷 Barcode-based book management.

---

## 🎓 Learning Outcomes

Through this project, we explored:

- Java application development.
- Spring Boot architecture.
- Database connectivity using PostgreSQL.
- CRUD operations.
- MVC architecture.
- Backend and frontend integration.
- Application deployment.
- Real-world problem solving.

---

## 👩‍💻 Developer

<div align="center">

### Priya Singh , Riddhima dwivedi and Preet bhagat

Computer Science & Engineering

**Built with ☕ Java and 💙 passion for technology.**

[![GitHub](https://img.shields.io/badge/GitHub-priyayasingh-181717?style=for-the-badge&logo=github)](https://github.com/priyayasingh)

</div>

---

<div align="center">

### ✨ DIGITAL LIBRARY

**Making Library Management Smarter, Simpler and More Efficient.**

⭐ If you find this project interesting, consider giving the repository a star!

</div>
