export interface GroupResponse {
  id: number;
  name: string;
  createdByUserId: number;
  createdByName: string;
  createdAt: string;
}

export interface CreateGroupRequest {
  name: string;
  createdByUserId: number;
  memberUserIds: number[];
}

export interface CreateExpenseRequest {
  paidByUserId: number;
  description: string;
  amount: number;
  splits: Record<number, number>;
}

export interface CreateExpenseResponse {
  id: number;
  groupId: number;
  paidByUserId: number;
  paidByName: string;
  description: string;
  amount: number;
  createdAt: string;
  splitType?: string;
}

export interface SettlementSuggestion {
  fromUserId: number;
  toUserId: number;
  amount: number;
}

export interface GroupBalanceResponse {
  groupId: number;
  netBalances: Record<number, number>;
  suggestions: SettlementSuggestion[];
}

export interface UserResponse {
  id: number;
  name: string;
  email: string;
}

export interface CreateUserRequest {
  name: string;
  email: string;
}

export interface ExpenseSplitRequest {
  userId: number;
  amount: number;
}

export interface CreateExpenseRequest {
  description: string;
  totalAmount: number;
  paidByUserId: number;
  splitType: 'EQUAL' | 'EXACT';
  splits: Record<number, number>;
}

export interface ExpenseResponse {
  id: number;
  description: string;
  totalAmount: number;
  paidByUserId: number;
  paidByName: string;
  splitType: string;
  createdAt?: string;
}

export interface BalanceResponse {
  userId: number;
  userName: string;
  netBalance: number;
}

export interface SettlementResponse {
  fromUserId: number;
  fromUserName: string;
  toUserId: number;
  toUserName: string;
  amount: number;
}