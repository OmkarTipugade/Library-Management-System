package services;

import entity.BorrowRecord;
import entity.Patron;

import java.util.List;

/**
 * Service interface for borrow and return operations.
 *
 * Interface Segregation Principle: only borrow/return-related operations.
 * Dependency Inversion Principle: callers depend on this abstraction.
 */
public interface IBorrowService {

    /**
     * Borrow a book on behalf of a patron.
     *
     * @param patronId  the ID of the patron borrowing the book
     * @param isbn      the ISBN of the book to borrow
     * @return the created BorrowRecord, or empty if the borrow failed
     */
    void borrowBook(int patronId, String isbn);

    /**
     * Return a previously borrowed book.
     *
     * @param patronId  the ID of the patron returning the book
     * @param isbn      the ISBN of the book to return
     */
    void returnBook(int patronId, String isbn);

    /**
     * List all active (unreturned) borrow records.
     */
    List<BorrowRecord> listAllActiveBorrows();

    /**
     * List all borrow records (active + returned).
     */
    List<BorrowRecord> listAllBorrowRecords();

    /**
     * List all borrow records for a specific patron.
     */
    List<BorrowRecord> listBorrowsByPatron(int patronId);
}
