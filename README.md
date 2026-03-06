# Library Management System

A Java implementation of a Library Management System demonstrating **OOP principles**, **SOLID design**, and several **design patterns**.

---

## Project Structure

```
src/
├── Main.java                          # Entry point & end-to-end demo
├── entity/
│   ├── Book.java                      # Book entity (title, author, ISBN, year, genre, copies)
│   ├── Patron.java                    # Library member
│   ├── BorrowRecord.java              # Lending transaction record
│   ├── Branch.java                    # Library branch
│   ├── BranchInventory.java           # Per-branch book inventory
│   └── Reservation.java               # Reservation (PENDING/FULFILLED/CANCELLED)
├── repository/
│   ├── IBookRepository.java           # Book data access interface
│   ├── BookRepository.java            # In-memory implementation
│   ├── IPatronRepository.java         # Patron data access interface
│   ├── PatronRepository.java          # In-memory implementation
│   ├── IBorrowRepository.java         # Borrow record data access interface
│   ├── BorrowRepository.java          # In-memory implementation
│   ├── IBranchRepository.java         # Branch data access interface
│   ├── BranchRepository.java          # In-memory implementation
│   ├── IReservationRepository.java    # Reservation data access interface
│   └── ReservationRepository.java     # In-memory implementation (FIFO)
├── services/
│   ├── BookServices.java              # Book CRUD & search
│   ├── PatronService.java             # Patron CRUD & borrow history
│   ├── IBorrowService.java            # Borrow/return service interface
│   ├── BorrowService.java             # Borrow/return + observer + reservation hook
│   ├── BranchService.java             # Branch management & book transfers
│   ├── IReservationService.java       # Reservation service interface
│   ├── ReservationService.java        # Reserve/cancel/fulfill reservations
│   └── RecommendationService.java     # Genre-frequency recommendation engine
├── observer/
│   ├── BookAvailabilityObserver.java  # Observer interface
│   └── AvailabilityLogger.java        # Logs availability changes to console
└── notification/
    ├── INotificationStrategy.java     # Notification strategy interface
    └── ConsoleNotificationStrategy.java  # Prints notifications to console
```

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

---

## Git History

| Commit    | Description                                                                           |
| --------- | ------------------------------------------------------------------------------------- |
| `de536f7` | Core entities, BookServices, BorrowService, repositories, observer & strategy pattern |
| next      | Patron Management (PatronService, updatePatron, borrow history)                       |
| next      | Multi-Branch Support (BranchService, BranchInventory, transfer)                       |
| next      | Reservation System (ReservationService, FIFO fulfillment, notification hook)          |
| next      | Recommendation System (genre-frequency scoring, cold-start)                           |
| next      | Full demo Main.java + README                                                          |
