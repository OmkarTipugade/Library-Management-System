package repository;

import entity.Book;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Book data access.
 *
 * Interface Segregation Principle: only book-related data operations live here.
 * Dependency Inversion Principle: service layer depends on this abstraction,
 * not on a concrete storage implementation.
 */
public interface IBookRepository {
    void addBook(Book book);
    void removeBook(String isbn);
    Optional<Book> findByIsbn(String isbn);
    List<Book> findByTitle(String title);
    List<Book> findByAuthor(String author);
    List<Book> findByYear(int year);
    List<Book> getAllBooks();
}
