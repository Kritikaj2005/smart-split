package smart_split_backend.dto;

import smart_split_backend.entity.Group;
import java.time.Instant;

public record GroupResponse(
    Long id,
    String name,
    Long createdByUserId,
    String createdByName,
    Instant createdAt
) {
    public static GroupResponse from(Group group) {
        return new GroupResponse(
            group.getId(),
            group.getName(),
            group.getCreatedBy().getId(),
            group.getCreatedBy().getName(),
            group.getCreatedAt()
        );
    }
}