package repository;

import entity.Branch;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * In-memory implementation of IBranchRepository.
 *
 * Open/Closed Principle: can be swapped for a DB-backed implementation.
 * Single Responsibility: manages only the in-memory storage of Branch objects.
 */
public class BranchRepository implements IBranchRepository {

    private final List<Branch> branches = new ArrayList<>();

    @Override
    public void addBranch(Branch branch) {
        branches.add(branch);
    }

    @Override
    public Optional<Branch> findById(int id) {
        return branches.stream()
                .filter(b -> b.getId() == id)
                .findFirst();
    }

    @Override
    public List<Branch> getAllBranches() {
        return new ArrayList<>(branches);
    }
}
