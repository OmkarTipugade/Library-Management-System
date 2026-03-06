package services;

import entity.Book;
import entity.BorrowRecord;
import entity.Patron;
import notification.INotificationStrategy;
import observer.BookAvailabilityObserver;
import repository.IBorrowRepository;
import repository.IBookRepository;
import repository.IPatronRepository;
import services.IReservationService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Core service implementing borrow and return logic.
 *
 * SOLID Compliance:
 *  S – Single Responsibility: only handles borrow/return business logic.
 *  O – Open/Closed: new notification channels or observers can be added
 *      without modifying this class.
 *  L – Liskov Substitution: accepts any implementation of the injected interfaces.
 *  I – Interface Segregation: depends only on the interfaces it truly needs.
 *  D – Dependency Inversion: all collaborators are injected as abstractions;
 *      no `new ConcreteClass()` inside this service.
 *
 * Design Patterns used:
 *  - Repository Pattern → IBorrowRepository, IBookRepository, IPatronRepository
 *  - Strategy Pattern   → INotificationStrategy
 *  - Observer Pattern   → List<BookAvailabilityObserver>
 *  - Reservation hook  → IReservationService.fulfillNextReservation()
 */
public class BorrowService implements IBorrowService {

    private static final int DEFAULT_LOAN_DAYS = 14;

    // ── Dependencies injected via constructor (Dependency Inversion) ─────────
    private final IBookRepository   bookRepository;
    private final IPatronRepository patronRepository;
    private final IBorrowRepository borrowRepository;
    private final INotificationStrategy notificationStrategy;
    private final List<BookAvailabilityObserver> availabilityObservers;
    private IReservationService reservationService;  // optional – set via setter to avoid circular dep

    public BorrowService(
            IBookRepository bookRepository,
            IPatronRepository patronRepository,
            IBorrowRepository borrowRepository,
            INotificationStrategy notificationStrategy,
            List<BookAvailabilityObserver> availabilityObservers) {

        this.bookRepository        = bookRepository;
        this.patronRepository      = patronRepository;
        this.borrowRepository      = borrowRepository;
        this.notificationStrategy  = notificationStrategy;
        this.availabilityObservers = new ArrayList<>(availabilityObservers);
    }

    /** Inject the reservation service after construction to break circular dependency. */
    public void setReservationService(IReservationService reservationService) {
        this.reservationService = reservationService;
    }

    // ── Public API ───────────────────────────────────────────────────────────

    /**
     * Borrow a book for a patron.
     *
     * Steps:
     *  1. Validate patron & book exist.
     *  2. Check available copies > 0.
     *  3. Check patron hasn't already borrowed the same book.
     *  4. Decrement available copies.
     *  5. Create and persist a BorrowRecord.
     *  6. Notify observers of availability change.
     *  7. Send patron notification.
     */
    @Override
    public void borrowBook(int patronId, String isbn) {
        // 1. Validate patron
        Optional<Patron> patronOpt = patronRepository.findById(patronId);
        if (patronOpt.isEmpty()) {
            System.out.println("[ERROR] Patron with ID " + patronId + " not found.");
            return;
        }
        Patron patron = patronOpt.get();

        // 2. Validate book
        Optional<Book> bookOpt = bookRepository.findByIsbn(isbn);
        if (bookOpt.isEmpty()) {
            System.out.println("[ERROR] Book with ISBN " + isbn + " not found.");
            return;
        }
        Book book = bookOpt.get();

        // 3. Check availability
        if (book.getAvailableCopies() <= 0) {
            System.out.println("[ERROR] No available copies of \"" + book.getTitle()
                    + "\" (ISBN: " + isbn + ").");
            return;
        }

        // 4. Prevent duplicate active borrow
        Optional<BorrowRecord> existing =
                borrowRepository.findActiveByPatronAndIsbn(patronId, isbn);
        if (existing.isPresent()) {
            System.out.println("[ERROR] Patron \"" + patron.getName()
                    + "\" has already borrowed \"" + book.getTitle() + "\".");
            return;
        }

        // 5. Decrement available copies
        int oldAvailable = book.getAvailableCopies();
        book.setAvailableCopies(oldAvailable - 1);

        // 6. Persist borrow record
        LocalDate today   = LocalDate.now();
        LocalDate dueDate = today.plusDays(DEFAULT_LOAN_DAYS);
        BorrowRecord record = new BorrowRecord(patron, book, today, dueDate);
        borrowRepository.save(record);

        // 7. Notify observers (Observer Pattern)
        notifyObservers(book, oldAvailable, book.getAvailableCopies());

        // 8. Send patron notification (Strategy Pattern)
        notificationStrategy.notifyPatron(patron, book,
                "Book borrowed successfully! Due date: " + dueDate);
    }

    /**
     * Return a previously borrowed book.
     *
     * Steps:
     *  1. Validate patron & book exist.
     *  2. Find the active borrow record for this patron + ISBN.
     *  3. Mark record as returned.
     *  4. Increment available copies.
     *  5. Notify observers.
     *  6. Send patron notification.
     */
    @Override
    public void returnBook(int patronId, String isbn) {
        // 1. Validate patron
        Optional<Patron> patronOpt = patronRepository.findById(patronId);
        if (patronOpt.isEmpty()) {
            System.out.println("[ERROR] Patron with ID " + patronId + " not found.");
            return;
        }
        Patron patron = patronOpt.get();

        // 2. Validate book
        Optional<Book> bookOpt = bookRepository.findByIsbn(isbn);
        if (bookOpt.isEmpty()) {
            System.out.println("[ERROR] Book with ISBN " + isbn + " not found.");
            return;
        }
        Book book = bookOpt.get();

        // 3. Find active borrow record
        Optional<BorrowRecord> recordOpt =
                borrowRepository.findActiveByPatronAndIsbn(patronId, isbn);
        if (recordOpt.isEmpty()) {
            System.out.println("[ERROR] No active borrow record found for patron \""
                    + patron.getName() + "\" and book \"" + book.getTitle() + "\".");
            return;
        }
        BorrowRecord record = recordOpt.get();

        // 4. Mark as returned
        record.markReturned(LocalDate.now());

        // 5. Increment available copies
        int oldAvailable = book.getAvailableCopies();
        book.setAvailableCopies(oldAvailable + 1);

        // 6. Notify observers (Observer Pattern)
        notifyObservers(book, oldAvailable, book.getAvailableCopies());

        // 7. Send patron notification (Strategy Pattern)
        notificationStrategy.notifyPatron(patron, book,
                "Book returned successfully! Thank you, " + patron.getName() + ".");

        // 8. Fulfil next reservation in queue, if any (Reservation System)
        if (reservationService != null) {
            reservationService.fulfillNextReservation(isbn);
        }
    }

    @Override
    public List<BorrowRecord> listAllActiveBorrows() {
        return borrowRepository.findAllActive();
    }

    @Override
    public List<BorrowRecord> listAllBorrowRecords() {
        return borrowRepository.findAll();
    }

    @Override
    public List<BorrowRecord> listBorrowsByPatron(int patronId) {
        return borrowRepository.findAllByPatron(patronId);
    }

    // ── Private helpers ──────────────────────────────────────────────────────

    /** Fires all registered availability observers. */
    private void notifyObservers(Book book, int oldAvailable, int newAvailable) {
        for (BookAvailabilityObserver observer : availabilityObservers) {
            observer.onAvailabilityChanged(book, oldAvailable, newAvailable);
        }
    }
}
