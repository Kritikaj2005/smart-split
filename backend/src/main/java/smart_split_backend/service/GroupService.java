package smart_split_backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import smart_split_backend.dto.CreateGroupRequest;
import smart_split_backend.dto.GroupResponse;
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
    public GroupResponse createGroup(CreateGroupRequest request) {
        User creator = userRepository.findById(request.createdByUserId())
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + request.createdByUserId()));

        Group group = groupRepository.save(
            Group.builder()
                .name(request.name())
                .createdBy(creator)
                .build()
        );

        // Creator ko member add karo
        groupMemberRepository.save(
            GroupMember.builder()
                .group(group)
                .user(creator)
                .build()
        );

        // Baaki members add karo (duplicate skip karke)
        if (request.memberUserIds() != null) {
            for (Long memberId : request.memberUserIds()) {
                if (!memberId.equals(creator.getId())) {
                    User member = userRepository.findById(memberId)
                        .orElseThrow(() -> new IllegalArgumentException("User not found: " + memberId));
                    groupMemberRepository.save(
                        GroupMember.builder()
                            .group(group)
                            .user(member)
                            .build()
                    );
                }
            }
        }

        return GroupResponse.from(group);
    }

    @Transactional(readOnly = true)
    public GroupResponse getGroup(Long groupId) {
        Group group = groupRepository.findById(groupId)
            .orElseThrow(() -> new IllegalArgumentException("Group not found: " + groupId));
        return GroupResponse.from(group);
    }

    @Transactional(readOnly = true)
    public List<GroupResponse> getAllGroups() {
        return groupRepository.findAll().stream()
            .map(GroupResponse::from)
            .toList();
    }
}