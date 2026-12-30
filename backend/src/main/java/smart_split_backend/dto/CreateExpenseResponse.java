package smart_split_backend.dto;

import smart_split_backend.entity.Expense;
import java.math.BigDecimal;
import java.time.Instant;

public record CreateExpenseResponse(
    Long id,
    Long groupId,
    Long paidByUserId,
    String paidByName,
    String description,
    BigDecimal amount,
    Instant createdAt
) {
    public static CreateExpenseResponse from(Expense expense) {
        return new CreateExpenseResponse(
            expense.getId(),
            expense.getGroup().getId(),
            expense.getPaidBy().getId(),
            expense.getPaidBy().getName(),
            expense.getDescription(),
            expense.getAmount(),
            expense.getCreatedAt()
        );
    }
}