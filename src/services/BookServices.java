package services;

import entity.Book;
import repository.IBookRepository;

import java.util.List;

/**
 * Service class for book-related operations.
 *
 * Refactored for SOLID compliance:
 *  S – Single Responsibility: only handles book query/management logic.
 *      Storage is now delegated to IBookRepository.
 *  D – Dependency Inversion: depends on IBookRepository abstraction,
 *      not on a concrete ArrayList or storage class.
 *  I – Interface Segregation: this class does not absorb patron or borrow concerns.
 */
public class BookServices {

    // Injected via constructor — Dependency Inversion Principle
    private final IBookRepository bookRepository;

    public BookServices(IBookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public void addBook(Book book) {
        bookRepository.addBook(book);
        System.out.println("[BOOK ADDED] " + book.getTitle()
                + " (ISBN: " + book.getIsbn()
                + ", Copies: " + book.getTotalCopies() + ")");
    }

    public void removeBook(String isbn) {
        bookRepository.removeBook(isbn);
        System.out.println("[BOOK REMOVED] ISBN: " + isbn);
    }

    /** Print all books in the catalogue. */
    public void printAllBooks() {
        List<Book> books = bookRepository.getAllBooks();
        if (books.isEmpty()) {
            System.out.println("[INFO] No books in the catalogue.");
            return;
        }
        System.out.println("\n──── Library Catalogue (" + books.size() + " books) ────");
        books.forEach(System.out::println);
        System.out.println("─────────────────────────────────────────────────\n");
    }

    /** Find and print books matching a title. */
    public void findBookByTitle(String title) {
        List<Book> result = bookRepository.findByTitle(title);
        printSearchResults("title = \"" + title + "\"", result);
    }

    /** Find and print books by a given author. */
    public void findBookByAuthor(String author) {
        List<Book> result = bookRepository.findByAuthor(author);
        printSearchResults("author = \"" + author + "\"", result);
    }

    /** Find and print a book by ISBN. */
    public void findBookByIsbn(String isbn) {
        bookRepository.findByIsbn(isbn).ifPresentOrElse(
                book -> System.out.println("[FOUND] " + book),
                ()   -> System.out.println("[NOT FOUND] No book with ISBN: " + isbn)
        );
    }

    /** Find and print books published in a given year. */
    public void findBookByYear(int year) {
        List<Book> result = bookRepository.findByYear(year);
        printSearchResults("year = " + year, result);
    }

    /** Get the number of available copies for a book. */
    public int getAvailableCopies(String isbn) {
        return bookRepository.findByIsbn(isbn)
                .map(Book::getAvailableCopies)
                .orElse(-1);
    }

    // ── private helper ────────────────────────────────────────────────────────

    private void printSearchResults(String query, List<Book> results) {
        if (results.isEmpty()) {
            System.out.println("[SEARCH] No books found for " + query);
        } else {
            System.out.println("[SEARCH] Books matching " + query + ":");
            results.forEach(b -> System.out.println("  → " + b));
        }
    }
}
