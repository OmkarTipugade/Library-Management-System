package repository;

import entity.Patron;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * In-memory implementation of IPatronRepository.
 *
 * Open/Closed Principle: can be swapped for a DB-backed impl without
 * modifying callers.
 * Single Responsibility: manages only the in-memory storage of Patron objects.
 */
public class PatronRepository implements IPatronRepository {

    private final List<Patron> patrons = new ArrayList<>();

    @Override
    public void addPatron(Patron patron) {
        patrons.add(patron);
    }

    @Override
    public Optional<Patron> findById(int id) {
        return patrons.stream()
                .filter(p -> p.getId() == id)
                .findFirst();
    }

    @Override
    public List<Patron> getAllPatrons() {
        return new ArrayList<>(patrons);
    }

    /**
     * Update an existing patron's fields in place.
     * Matched by id; replaces name, address, phone, email.
     */
    @Override
    public void updatePatron(Patron updated) {
        patrons.stream()
                .filter(p -> p.getId() == updated.getId())
                .findFirst()
                .ifPresent(existing -> {
                    existing.setName(updated.getName());
                    existing.setAddress(updated.getAddress());
                    existing.setPhone(updated.getPhone());
                    existing.setEmail(updated.getEmail());
                });
    }
}
