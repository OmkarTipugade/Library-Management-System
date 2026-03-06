package repository;

import entity.Patron;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Patron data access.
 *
 * Interface Segregation Principle: only patron-related data operations live here.
 * Dependency Inversion Principle: consumers depend on this abstraction.
 */
public interface IPatronRepository {
    void addPatron(Patron patron);
    Optional<Patron> findById(int id);
    List<Patron> getAllPatrons();

    /**
     * Update an existing patron's information.
     * The patron is identified by id; all other fields are updated.
     */
    void updatePatron(Patron patron);
}
