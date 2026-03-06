package repository;

import entity.BorrowRecord;
import entity.BorrowRecord.Status;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * In-memory implementation of IBorrowRepository.
 *
 * Open/Closed Principle: can be swapped for a DB-backed impl without
 * modifying callers.
 * Single Responsibility: manages only the in-memory storage of BorrowRecords.
 */
public class BorrowRepository implements IBorrowRepository {

    private final List<BorrowRecord> records = new ArrayList<>();

    @Override
    public void save(BorrowRecord record) {
        records.add(record);
    }

    @Override
    public Optional<BorrowRecord> findActiveByPatronAndIsbn(int patronId, String isbn) {
        return records.stream()
                .filter(r -> r.getPatron().getId() == patronId
                        && r.getBook().getIsbn().equals(isbn)
                        && r.getStatus() == Status.BORROWED)
                .findFirst();
    }

    @Override
    public List<BorrowRecord> findAllByPatron(int patronId) {
        return records.stream()
                .filter(r -> r.getPatron().getId() == patronId)
                .collect(Collectors.toList());
    }

    @Override
    public List<BorrowRecord> findAllActive() {
        return records.stream()
                .filter(r -> r.getStatus() == Status.BORROWED)
                .collect(Collectors.toList());
    }

    @Override
    public List<BorrowRecord> findAll() {
        return new ArrayList<>(records);
    }
}
