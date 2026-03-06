package observer;

import entity.Book;

/**
 * Concrete Observer: Logs availability changes to the console.
 *
 * Liskov Substitution Principle: can replace BookAvailabilityObserver anywhere.
 * Single Responsibility: only logs availability change events.
 */
public class AvailabilityLogger implements BookAvailabilityObserver {

    @Override
    public void onAvailabilityChanged(Book book, int oldAvailable, int newAvailable) {
        System.out.println("[AVAILABILITY LOG] Book: \"" + book.getTitle()
                + "\" (ISBN: " + book.getIsbn() + ")"
                + " | Available copies: " + oldAvailable + " → " + newAvailable
                + " / Total: " + book.getTotalCopies());
    }
}
