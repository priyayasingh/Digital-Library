<div align="center">

<img src="https://images.unsplash.com/photo-1507842217343-583bb7270b66?w=1200&h=400&fit=crop" width="100%" alt="Library"/>

# 📚 DIGITAL LIBRARY

### Your Library, Digitally Connected.

**A Smart Library Management System with Automated Fine Calculation**

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-005F0F?style=for-the-badge&logo=thymeleaf&logoColor=white)

**✨ Simplifying library operations through technology.**

</div>

---

## 🌟 About The Project

Managing a library involves handling books, students, issue records, return dates and overdue fines.

**Digital Library** is a web-based application developed using Java Spring Boot that simplifies everyday library operations through a centralized digital platform.

It helps librarians manage books and students, track issued books, process returns and automatically calculate overdue fines.

---

## 🚀 Key Features

| Feature | Description |
|---|---|
| 📚 Book Management | Add, view and manage library books. |
| 👨‍🎓 Student Management | Maintain student information. |
| 📖 Book Issuing | Record book issue details and dates. |
| ↩️ Book Returns | Process returns and calculate overdue fines. |
| 💰 Fine Calculator | Calculate fines at ₹5 per overdue day. |
| 📋 Library History | Maintain library transaction records. |

---

## 🛠️ Technology Stack

| Technology | Purpose |
|---|---|
| ☕ Java | Core programming language |
| 🍃 Spring Boot | Backend framework |
| 📦 Maven | Dependency management |
| 🌱 Thymeleaf | Dynamic HTML rendering |
| 🎨 HTML & CSS | Frontend |
| 🐘 PostgreSQL | Relational database |
| ⚡ Supabase | Hosted PostgreSQL |
| ☁️ Render | Application deployment |

---

## ⚙️ How It Works

```mermaid
flowchart TD
    A[📚 Add Book] --> B[👨‍🎓 Register Student]
    B --> C[📖 Issue Book]
    C --> D[↩️ Return Book]
    D --> E[💰 Calculate Fine]
    E --> F[📋 Update Library Records]
```

---

## 💰 Smart Fine Calculation

The application follows a simple fine calculation rule:

### Fine = Overdue Days × ₹5

**Example:** If a student returns a book 4 days late:

`4 × ₹5 = ₹20`

The applicable overdue fine is calculated during the return process.

---

## 🏗️ System Architecture

```mermaid
flowchart TD
    A[👤 User] --> B[🌐 Browser]
    B --> C[Spring Boot Application]
    C --> D[Controller Layer]
    D --> E[Service Layer]
    E --> F[Repository Layer]
    F --> G[(Supabase PostgreSQL)]
    H[Render Hosting] -.-> C
```

---

## 📸 Application Screenshots

Add actual screenshots of your running application to the `screenshots` folder.

<div align="center">

| Dashboard | Book Management |
|:---:|:---:|
| ![Dashboard](screenshots/dashboard.png) | ![Books](screenshots/books.png) |

| Student Management | Issue & Return |
|:---:|:---:|
| ![Students](screenshots/students.png) | ![Issue Return](screenshots/issue-return.png) |

| Fine Calculator | Library History |
|:---:|:---:|
| ![Fine Calculator](screenshots/fine-calculator.png) | ![Library History](screenshots/history.png) |

</div>

---

## 💻 Getting Started

### Prerequisites

- Java 21
- Maven
- Git
- IntelliJ IDEA or VS Code

### 1. Clone the Repository

```bash
git clone https://github.com/priyayasingh/Digital-Library.git
```

### 2. Navigate to the Project

```bash
cd Digital-Library
```

### 3. Configure the Database

Configure your PostgreSQL connection using environment variables or your application configuration.

Keep your database credentials private.

### 4. Run the Application

```bash
mvn spring-boot:run
```

### 5. Open in Browser

`http://localhost:8080`

---

## ☁️ Deployment

| Platform | Purpose |
|---|---|
| Render | Spring Boot application hosting |
| Supabase | PostgreSQL database hosting |

---

## 🔮 Future Enhancements

- 📧 Email notifications for overdue books.
- 🔍 Advanced book search.
- 📊 Library analytics dashboard.
- 🔐 Role-based authentication.
- 📱 Improved mobile experience.
- 📄 Downloadable fine receipts.
- 📷 Barcode-based book management.

---

## 🎓 Learning Outcomes

- Java application development.
- Spring Boot architecture.
- Database connectivity using PostgreSQL.
- CRUD operations.
- MVC architecture.
- Frontend and backend integration.
- Application deployment.
- Real-world problem solving.

---

## 👩‍💻 Development Team

<div align="center">

### Built with ☕ Java and 💙 teamwork

| Priya Singh | Riddhima Dwivedi | Preet Bhagat |
|:---:|:---:|:---:|
| Developer | Developer | Developer |
| CSE | CSE | CSE |

</div>

---

<div align="center">

### ✨ DIGITAL LIBRARY

*Making Library Management Smarter, Simpler and More Efficient.*

⭐ If you like this project, consider giving it a star!

</div>
