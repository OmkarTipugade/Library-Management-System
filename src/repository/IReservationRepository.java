package repository;

import entity.Reservation;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Reservation data access.
 *
 * Interface Segregation Principle: only reservation-related data operations live here.
 * Dependency Inversion Principle: ReservationService depends on this abstraction.
 */
public interface IReservationRepository {
    void save(Reservation reservation);

    /**
     * Find the oldest pending reservation for a given ISBN (FIFO queue).
     */
    Optional<Reservation> findFirstPendingByIsbn(String isbn);

    /**
     * Find all reservations (pending + fulfilled + cancelled) for a patron.
     */
    List<Reservation> findAllByPatron(int patronId);

    /**
     * Find a specific pending reservation for a patron + ISBN, if it exists.
     */
    Optional<Reservation> findPendingByPatronAndIsbn(int patronId, String isbn);

    /**
     * Cancel a pending reservation for a patron + ISBN.
     * Returns true if a reservation was found and cancelled.
     */
    boolean cancelReservation(int patronId, String isbn);
}
