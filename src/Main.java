import entity.*;
import notification.ConsoleNotificationStrategy;
import notification.INotificationStrategy;
import observer.AvailabilityLogger;
import observer.BookAvailabilityObserver;
import repository.*;
import services.*;

import java.util.List;

/**
 * Entry-point for the Library Management System demo.
 *
 * Wires all components together (poor-man's DI container) and runs a
 * step-by-step scenario exercising every feature:
 *
 *  Part 1 – Book Management
 *  Part 2 – Patron Management
 *  Part 3 – Borrow / Return + Lending Process
 *  Part 4 – Multi-Branch Support
 *  Part 5 – Reservation System
 *  Part 6 – Recommendation System
 */
public class Main {

    public static void main(String[] args) {

        // ══════════════════════════════════════════════════════════════════
        // 0. INFRASTRUCTURE SETUP
        // ══════════════════════════════════════════════════════════════════

        // Repositories (in-memory)
        IBookRepository         bookRepo         = new BookRepository();
        IPatronRepository       patronRepo        = new PatronRepository();
        IBorrowRepository       borrowRepo        = new BorrowRepository();
        IBranchRepository       branchRepo        = new BranchRepository();
        IReservationRepository  reservationRepo   = new ReservationRepository();

        // Notification strategy (Strategy Pattern)
        INotificationStrategy notificationStrategy = new ConsoleNotificationStrategy();

        // Observers (Observer Pattern)
        List<BookAvailabilityObserver> observers = List.of(new AvailabilityLogger());

        // Services
        BookServices          bookService       = new BookServices(bookRepo);
        PatronService         patronService     = new PatronService(patronRepo, borrowRepo);
        BorrowService         borrowService     = new BorrowService(
                                                        bookRepo, patronRepo, borrowRepo,
                                                        notificationStrategy, observers);
        BranchInventory       branchInventory   = new BranchInventory();
        BranchService         branchService     = new BranchService(branchRepo, branchInventory);
        ReservationService    reservationService = new ReservationService(
                                                        reservationRepo, bookRepo, patronRepo,
                                                        notificationStrategy);
        RecommendationService recommendService  = new RecommendationService(bookRepo, borrowRepo);

        // Wire reservation hook into BorrowService (setter injection to avoid circular dep)
        borrowService.setReservationService(reservationService);

        // ══════════════════════════════════════════════════════════════════
        // PART 1 – BOOK MANAGEMENT
        // ══════════════════════════════════════════════════════════════════
        printBanner("PART 1 – BOOK MANAGEMENT");

        Book book1 = new Book("The Great Gatsby",      "F. Scott Fitzgerald", "ISBN-001", 1925, 3, 3, "Fiction");
        Book book2 = new Book("To Kill a Mockingbird", "Harper Lee",           "ISBN-002", 1960, 2, 2, "Fiction");
        Book book3 = new Book("A Brief History of Time","Stephen Hawking",     "ISBN-003", 1988, 2, 2, "Science");
        Book book4 = new Book("Sapiens",               "Yuval Noah Harari",   "ISBN-004", 2011, 3, 3, "History");
        Book book5 = new Book("Clean Code",            "Robert C. Martin",    "ISBN-005", 2008, 2, 2, "Technology");
        Book book6 = new Book("Dune",                  "Frank Herbert",       "ISBN-006", 1965, 1, 1, "Fiction");

        bookService.addBook(book1);
        bookService.addBook(book2);
        bookService.addBook(book3);
        bookService.addBook(book4);
        bookService.addBook(book5);
        bookService.addBook(book6);

        bookService.printAllBooks();

        System.out.println("-- Search by author: Harper Lee");
        bookService.findBookByAuthor("Harper Lee");

        System.out.println("\n-- Search by title: Dune");
        bookService.findBookByTitle("Dune");

        System.out.println("\n-- Search by ISBN: ISBN-005");
        bookService.findBookByIsbn("ISBN-005");

        System.out.println("\n-- Search by year: 1988");
        bookService.findBookByYear(1988);

        System.out.println("\n-- Remove book ISBN-006 (Dune)");
        bookService.removeBook("ISBN-006");
        bookService.printAllBooks();

        // ══════════════════════════════════════════════════════════════════
        // PART 2 – PATRON MANAGEMENT
        // ══════════════════════════════════════════════════════════════════
        printBanner("PART 2 – PATRON MANAGEMENT");

        Patron alice = new Patron("Alice Johnson", "10 Maple St",   "555-0101", "alice@example.com",  1);
        Patron bob   = new Patron("Bob Smith",     "22 Oak Ave",    "555-0202", "bob@example.com",    2);
        Patron carol = new Patron("Carol White",   "33 Pine Rd",    "555-0303", "carol@example.com",  3);

        patronService.addPatron(alice);
        patronService.addPatron(bob);
        patronService.addPatron(carol);

        patronService.printAllPatrons();

        System.out.println("-- Update Alice's email and phone");
        Patron aliceUpdated = new Patron("Alice Johnson", "10 Maple St", "555-9999", "alice.new@example.com", 1);
        patronService.updatePatron(aliceUpdated);
        patronService.printAllPatrons();

        // ══════════════════════════════════════════════════════════════════
        // PART 3 – LENDING PROCESS (BORROW / RETURN)
        // ══════════════════════════════════════════════════════════════════
        printBanner("PART 3 – LENDING PROCESS");

        System.out.println("-- Alice borrows 'The Great Gatsby'");
        borrowService.borrowBook(1, "ISBN-001");

        System.out.println("\n-- Bob borrows 'A Brief History of Time'");
        borrowService.borrowBook(2, "ISBN-003");

        System.out.println("\n-- Carol borrows 'The Great Gatsby'");
        borrowService.borrowBook(3, "ISBN-001");

        System.out.println("\n-- Alice tries to borrow 'The Great Gatsby' again (duplicate check)");
        borrowService.borrowBook(1, "ISBN-001");

        System.out.println("\n-- Active borrow records:");
        borrowService.listAllActiveBorrows().forEach(r -> System.out.println("  → " + r));

        System.out.println("\n-- Alice's borrow history:");
        patronService.printBorrowHistory(1);

        System.out.println("\n-- Alice returns 'The Great Gatsby'");
        borrowService.returnBook(1, "ISBN-001");

        System.out.println("\n-- All borrow records (including returned):");
        borrowService.listAllBorrowRecords().forEach(r -> System.out.println("  → " + r));

        // ══════════════════════════════════════════════════════════════════
        // PART 4 – MULTI-BRANCH SUPPORT
        // ══════════════════════════════════════════════════════════════════
        printBanner("PART 4 – MULTI-BRANCH SUPPORT");

        Branch mainBranch  = new Branch("Main Branch",  "1 Library Square",  1);
        Branch northBranch = new Branch("North Branch", "45 Northern Blvd",  2);

        branchService.addBranch(mainBranch);
        branchService.addBranch(northBranch);

        // Add pre-existing catalogue books to branches
        Book b1copy = new Book("The Great Gatsby",       "F. Scott Fitzgerald", "ISBN-001", 1925, 3, 3, "Fiction");
        Book b3copy = new Book("A Brief History of Time","Stephen Hawking",     "ISBN-003", 1988, 2, 2, "Science");
        Book b4copy = new Book("Sapiens",                "Yuval Noah Harari",  "ISBN-004", 2011, 3, 3, "History");

        branchService.addBookToBranch(1, b1copy);
        branchService.addBookToBranch(1, b3copy);
        branchService.addBookToBranch(2, b4copy);

        branchService.listBooksInBranch(1);
        branchService.listBooksInBranch(2);

        System.out.println("-- Transfer 'A Brief History of Time' from Main → North Branch");
        branchService.transferBook(1, 2, "ISBN-003");

        branchService.listBooksInBranch(1);
        branchService.listBooksInBranch(2);

        // ══════════════════════════════════════════════════════════════════
        // PART 5 – RESERVATION SYSTEM
        // ══════════════════════════════════════════════════════════════════
        printBanner("PART 5 – RESERVATION SYSTEM");

        // Bob's active borrow (from Part 3) is still open.
        // Alice borrows the remaining 1 copy → book is now fully checked out.
        System.out.println("-- Alice borrows 'A Brief History of Time' (last available copy)");
        borrowService.borrowBook(1, "ISBN-003");

        System.out.println("\n-- Carol tries to borrow 'A Brief History of Time' – no copies left");
        borrowService.borrowBook(3, "ISBN-003");  // fails: 0 available

        System.out.println("\n-- Carol reserves 'A Brief History of Time' (joins queue)");
        reservationService.reserveBook(3, "ISBN-003");

        System.out.println("\n-- Carol tries to reserve again (duplicate check)");
        reservationService.reserveBook(3, "ISBN-003");

        System.out.println("\n-- Carol's reservations:");
        reservationService.listReservationsForPatron(3);

        System.out.println("\n-- Alice returns 'A Brief History of Time' → Carol's reservation fulfilled automatically");
        borrowService.returnBook(1, "ISBN-003");

        System.out.println("\n-- Carol's reservations after fulfillment:");
        reservationService.listReservationsForPatron(3);


        // ══════════════════════════════════════════════════════════════════
        // PART 6 – RECOMMENDATION SYSTEM
        // ══════════════════════════════════════════════════════════════════
        printBanner("PART 6 – RECOMMENDATION SYSTEM");

        System.out.println("Alice has borrowed: The Great Gatsby (Fiction), A Brief History of Time (Science)");
        System.out.println("── Recommendations for Alice (top 3):");
        recommendService.printRecommendations(1, 3);

        System.out.println("Bob has borrowed: A Brief History of Time (Science)");
        System.out.println("── Recommendations for Bob (top 3):");
        recommendService.printRecommendations(2, 3);

        System.out.println("Carol has borrowed: The Great Gatsby (Fiction), A Brief History of Time (Science)");
        System.out.println("── Recommendations for Carol (top 3):");
        recommendService.printRecommendations(3, 3);
    }

    // ── Utility ──────────────────────────────────────────────────────────────

    private static void printBanner(String title) {
        System.out.println("\n");
        System.out.println("╔══════════════════════════════════════════════════════════╗");
        System.out.printf( "║  %-57s║%n", title);
        System.out.println("╚══════════════════════════════════════════════════════════╝");
    }
}
