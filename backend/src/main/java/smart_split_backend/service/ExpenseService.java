package smart_split_backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import smart_split_backend.dto.CreateExpenseRequest;
import smart_split_backend.dto.CreateExpenseResponse;
import smart_split_backend.dto.GroupBalanceResponse;
import smart_split_backend.dto.SettlementSuggestion;
import smart_split_backend.entity.*;
import smart_split_backend.repository.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final GroupRepository groupRepository;
    private final UserRepository userRepository;
    private final ExpenseRepository expenseRepository;
    private final ExpenseSplitRepository expenseSplitRepository;
    private final SettlementRepository settlementRepository;
    private final DebtSimplifierService debtSimplifierService;

    @Transactional
    public CreateExpenseResponse addExpense(Long groupId, CreateExpenseRequest request) {
        Group group = groupRepository.findById(groupId)
            .orElseThrow(() -> new IllegalArgumentException("Group not found: " + groupId));
        User paidBy = userRepository.findById(request.paidByUserId())
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + request.paidByUserId()));

        // Validate that split amounts add up to the total expense
        BigDecimal splitSum = request.splits().values().stream()
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (splitSum.compareTo(request.amount()) != 0) {
            throw new IllegalArgumentException("Split amounts must equal total expense amount");
        }

        Expense expense = expenseRepository.save(
            Expense.builder()
                .group(group)
                .paidBy(paidBy)
                .description(request.description())
                .amount(request.amount())
                .baseCurrencyAmount(request.amount())
                .build()
        );

        for (Map.Entry<Long, BigDecimal> entry : request.splits().entrySet()) {
            User member = userRepository.findById(entry.getKey())
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + entry.getKey()));
            expenseSplitRepository.save(
                ExpenseSplit.builder()
                    .expense(expense)
                    .user(member)
                    .amountOwed(entry.getValue())
                    .build()
            );
        }

        return CreateExpenseResponse.from(expense);
    }

    @Transactional(readOnly = true)
    public List<CreateExpenseResponse> getGroupExpenses(Long groupId) {
        return expenseRepository.findByGroupId(groupId).stream()
            .map(CreateExpenseResponse::from)
            .toList();
    }

    @Transactional(readOnly = true)
    public GroupBalanceResponse getGroupBalances(Long groupId) {
        Map<Long, BigDecimal> netBalances = new HashMap<>();

        // 1. Add what each user paid (+) and subtract what they owe (-)
        for (Expense expense : expenseRepository.findByGroupId(groupId)) {
            netBalances.merge(expense.getPaidBy().getId(), expense.getAmount(), BigDecimal::add);

            for (ExpenseSplit split : expenseSplitRepository.findByExpenseId(expense.getId())) {
                netBalances.merge(split.getUser().getId(), split.getAmountOwed().negate(), BigDecimal::add);
            }
        }

        // 2. Apply recorded settlements (payer's debt decreases +, receiver's credit decreases -)
        for (Settlement s : settlementRepository.findByGroupId(groupId)) {
            netBalances.merge(s.getFromUser().getId(), s.getAmount(), BigDecimal::add);
            netBalances.merge(s.getToUser().getId(), s.getAmount().negate(), BigDecimal::add);
        }

        List<SettlementSuggestion> suggestions = debtSimplifierService.simplify(netBalances);
        return new GroupBalanceResponse(groupId, netBalances, suggestions);
    }

    @Transactional(readOnly = true)
    public List<SettlementSuggestion> getGroupSettlements(Long groupId) {
        return getGroupBalances(groupId).suggestedSettlements();
    }

    @Transactional
    public void recordSettlement(Long groupId, SettlementSuggestion request) {
        Group group = groupRepository.findById(groupId)
            .orElseThrow(() -> new IllegalArgumentException("Group not found: " + groupId));
        User fromUser = userRepository.findById(request.fromUserId())
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + request.fromUserId()));
        User toUser = userRepository.findById(request.toUserId())
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + request.toUserId()));

        settlementRepository.save(
            Settlement.builder()
                .group(group)
                .fromUser(fromUser)
                .toUser(toUser)
                .amount(request.amount())
                .build()
        );
    }
}