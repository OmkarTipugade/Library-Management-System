package services;

import entity.BorrowRecord;
import entity.Patron;
import repository.IBorrowRepository;
import repository.IPatronRepository;

import java.util.List;

/**
 * Service class for patron-related operations.
 *
 * SOLID Compliance:
 *  S – Single Responsibility: only handles patron management logic.
 *  D – Dependency Inversion: depends on IPatronRepository and IBorrowRepository
 *      abstractions, not on concrete implementations.
 *  I – Interface Segregation: no book or borrow business logic lives here.
 */
public class PatronService {

    private final IPatronRepository patronRepository;
    private final IBorrowRepository borrowRepository;

    public PatronService(IPatronRepository patronRepository, IBorrowRepository borrowRepository) {
        this.patronRepository = patronRepository;
        this.borrowRepository = borrowRepository;
    }

    // ── Patron CRUD ──────────────────────────────────────────────────────────

    /** Register a new patron. */
    public void addPatron(Patron patron) {
        patronRepository.addPatron(patron);
        System.out.println("[PATRON ADDED] " + patron.getName()
                + " (ID: " + patron.getId() + ", Email: " + patron.getEmail() + ")");
    }

    /**
     * Update an existing patron's information (name, address, phone, email).
     * The patron must already exist in the system (matched by ID).
     */
    public void updatePatron(Patron updatedPatron) {
        patronRepository.findById(updatedPatron.getId()).ifPresentOrElse(
                existing -> {
                    patronRepository.updatePatron(updatedPatron);
                    System.out.println("[PATRON UPDATED] ID: " + updatedPatron.getId()
                            + " | Name: " + updatedPatron.getName()
                            + " | Email: " + updatedPatron.getEmail());
                },
                () -> System.out.println("[ERROR] Patron with ID " + updatedPatron.getId() + " not found.")
        );
    }

    /** Print all registered patrons. */
    public void printAllPatrons() {
        List<Patron> patrons = patronRepository.getAllPatrons();
        if (patrons.isEmpty()) {
            System.out.println("[INFO] No patrons registered.");
            return;
        }
        System.out.println("\n──── Registered Patrons (" + patrons.size() + ") ────");
        patrons.forEach(System.out::println);
        System.out.println("────────────────────────────────────────\n");
    }

    // ── Borrowing History ────────────────────────────────────────────────────

    /**
     * Print the complete borrowing history for a patron (active + returned).
     *
     * @param patronId the ID of the patron
     */
    public void printBorrowHistory(int patronId) {
        patronRepository.findById(patronId).ifPresentOrElse(patron -> {
            List<BorrowRecord> history = borrowRepository.findAllByPatron(patronId);
            System.out.println("\n──── Borrow History for " + patron.getName()
                    + " (ID: " + patronId + ") ────");
            if (history.isEmpty()) {
                System.out.println("  (no records)");
            } else {
                history.forEach(r -> System.out.println("  → " + r));
            }
            System.out.println("────────────────────────────────────────────────────────────\n");
        }, () -> System.out.println("[ERROR] Patron with ID " + patronId + " not found."));
    }
}
