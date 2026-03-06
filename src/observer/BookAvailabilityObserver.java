package observer;

import entity.Book;

/**
 * Observer interface for book availability changes.
 *
 * Open/Closed Principle: new observer types (e.g., WaitlistNotifier,
 * MetricsTracker) can be added without touching BorrowService.
 * Dependency Inversion Principle: BorrowService depends on this abstraction,
 * not on concrete observers.
 */
public interface BookAvailabilityObserver {
    void onAvailabilityChanged(Book book, int oldAvailable, int newAvailable);
}
