package smart_split_backend.service;

import org.springframework.stereotype.Service;
import smart_split_backend.service.dto.SettlementSuggestion;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

@Service
public class DebtSimplifierService {

    private record Balance(Long userId, BigDecimal amount) {}

    public List<SettlementSuggestion> simplify(Map<Long, BigDecimal> netBalances) {
        PriorityQueue<Balance> creditors = new PriorityQueue<>(
            Comparator.comparing(Balance::amount).reversed()
        );
        PriorityQueue<Balance> debtors = new PriorityQueue<>(
            Comparator.comparing(Balance::amount)
        );

        for (Map.Entry<Long, BigDecimal> entry : netBalances.entrySet()) {
            BigDecimal amount = entry.getValue().setScale(2, RoundingMode.HALF_UP);
            if (amount.compareTo(BigDecimal.ZERO) > 0) {
                creditors.add(new Balance(entry.getKey(), amount));
            } else if (amount.compareTo(BigDecimal.ZERO) < 0) {
                debtors.add(new Balance(entry.getKey(), amount));
            }
        }

        List<SettlementSuggestion> settlements = new ArrayList<>();

        while (!creditors.isEmpty() && !debtors.isEmpty()) {
            Balance creditor = creditors.poll();
            Balance debtor = debtors.poll();

            BigDecimal debtAmount = debtor.amount().abs();
            BigDecimal settled = creditor.amount().min(debtAmount);

            if (settled.compareTo(BigDecimal.ZERO) > 0) {
                settlements.add(new SettlementSuggestion(
                    debtor.userId(),
                    creditor.userId(),
                    settled
                ));
            }

            BigDecimal remainingCredit = creditor.amount().subtract(settled);
            BigDecimal remainingDebt = debtAmount.subtract(settled);

            if (remainingCredit.compareTo(BigDecimal.ZERO) > 0) {
                creditors.add(new Balance(creditor.userId(), remainingCredit));
            }
            if (remainingDebt.compareTo(BigDecimal.ZERO) > 0) {
                debtors.add(new Balance(debtor.userId(), remainingDebt.negate()));
            }
        }

        return settlements;
    }
}
