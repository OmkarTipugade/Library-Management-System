# Library Management System

A Java implementation of a Library Management System demonstrating **OOP principles**, **SOLID design**, and several **design patterns**.

---

## Features

| Feature                   | Description                                                             |
| ------------------------- | ----------------------------------------------------------------------- |
| **Book Management**       | Add, remove, and search books by title, author, ISBN, or year           |
| **Patron Management**     | Register patrons, update info, view borrow history                      |
| **Lending Process**       | Borrow & return books with copy tracking and duplicate prevention       |
| **Multi-Branch Support**  | Manage multiple branches and transfer books between them                |
| **Reservation System**    | Reserve unavailable books; FIFO fulfillment on return with notification |
| **Recommendation System** | Genre-frequency scoring from borrow history; cold-start fallback        |

---

## Design Patterns Used

| Pattern                  | Where                                                       |
| ------------------------ | ----------------------------------------------------------- |
| **Repository Pattern**   | All `IXxxRepository` interfaces + in-memory implementations |
| **Strategy Pattern**     | `INotificationStrategy` → `ConsoleNotificationStrategy`     |
| **Observer Pattern**     | `BookAvailabilityObserver` → `AvailabilityLogger`           |
| **Dependency Injection** | All services receive dependencies via constructor           |

---

## SOLID Principles

| Principle                 | How it's applied                                                            |
| ------------------------- | --------------------------------------------------------------------------- |
| **S**ingle Responsibility | Each class/service has one job                                              |
| **O**pen/Closed           | Add new notification channels or observers without modifying existing code  |
| **L**iskov Substitution   | Any repository/observer/strategy impl can replace another                   |
| **I**nterface Segregation | Separate interfaces for books, patrons, borrows, branches, reservations     |
| **D**ependency Inversion  | All service-to-service dependencies are on interfaces, not concrete classes |

---

## How to Compile and Run

> Requires **Java 17+** (uses `instanceof` pattern matching and `List.of`).

```bash
# From the project root
find src -name "*.java" > sources.txt
javac -d out @sources.txt
java -cp out Main
```

Or open in **IntelliJ IDEA** / **Eclipse** and run `Main.java` directly.
