// GroupMemberRepository.java
package smart_split_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import smart_split_backend.entity.GroupMember;
import java.util.List;

public interface GroupMemberRepository extends JpaRepository<GroupMember, Long> {
    List<GroupMember> findByGroupId(Long groupId);
}