// GroupRepository.java
package smart_split_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import smart_split_backend.entity.Group;

public interface GroupRepository extends JpaRepository<Group, Long> {}