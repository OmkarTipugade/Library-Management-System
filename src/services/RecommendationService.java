package services;

import entity.Book;
import entity.BorrowRecord;
import repository.IBorrowRepository;
import repository.IBookRepository;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Generates book recommendations for a patron based on their borrowing history.
 *
 * Algorithm (genre-frequency scoring):
 *  1. Collect all genres from the patron's borrow history.
 *  2. Build a frequency map: genre → how many times the patron borrowed it.
 *  3. Score every book in the catalogue by its genre frequency.
 *  4. Exclude books the patron has already borrowed (any status).
 *  5. Return the top-N books sorted by score descending.
 *
 * SOLID Compliance:
 *  S – Single Responsibility: only recommendation logic lives here.
 *  D – Dependency Inversion: depends on repository abstractions, not  on
 *      concrete storage.
 *  O – Open/Closed: the scoring algorithm can be extended (e.g., author-based
 *      or rating-based) by sub-classing or delegating to a strategy.
 */
public class RecommendationService {

    private final IBookRepository   bookRepository;
    private final IBorrowRepository borrowRepository;

    public RecommendationService(IBookRepository bookRepository, IBorrowRepository borrowRepository) {
        this.bookRepository  = bookRepository;
        this.borrowRepository = borrowRepository;
    }

    /**
     * Return the top-N recommended books for a patron.
     *
     * @param patronId the patron to generate recommendations for
     * @param topN     maximum number of books to return
     * @return ordered list of recommended books (highest relevance first)
     */
    public List<Book> getRecommendations(int patronId, int topN) {
        List<BorrowRecord> history = borrowRepository.findAllByPatron(patronId);

        // Set of ISBNs the patron has already read (any status)
        Set<String> alreadyRead = history.stream()
                .map(r -> r.getBook().getIsbn())
                .collect(Collectors.toSet());

        // Build genre frequency map from borrow history
        Map<String, Long> genreFrequency = history.stream()
                .collect(Collectors.groupingBy(
                        r -> r.getBook().getGenre(),
                        Collectors.counting()
                ));

        if (genreFrequency.isEmpty()) {
            // No history — return most-available books as a cold-start fallback
            return bookRepository.getAllBooks().stream()
                    .filter(b -> !alreadyRead.contains(b.getIsbn()))
                    .sorted(Comparator.comparingInt(Book::getAvailableCopies).reversed())
                    .limit(topN)
                    .collect(Collectors.toList());
        }

        // Score all catalogue books; exclude already-read books
        return bookRepository.getAllBooks().stream()
                .filter(b -> !alreadyRead.contains(b.getIsbn()))
                .sorted(Comparator
                        .comparingLong((Book b) -> genreFrequency.getOrDefault(b.getGenre(), 0L))
                        .reversed())
                .limit(topN)
                .collect(Collectors.toList());
    }

    /**
     * Print the top-N recommendations for a patron to the console.
     */
    public void printRecommendations(int patronId, int topN) {
        List<Book> recs = getRecommendations(patronId, topN);
        System.out.println("\n──── Top-" + topN + " Recommendations for Patron ID " + patronId + " ────");
        if (recs.isEmpty()) {
            System.out.println("  No recommendations available (all books already read, or catalogue empty).");
        } else {
            for (int i = 0; i < recs.size(); i++) {
                System.out.println("  " + (i + 1) + ". " + recs.get(i));
            }
        }
        System.out.println("────────────────────────────────────────────────────────\n");
    }
}
