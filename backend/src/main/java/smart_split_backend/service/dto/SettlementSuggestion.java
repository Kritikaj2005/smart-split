package smart_split_backend.service.dto;

import java.math.BigDecimal;

public record SettlementSuggestion(
    Long fromUserId,
    Long toUserId,
    BigDecimal amount
) {}