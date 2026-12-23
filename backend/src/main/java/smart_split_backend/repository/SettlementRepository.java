// SettlementRepository.java
package smart_split_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import smart_split_backend.entity.Settlement;
import java.util.List;

public interface SettlementRepository extends JpaRepository<Settlement, Long> {
    List<Settlement> findByGroupId(Long groupId);
}