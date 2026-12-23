// ExpenseSplitRepository.java
package smart_split_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import smart_split_backend.entity.ExpenseSplit;
import java.util.List;

public interface ExpenseSplitRepository extends JpaRepository<ExpenseSplit, Long> {
    List<ExpenseSplit> findByExpenseId(Long expenseId);
}