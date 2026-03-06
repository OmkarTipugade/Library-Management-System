package repository;

import entity.BorrowRecord;
import entity.Patron;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for BorrowRecord data access.
 *
 * Interface Segregation Principle: only borrowing transaction operations live here.
 * Dependency Inversion Principle: BorrowService depends on this abstraction.
 */
public interface IBorrowRepository {
    void save(BorrowRecord record);
    Optional<BorrowRecord> findActiveByPatronAndIsbn(int patronId, String isbn);
    List<BorrowRecord> findAllByPatron(int patronId);
    List<BorrowRecord> findAllActive();
    List<BorrowRecord> findAll();
}
