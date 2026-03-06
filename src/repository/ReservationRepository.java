package repository;

import entity.Reservation;
import entity.Reservation.Status;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * In-memory implementation of IReservationRepository.
 *
 * Reservations are stored in insertion order so that FIFO fulfillment is natural.
 *
 * Open/Closed Principle: can be swapped for a persistent implementation.
 * Single Responsibility: manages only Reservation record storage.
 */
public class ReservationRepository implements IReservationRepository {

    private final List<Reservation> reservations = new ArrayList<>();

    @Override
    public void save(Reservation reservation) {
        reservations.add(reservation);
    }

    @Override
    public Optional<Reservation> findFirstPendingByIsbn(String isbn) {
        return reservations.stream()
                .filter(r -> r.getIsbn().equals(isbn) && r.getStatus() == Status.PENDING)
                .findFirst();  // FIFO – first inserted is first found
    }

    @Override
    public List<Reservation> findAllByPatron(int patronId) {
        return reservations.stream()
                .filter(r -> r.getPatron().getId() == patronId)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Reservation> findPendingByPatronAndIsbn(int patronId, String isbn) {
        return reservations.stream()
                .filter(r -> r.getPatron().getId() == patronId
                        && r.getIsbn().equals(isbn)
                        && r.getStatus() == Status.PENDING)
                .findFirst();
    }

    @Override
    public boolean cancelReservation(int patronId, String isbn) {
        return findPendingByPatronAndIsbn(patronId, isbn)
                .map(r -> { r.setStatus(Status.CANCELLED); return true; })
                .orElse(false);
    }
}
