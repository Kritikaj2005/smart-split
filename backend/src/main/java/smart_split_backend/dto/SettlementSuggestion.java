package smart_split_backend.dto;

import java.math.BigDecimal;

public record SettlementSuggestion(
    Long fromUserId,
    Long toUserId,
    BigDecimal amount
) {}
