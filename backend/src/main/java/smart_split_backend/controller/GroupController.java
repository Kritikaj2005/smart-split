package smart_split_backend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import smart_split_backend.dto.CreateGroupRequest;
import smart_split_backend.dto.SettlementSuggestion;
import smart_split_backend.dto.GroupResponse;
import smart_split_backend.service.GroupService;
import smart_split_backend.service.ExpenseService;

import java.util.List;

@RestController
@RequestMapping("/api/groups")
@RequiredArgsConstructor
public class GroupController {

    private final GroupService groupService;
    private final ExpenseService expenseService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GroupResponse createGroup(@RequestBody CreateGroupRequest request) {
        return groupService.createGroup(request);
    }

    @GetMapping
    public List<GroupResponse> getAllGroups() {
        return groupService.getAllGroups();
    }

    @GetMapping("/{groupId}")
    public GroupResponse getGroup(@PathVariable Long groupId) {
        return groupService.getGroup(groupId);
    }

    @PostMapping("/{groupId}/settlements")
    public ResponseEntity<Void> recordSettlement(
        @PathVariable Long groupId,
        @RequestBody SettlementSuggestion request) {
        expenseService.recordSettlement(groupId, request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}