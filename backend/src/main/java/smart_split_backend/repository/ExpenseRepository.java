// ExpenseRepository.java
package smart_split_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import smart_split_backend.entity.Expense;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByGroupId(Long groupId);
}