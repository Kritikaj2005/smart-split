package smart_split_backend.service;

import org.junit.jupiter.api.Test;
import smart_split_backend.service.dto.SettlementSuggestion;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DebtSimplifierServiceTest {

    private final DebtSimplifierService service = new DebtSimplifierService();

    @Test
    void shouldSimplifyThreeWayDebt() {
        // User 1 is owed 100, User 2 owes 60, User 3 owes 40
        Map<Long, BigDecimal> balances = Map.of(
            1L, new BigDecimal("100.00"),
            2L, new BigDecimal("-60.00"),
            3L, new BigDecimal("-40.00")
        );

        List<SettlementSuggestion> result = service.simplify(balances);

        assertEquals(2, result.size());
        assertEquals(new SettlementSuggestion(2L, 1L, new BigDecimal("60.00")), result.get(0));
        assertEquals(new SettlementSuggestion(3L, 1L, new BigDecimal("40.00")), result.get(1));
    }

    @Test
    void shouldReturnEmptyWhenAlreadySettled() {
        Map<Long, BigDecimal> balances = Map.of(
            1L, BigDecimal.ZERO,
            2L, BigDecimal.ZERO
        );

        assertTrue(service.simplify(balances).isEmpty());
    }
}