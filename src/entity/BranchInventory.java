package entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Manages per-branch book inventories.
 *
 * This acts as a value object / aggregate that holds branch-specific
 * copies of books.  It is intentionally kept separate from the
 * global BookRepository so that branch-level stock and transfers
 * can be managed independently.
 *
 * Single Responsibility: only manages the mapping of branchId -> book list.
 */
public class BranchInventory {

    // branchId → list of books available at that branch
    private final Map<Integer, List<Book>> inventory = new HashMap<>();

    /** Initialise an empty stock list for a branch. */
    public void initBranch(int branchId) {
        inventory.putIfAbsent(branchId, new ArrayList<>());
    }

    /** Add a book to a branch's inventory. Creates the branch slot if absent. */
    public void addBook(int branchId, Book book) {
        inventory.computeIfAbsent(branchId, k -> new ArrayList<>()).add(book);
    }

    /**
     * Remove the first copy of a book (by ISBN) from a branch.
     *
     * @return true if a copy was found and removed, false otherwise.
     */
    public boolean removeBook(int branchId, String isbn) {
        List<Book> books = inventory.get(branchId);
        if (books == null) return false;
        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).getIsbn().equals(isbn)) {
                books.remove(i);
                return true;
            }
        }
        return false;
    }

    /**
     * Find the first copy of a book by ISBN at a branch.
     */
    public Optional<Book> findBook(int branchId, String isbn) {
        List<Book> books = inventory.getOrDefault(branchId, List.of());
        return books.stream().filter(b -> b.getIsbn().equals(isbn)).findFirst();
    }

    /** Return an unmodifiable view of all books at a given branch. */
    public List<Book> getBooksForBranch(int branchId) {
        return new ArrayList<>(inventory.getOrDefault(branchId, List.of()));
    }
}
