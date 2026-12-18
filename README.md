# Library Automation System

A console-based Library Automation System built with Java, demonstrating core Object-Oriented Programming (OOP) principles, Generics, Collections, Custom Exception Handling, File I/O persistence, and Multi-Threading concurrency control.

## Features

- **Book Management:** Add, remove, update, list, and search books by title or author.
- **Member Management:** Register and list members with role-based borrowing limits (`Student`: 3 books, `Academic`: 5 books).
- **Borrow & Return System:** Prevent double-borrowing of unavailable books, enforce member borrow limits, and track borrowed books per member.
- **Data Persistence (File I/O):** Automatically loads saved books and members from `data/books.txt` and `data/members.txt` on startup and saves changes on exit.
- **Custom Exception Handling:** Dedicated checked exceptions for missing books/members, unavailable items, and exceeded borrow limits.
- **Concurrent Borrowing Simulation (Bonus):** Multi-threaded simulation using `CountDownLatch` and `synchronized` methods to demonstrate thread-safe borrowing and race condition prevention.

## Architecture & Java Concepts

| Concept | Implementation |
| :--- | :--- |
| **Encapsulation** | Private fields with validated getters/setters in `Book` and `Member`. |
| **Abstract Class & Inheritance** | `Member` abstract base class extended by `StudentMember` and `AcademicMember`. |
| **Polymorphism** | Dynamic dispatch for `getMaxBorrowLimit()` and `getMemberType()` across member types. |
| **Interfaces** | `Borrowable` contract for borrowable items and `Repository<T>` for data storage. |
| **Generics & Collections** | `InMemoryRepository<T>` backed by `LinkedHashMap` and `ArrayList`. |
| **Composition** | `Library` composes `Repository<Book>`, `Repository<Member>`, and `FileManager`. |
| **Exception Handling** | `BookNotFoundException`, `MemberNotFoundException`, `BookNotAvailableException`, `BorrowLimitExceededException`. |
| **File I/O** | `BufferedReader` and `BufferedWriter` with `try-with-resources` in `FileManager`. |
| **Concurrency** | `synchronized` borrow/return methods tested via `Thread` and `CountDownLatch`. |

## Project Structure

```text
library-automation-system/
├── src/
│   ├── AcademicMember.java
│   ├── Book.java
│   ├── BookNotAvailableException.java
│   ├── BookNotFoundException.java
│   ├── Borrowable.java
│   ├── BorrowLimitExceededException.java
│   ├── FileManager.java
│   ├── InMemoryRepository.java
│   ├── Library.java
│   ├── Main.java
│   ├── Member.java
│   ├── MemberNotFoundException.java
│   ├── Repository.java
│   └── StudentMember.java
├── .gitignore
└── README.md
```

## Getting Started

### Prerequisites
- Java Development Kit (JDK) 17 or higher

### Compile & Run
Open a terminal in the project root directory and run:

```bash
javac src/*.java
java -cp src Main
```

## Concurrency Simulation Demo
Select option **`11`** from the main menu, enter an available book ID and two registered member IDs. Both threads are released at the exact same millisecond via `CountDownLatch`; `synchronized` guarantees that only one thread succeeds while the second is safely blocked with `BookNotAvailableException`.