package notification;

import entity.Book;
import entity.Patron;

/**
 * Strategy interface for all patron notifications.
 *
 * Strategy Pattern: callers depend on this abstraction — concrete strategies
 * (console, email, SMS) can be swapped without modifying business logic.
 */
public interface INotificationStrategy {
    /** Notify a patron about a borrow or return event. */
    void notifyPatron(Patron patron, Book book, String message);

    /**
     * Notify a patron that a reserved book is now available.
     *
     * @param patron    the waiting patron
     * @param isbn      the ISBN that became available
     * @param bookTitle human-readable title for the message
     */
    void notifyReservationFulfilled(Patron patron, String isbn, String bookTitle);
}
