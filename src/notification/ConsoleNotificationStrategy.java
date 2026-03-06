package notification;

import entity.Book;
import entity.Patron;

/**
 * Concrete notification strategy using console output.
 *
 * Liskov Substitution Principle: can replace INotificationStrategy anywhere.
 * Single Responsibility: only formats and prints notifications.
 *
 * New channels (email, SMS) can be added by implementing INotificationStrategy
 * without modifying this class (Open/Closed Principle).
 */
public class ConsoleNotificationStrategy implements INotificationStrategy {

    @Override
    public void notifyPatron(Patron patron, Book book, String message) {
        System.out.println("==================================================");
        System.out.println("[NOTIFICATION] → Patron : " + patron.getName()
                + " (ID: " + patron.getId() + ")");
        System.out.println("               → Book   : " + book.getTitle()
                + " (ISBN: " + book.getIsbn() + ")");
        System.out.println("               → " + message);
        System.out.println("==================================================");
    }

    @Override
    public void notifyReservationFulfilled(Patron patron, String isbn, String bookTitle) {
        System.out.println("==================================================");
        System.out.println("[RESERVATION AVAILABLE] → Patron : " + patron.getName()
                + " (ID: " + patron.getId() + ")");
        System.out.println("                        → Book   : " + bookTitle
                + " (ISBN: " + isbn + ")");
        System.out.println("                        → Your reserved book is now available! Please pick it up.");
        System.out.println("==================================================");
    }
}
