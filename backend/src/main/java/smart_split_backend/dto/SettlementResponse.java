package smart_split_backend.dto;

import java.math.BigDecimal;

public record SettlementResponse(
    Long fromUserId,
    Long toUserId,
    BigDecimal amount
) {}