package entity;

import java.time.LocalDate;

/**
 * Represents a patron's reservation for a book that is currently unavailable.
 *
 * Single Responsibility: holds reservation data only.
 */
public class Reservation {

    public enum Status {
        PENDING,
        FULFILLED,
        CANCELLED
    }

    private final Patron patron;
    private final String isbn;
    private final LocalDate reservationDate;
    private Status status;

    public Reservation(Patron patron, String isbn, LocalDate reservationDate) {
        this.patron          = patron;
        this.isbn            = isbn;
        this.reservationDate = reservationDate;
        this.status          = Status.PENDING;
    }

    public Patron getPatron()          { return patron; }
    public String getIsbn()            { return isbn; }
    public LocalDate getReservationDate() { return reservationDate; }
    public Status getStatus()          { return status; }

    public void setStatus(Status status) { this.status = status; }

    @Override
    public String toString() {
        return "Reservation [patron=" + patron.getName()
                + ", isbn=" + isbn
                + ", date=" + reservationDate
                + ", status=" + status + "]";
    }
}
