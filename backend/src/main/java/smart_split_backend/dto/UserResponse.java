package smart_split_backend.dto;

public record UserResponse(
    Long id,
    String name,
    String email
) {}