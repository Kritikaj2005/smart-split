package smart_split_backend.dto;

import java.util.List;

public record CreateGroupRequest(
    String name,
    Long createdByUserId,
    List<Long> memberUserIds
) {}