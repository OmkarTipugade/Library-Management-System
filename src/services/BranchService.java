package services;

import entity.Book;
import entity.Branch;
import entity.BranchInventory;
import repository.IBranchRepository;

import java.util.List;

/**
 * Service class for multi-branch operations.
 *
 * SOLID Compliance:
 *  S – Single Responsibility: only handles branch management and book transfers.
 *  D – Dependency Inversion: depends on IBranchRepository abstraction.
 *  O – Open/Closed: new branch operations (e.g., merge branches) can be added
 *      without touching callers.
 *
 * Design Pattern:
 *  - Repository Pattern → IBranchRepository
 */
public class BranchService {

    private final IBranchRepository branchRepository;
    private final BranchInventory   branchInventory;

    public BranchService(IBranchRepository branchRepository, BranchInventory branchInventory) {
        this.branchRepository = branchRepository;
        this.branchInventory  = branchInventory;
    }

    // ── Branch CRUD ──────────────────────────────────────────────────────────

    /** Register a new branch. */
    public void addBranch(Branch branch) {
        branchRepository.addBranch(branch);
        branchInventory.initBranch(branch.getId());
        System.out.println("[BRANCH ADDED] " + branch);
    }

    /** Print all branches. */
    public void printAllBranches() {
        List<Branch> branches = branchRepository.getAllBranches();
        System.out.println("\n──── Branches (" + branches.size() + ") ────");
        branches.forEach(System.out::println);
        System.out.println("────────────────────────────────\n");
    }

    // ── Inventory Management ─────────────────────────────────────────────────

    /** Add a book copy to a specific branch. */
    public void addBookToBranch(int branchId, Book book) {
        branchRepository.findById(branchId).ifPresentOrElse(branch -> {
            branchInventory.addBook(branchId, book);
            System.out.println("[BRANCH INVENTORY] Added \"" + book.getTitle()
                    + "\" (ISBN: " + book.getIsbn() + ") to branch: " + branch.getName());
        }, () -> System.out.println("[ERROR] Branch ID " + branchId + " not found."));
    }

    /** List all books at a branch. */
    public void listBooksInBranch(int branchId) {
        branchRepository.findById(branchId).ifPresentOrElse(branch -> {
            List<Book> books = branchInventory.getBooksForBranch(branchId);
            System.out.println("\n──── Books at Branch: " + branch.getName()
                    + " (" + books.size() + " copies) ────");
            if (books.isEmpty()) {
                System.out.println("  (no books)");
            } else {
                books.forEach(b -> System.out.println("  → " + b));
            }
            System.out.println("────────────────────────────────────────────────────────\n");
        }, () -> System.out.println("[ERROR] Branch ID " + branchId + " not found."));
    }

    // ── Book Transfer ────────────────────────────────────────────────────────

    /**
     * Transfer a book copy from one branch to another.
     *
     * @param fromBranchId  source branch
     * @param toBranchId    destination branch
     * @param isbn          ISBN of the book to transfer
     */
    public void transferBook(int fromBranchId, int toBranchId, String isbn) {
        String fromName = branchRepository.findById(fromBranchId)
                .map(Branch::getName).orElse("Branch#" + fromBranchId);
        String toName = branchRepository.findById(toBranchId)
                .map(Branch::getName).orElse("Branch#" + toBranchId);

        branchInventory.findBook(fromBranchId, isbn).ifPresentOrElse(book -> {
            boolean removed = branchInventory.removeBook(fromBranchId, isbn);
            if (removed) {
                branchInventory.addBook(toBranchId, book);
                System.out.println("[TRANSFER] \"" + book.getTitle()
                        + "\" (ISBN: " + isbn + ") transferred from \""
                        + fromName + "\" → \"" + toName + "\"");
            }
        }, () -> System.out.println("[ERROR] Book ISBN " + isbn
                + " not found at branch \"" + fromName + "\"."));
    }
}
