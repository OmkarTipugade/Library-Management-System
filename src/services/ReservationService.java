package services;

import entity.Book;
import entity.Patron;
import entity.Reservation;
import notification.INotificationStrategy;
import repository.IBookRepository;
import repository.IPatronRepository;
import repository.IReservationRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * Service implementing reservation logic.
 *
 * SOLID Compliance:
 *  S – Single Responsibility: only handles reservation business logic.
 *  O – Open/Closed: new notification strategies can be plugged in without
 *      modifying this class.
 *  D – Dependency Inversion: all collaborators are injected as abstractions.
 *
 * Design Patterns:
 *  - Repository Pattern → IReservationRepository, IBookRepository, IPatronRepository
 *  - Strategy Pattern   → INotificationStrategy (for reservation notifications)
 */
public class ReservationService implements IReservationService {

    private final IReservationRepository reservationRepository;
    private final IBookRepository        bookRepository;
    private final IPatronRepository      patronRepository;
    private final INotificationStrategy  notificationStrategy;

    public ReservationService(
            IReservationRepository reservationRepository,
            IBookRepository bookRepository,
            IPatronRepository patronRepository,
            INotificationStrategy notificationStrategy) {

        this.reservationRepository = reservationRepository;
        this.bookRepository        = bookRepository;
        this.patronRepository      = patronRepository;
        this.notificationStrategy  = notificationStrategy;
    }

    // ── Public API ───────────────────────────────────────────────────────────

    /**
     * Reserve a book for a patron.
     * Only allowed when the patron doesn't already have a pending reservation
     * for the same ISBN (prevents duplicate reservations).
     */
    @Override
    public void reserveBook(int patronId, String isbn) {
        Patron patron = patronRepository.findById(patronId).orElse(null);
        if (patron == null) {
            System.out.println("[ERROR] Patron ID " + patronId + " not found.");
            return;
        }

        Book book = bookRepository.findByIsbn(isbn).orElse(null);
        if (book == null) {
            System.out.println("[ERROR] Book ISBN " + isbn + " not found.");
            return;
        }

        // Prevent duplicate pending reservation
        if (reservationRepository.findPendingByPatronAndIsbn(patronId, isbn).isPresent()) {
            System.out.println("[ERROR] Patron \"" + patron.getName()
                    + "\" already has a pending reservation for \"" + book.getTitle() + "\".");
            return;
        }

        Reservation reservation = new Reservation(patron, isbn, LocalDate.now());
        reservationRepository.save(reservation);
        System.out.println("[RESERVATION] \"" + patron.getName()
                + "\" reserved \"" + book.getTitle()
                + "\" (ISBN: " + isbn + "). You will be notified when it is available.");
    }

    @Override
    public void cancelReservation(int patronId, String isbn) {
        boolean cancelled = reservationRepository.cancelReservation(patronId, isbn);
        if (cancelled) {
            System.out.println("[RESERVATION CANCELLED] Patron ID " + patronId
                    + " | ISBN: " + isbn);
        } else {
            System.out.println("[ERROR] No pending reservation found for Patron ID "
                    + patronId + " and ISBN: " + isbn);
        }
    }

    @Override
    public void listReservationsForPatron(int patronId) {
        patronRepository.findById(patronId).ifPresentOrElse(patron -> {
            List<Reservation> reservations = reservationRepository.findAllByPatron(patronId);
            System.out.println("\n──── Reservations for " + patron.getName()
                    + " (ID: " + patronId + ") ────");
            if (reservations.isEmpty()) {
                System.out.println("  (no reservations)");
            } else {
                reservations.forEach(r -> System.out.println("  → " + r));
            }
            System.out.println("────────────────────────────────────────────────────────\n");
        }, () -> System.out.println("[ERROR] Patron ID " + patronId + " not found."));
    }

    /**
     * Called by BorrowService when a book is returned.
     * Fulfils the first pending reservation for the returned ISBN (FIFO)
     * and notifies the waiting patron.
     */
    @Override
    public void fulfillNextReservation(String isbn) {
        reservationRepository.findFirstPendingByIsbn(isbn).ifPresent(reservation -> {
            reservation.setStatus(Reservation.Status.FULFILLED);
            Patron patron = reservation.getPatron();
            bookRepository.findByIsbn(isbn).ifPresent(book ->
                notificationStrategy.notifyReservationFulfilled(patron, isbn, book.getTitle())
            );
        });
    }
}
