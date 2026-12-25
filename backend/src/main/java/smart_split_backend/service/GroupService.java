package smart_split_backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import smart_split_backend.dto.CreateGroupRequest;
import smart_split_backend.entity.Group;
import smart_split_backend.entity.GroupMember;
import smart_split_backend.entity.User;
import smart_split_backend.repository.GroupMemberRepository;
import smart_split_backend.repository.GroupRepository;
import smart_split_backend.repository.UserRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GroupService {

    private final GroupRepository groupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final UserRepository userRepository;

    @Transactional
    public Group createGroup(CreateGroupRequest request) {
        User creator = userRepository.findById(request.createdByUserId())
            .orElseThrow(() -> new IllegalArgumentException("Creator not found: " + request.createdByUserId()));

        Group group = groupRepository.save(
            Group.builder()
                .name(request.name())
                .createdBy(creator)
                .build()
        );

        // Add creator and all requested members
        List<Long> memberIds = request.memberUserIds() != null ? request.memberUserIds() : List.of();
        if (!memberIds.contains(creator.getId())) {
            addMember(group, creator);
        }
        for (Long userId : memberIds) {
            User member = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
            addMember(group, member);
        }

        return group;
    }

    public List<Group> getAllGroups() {
        return groupRepository.findAll();
    }

    public Group getGroup(Long groupId) {
        return groupRepository.findById(groupId)
            .orElseThrow(() -> new IllegalArgumentException("Group not found: " + groupId));
    }

    private void addMember(Group group, User user) {
        groupMemberRepository.save(
            GroupMember.builder()
                .group(group)
                .user(user)
                .build()
        );
    }
}