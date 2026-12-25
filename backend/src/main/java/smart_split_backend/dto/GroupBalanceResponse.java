package smart_split_backend.dto;

import smart_split_backend.dto.SettlementSuggestion;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record GroupBalanceResponse(
    Long groupId,
    Map<Long, BigDecimal> netBalances,
    List<SettlementSuggestion> suggestedSettlements
) {}