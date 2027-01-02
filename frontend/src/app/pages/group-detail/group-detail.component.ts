import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ApiService } from '../../services/api.service';
import {
  BalanceResponse,
  CreateExpenseResponse,
  GroupBalanceResponse,
  GroupResponse,
  SettlementResponse,
  UserResponse
} from '../../models/smart-split.models';

@Component({
  selector: 'app-group-detail',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './group-detail.component.html',
  styleUrl: './group-detail.component.css'
})
export class GroupDetailComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly api = inject(ApiService);

  groupId!: number;
  group: GroupResponse | null = null;
  users: UserResponse[] = [];
  expenses: CreateExpenseResponse[] = [];
  balances: BalanceResponse[] = [];
  settlements: SettlementResponse[] = [];

  loading = true;
  error = '';
  success = '';

  // Add Expense form
  description = '';
  totalAmount: number | null = null;
  paidByUserId: number | null = null;
  selectedSplitUserIds = new Set<number>();
  addingExpense = false;

  ngOnInit(): void {
    this.groupId = Number(this.route.snapshot.paramMap.get('id'));
    this.loadAll();
  }

  loadAll(): void {
    this.loading = true;
    this.error = '';

    this.api.getUsers().subscribe({
      next: (users) => {
        this.users = users;
        if (users.length > 0 && this.paidByUserId === null) {
          this.paidByUserId = users[0].id;
        }
        this.selectedSplitUserIds = new Set(users.map((u) => u.id));
      }
    });

    this.api.getGroup(this.groupId).subscribe({
      next: (group) => (this.group = group),
      error: () => (this.error = 'Could not load group details.')
    });

    this.api.getExpenses(this.groupId).subscribe({
      next: (expenses) => {
        this.expenses = expenses;
        this.loading = false;
      },
      error: () => {
        this.error = 'Could not load expenses.';
        this.loading = false;
      }
    });

    this.refreshBalances();
  }

  toggleSplitUser(userId: number, checked: boolean): void {
    if (checked) {
      this.selectedSplitUserIds.add(userId);
    } else {
      this.selectedSplitUserIds.delete(userId);
    }
  }
  getUserName(userId: number | string | undefined): string {
    if (userId === undefined || userId === null) return 'Unknown';
    const user = this.users.find((u) => u.id === Number(userId));
    return user ? user.name : `User #${userId}`;
  }

  refreshBalances(): void {
    this.api.getBalances(this.groupId).subscribe({
      next: (res: any) => {
        // Backend returns { groupId, netBalances: { "1": 7500, "2": -2500 }, ... }
        const map = res?.netBalances ?? res?.balances;
        if (map && !Array.isArray(map) && typeof map === 'object') {
          this.balances = Object.entries(map).map(([userId, netBalance]) => ({
            userId: Number(userId),
            userName: this.getUserName(userId),
            netBalance: Number(netBalance)
          }));
        } else if (Array.isArray(res)) {
          this.balances = res;
        }
      },
      error: (err) => console.error('Failed to load balances:', err)
    });

    this.api.getSettlements(this.groupId).subscribe({
      next: (settlements: any[]) => {
        this.settlements = settlements.map((s) => ({
          ...s,
          fromUserName: s.fromUserName || this.getUserName(s.fromUserId ?? s.from),
          toUserName: s.toUserName || this.getUserName(s.toUserId ?? s.to)
        }));
      },
      error: (err) => console.error('Failed to load settlements:', err)
    });
  }

//   refreshBalances(): void {
//     this.api.getBalances(this.groupId).subscribe({
//       next: (res: GroupBalanceResponse) => {
//         this.balances = Array.isArray(res) ? res : (res as { balances?: BalanceResponse[] }).balances ?? [];
//       },
//       error: (err) => console.error('Failed to load balances:', err)
//     });

//     this.api.getSettlements(this.groupId).subscribe({
//       next: (settlements: SettlementResponse[]) => {
//         this.settlements = settlements;
//       },
//       error: (err) => console.error('Failed to load settlements:', err)
//     });
//   }

  addExpense(): void {
    if (!this.description.trim() || !this.totalAmount || this.totalAmount <= 0 || !this.paidByUserId) {
      return;
    }
    const participants = Array.from(this.selectedSplitUserIds);
    if (participants.length === 0) {
      this.error = 'Select at least one person to split this expense with.';
      return;
    }

    const total = Number(this.totalAmount);
    const baseShare = Math.floor((total / participants.length) * 100) / 100;
    const remainder = Math.round((total - baseShare * participants.length) * 100) / 100;

    // Build Record<number, number> (e.g., { 1: 500, 2: 500 })
    const splitsMap: Record<number, number> = {};
    participants.forEach((userId, index) => {
      splitsMap[userId] = index === 0 ? Math.round((baseShare + remainder) * 100) / 100 : baseShare;
    });

    this.addingExpense = true;
    this.error = '';
    this.success = '';

    this.api
      .addExpense(this.groupId, {
        description: this.description.trim(),
        amount: Number(this.totalAmount),
        totalAmount: Number(this.totalAmount),
        paidByUserId: Number(this.paidByUserId),
        splitType: 'EQUAL',
        splits: splitsMap
      })
      .subscribe({
        next: (created) => {
          this.expenses = [created, ...this.expenses];
          this.description = '';
          this.totalAmount = null;
          this.success = `Added "${created.description}".`;
          this.addingExpense = false;
          this.refreshBalances();
        },
        error: () => {
          this.error = 'Could not add expense. Check the backend console for details.';
          this.addingExpense = false;
        }
      });
  }
  
  settlingKey: string | null = null;

  markAsSettled(s: SettlementResponse): void {
    const fromUserId = Number(s.fromUserId);
    const toUserId = Number(s.toUserId);
    const amount = Number(s.amount);

    if (!fromUserId || !toUserId || !amount) return;

    const key = `${fromUserId}-${toUserId}`;
    this.settlingKey = key;
    this.error = '';
    this.success = '';

    this.api.recordSettlement(this.groupId, { fromUserId, toUserId, amount }).subscribe({
      next: () => {
        const fromName = s.fromUserName || this.getUserName(fromUserId);
        const toName = s.toUserName || this.getUserName(toUserId);
        this.success = `Recorded settlement: ${fromName} paid ${toName} ₹${amount.toFixed(2)}.`;
        this.settlingKey = null;
        this.refreshBalances();
      },
      error: (err) => {
        console.error('Failed to record settlement:', err);
        this.error = 'Could not record settlement.';
        this.settlingKey = null;
      }
    });
  }
}