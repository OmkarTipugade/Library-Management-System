package services;

import entity.Reservation;
import java.util.List;

/**
 * Service interface for the reservation sub-system.
 *
 * Interface Segregation Principle: only reservation-related operations live here.
 * Dependency Inversion Principle: callers depend on this abstraction.
 */
public interface IReservationService {

    /** Place a reservation for a book on behalf of a patron. */
    void reserveBook(int patronId, String isbn);

    /** Cancel an existing pending reservation. */
    void cancelReservation(int patronId, String isbn);

    /** List all reservations (any status) for a patron. */
    void listReservationsForPatron(int patronId);

    /**
     * Called internally when a book is returned.
     * Fulfils the first pending reservation for the book (FIFO) and notifies the patron.
     *
     * @param isbn the ISBN of the book that was just returned
     */
    void fulfillNextReservation(String isbn);
}
