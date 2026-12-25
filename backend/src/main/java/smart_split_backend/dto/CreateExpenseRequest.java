package smart_split_backend.dto;

import java.math.BigDecimal;
import java.util.Map;

public record CreateExpenseRequest(
    Long paidByUserId,
    String description,
    BigDecimal amount,
    Map<Long, BigDecimal> splits // userId -> amountOwed
) {}