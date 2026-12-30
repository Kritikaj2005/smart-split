package smart_split_backend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import smart_split_backend.dto.CreateExpenseRequest;
import smart_split_backend.dto.CreateExpenseResponse;
import smart_split_backend.dto.GroupBalanceResponse;
import smart_split_backend.service.ExpenseService;

import java.util.List;

@RestController
@RequestMapping("/api/groups/{groupId}")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;

    @PostMapping("/expenses")
    @ResponseStatus(HttpStatus.CREATED)
    public CreateExpenseResponse addExpense(
        @PathVariable Long groupId,
        @RequestBody CreateExpenseRequest request
    ) {
        return expenseService.addExpense(groupId, request);
    }

    @GetMapping("/expenses")
    public List<CreateExpenseResponse> getGroupExpenses(@PathVariable Long groupId) {
        return expenseService.getGroupExpenses(groupId);
    }

    @GetMapping("/balances")
    public GroupBalanceResponse getGroupBalances(@PathVariable Long groupId) {
        return expenseService.getGroupBalances(groupId);
    }
}