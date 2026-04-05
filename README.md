# 📚 Library Management REST API

A backend service for managing books, clients, and borrowing operations in a library system.

The focus of this project is on **clean design, proper domain modeling, and handling real-world scenarios such as validation and concurrent access**.

## 🚀 Key Features

* Manage books (add, remove, list)
* Register clients
* Borrow and return books with validation checks
* Track borrowing history using a dedicated `BorrowRecord` entity
* Role-based access control (`LIBRARIAN`, `CLIENT`)
* Basic authentication using Spring Security (in-memory users)
* Uses H2 in-memory database for simple setup and local development
* Basic concurrency handling using optimistic locking (`@Version`)

---

## 🛠️ Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language** | Java 17 |
| **Framework** | Spring Boot 3.2.x |
| **Persistence** | Spring Data JPA / Hibernate |
| **Database** | H2 (In-Memory) |
| **Documentation** | SpringDoc OpenAPI / Swagger UI |
| **Testing** | JUnit 5 + Mockito |

---

## 📦 Getting Started

### Prerequisites
- **JDK 17** or higher
- **Gradle** (Uses included wrapper)

### 1. Environment Setup
The application uses environment variables for initial user bootstrapping. Create your local configuration:

```bash
# macOS / Linux
cp .env.example .env

# Windows (PowerShell)
copy .env.example .env
```

> [!IMPORTANT]
> **Edit your `.env` file!** Set the `APP_DEFAULT_...` values. These are used by the `DataInitializer` on the first run to create your administrator and test client accounts.

### 2. Run the Application
You must build the project before running it:

```powershell
# Windows (PowerShell) — load .env into this process, then build and run
Get-Content .env |
    Where-Object { $_ -and -not $_.StartsWith('#') } |
    ForEach-Object {
        $parts = $_ -split('=',2)
        [System.Environment]::SetEnvironmentVariable($parts[0].Trim(), $parts[1].Trim(), 'Process')
    }
.\gradlew.bat build
.\gradlew.bat bootRun
```

```bash
# macOS / Linux — load .env into this shell, then build and run
# edit .env to set values
set -a
source .env
set +a
./gradlew build
./gradlew bootRun
```

---

## 📑 API Overview

### Default Credentials (from .env)
| Role | Recommended Username | Role Details |
| :--- | :--- | :--- |
| **LIBRARIAN** | `librarian_user` | Full inventory and history control. |
| **CLIENT** | `alice_client` | Can borrow/return available books. |

### Core Endpoints

#### 👤 Users & Clients
- `POST /clients` — Register a new account (**Public**)
- `GET /clients` — List all registered clients (**Librarian Only**)

#### 📚 Book Management
- `GET /books` — List all available books
- `GET /books/{id}` — View specific book details
- `POST /books` — Add new stock (**Librarian Only**)
- `DELETE /books/{id}?quantity=X` — Full or partial removal (**Librarian Only**)

#### 📖 Borrowing Operations
- `POST /books/{id}/borrow` — Borrow a copy (**Client Only**)
- `POST /books/{id}/return` — Return a previously borrowed copy (**Client Only**)
- `GET /borrow/history` — Global borrowing audit log (**Librarian Only**)

---

## 🔍 Useful Tools

- **Swagger UI**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **H2 Console**: [http://localhost:8080/h2-console](http://localhost:8080/h2-console)
    - **JDBC URL**: `jdbc:h2:mem:library`
    - **Username**: `sa` (default password is empty)

---

## ✅ Testing
Run the comprehensive JUnit 5 / Mockito test suite:
```bash
./gradlew test
```
