package repository;

import entity.Branch;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Branch data access.
 *
 * Interface Segregation Principle: only branch-related storage operations live here.
 * Dependency Inversion Principle: BranchService depends on this abstraction.
 */
public interface IBranchRepository {
    void addBranch(Branch branch);
    Optional<Branch> findById(int id);
    List<Branch> getAllBranches();
}
