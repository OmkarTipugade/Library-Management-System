package entity;

import java.time.LocalDate;


public class BorrowRecord {

    public enum Status {
        BORROWED,
        RETURNED
    }

    private final Patron patron;
    private final Book book;
    private final LocalDate borrowDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;
    private Status status;

    public BorrowRecord(Patron patron, Book book, LocalDate borrowDate, LocalDate dueDate) {
        this.patron = patron;
        this.book = book;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.status = Status.BORROWED;
    }

    public Patron getPatron() { return patron; }
    public Book getBook()     { return book; }

    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getDueDate()    { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }

    public Status getStatus() { return status; }

    public void markReturned(LocalDate returnDate) {
        this.returnDate = returnDate;
        this.status = Status.RETURNED;
    }

    @Override
    public String toString() {
        return "BorrowRecord [patron=" + patron.getName()
                + ", book=" + book.getTitle()
                + ", isbn=" + book.getIsbn()
                + ", borrowDate=" + borrowDate
                + ", dueDate=" + dueDate
                + ", returnDate=" + (returnDate != null ? returnDate : "N/A")
                + ", status=" + status + "]";
    }
}
