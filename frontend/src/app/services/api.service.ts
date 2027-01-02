import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  CreateExpenseRequest,
  CreateExpenseResponse,
  CreateGroupRequest,
  CreateUserRequest,
  GroupBalanceResponse,
  GroupResponse,
  SettlementResponse,
  UserResponse
} from '../models/smart-split.models';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = 'http://localhost:8080/api';

  // --- Users ---
  getUsers(): Observable<UserResponse[]> {
    return this.http.get<UserResponse[]>(`${this.baseUrl}/users`);
  }

  createUser(payload: CreateUserRequest): Observable<UserResponse> {
    return this.http.post<UserResponse>(`${this.baseUrl}/users`, payload);
  }

  // --- Groups ---
  getGroups(): Observable<GroupResponse[]> {
    return this.http.get<GroupResponse[]>(`${this.baseUrl}/groups`);
  }

  getGroup(groupId: number): Observable<GroupResponse> {
    return this.http.get<GroupResponse>(`${this.baseUrl}/groups/${groupId}`);
  }

  createGroup(request: CreateGroupRequest): Observable<GroupResponse> {
    return this.http.post<GroupResponse>(`${this.baseUrl}/groups`, request);
  }

  // --- Expenses ---
  getExpenses(groupId: number): Observable<CreateExpenseResponse[]> {
    return this.http.get<CreateExpenseResponse[]>(`${this.baseUrl}/groups/${groupId}/expenses`);
  }

  addExpense(groupId: number, request: CreateExpenseRequest): Observable<CreateExpenseResponse> {
    return this.http.post<CreateExpenseResponse>(`${this.baseUrl}/groups/${groupId}/expenses`, request);
  }

  getBalances(groupId: number): Observable<GroupBalanceResponse> {
    return this.http.get<GroupBalanceResponse>(`${this.baseUrl}/groups/${groupId}/balances`);
  }

  getSettlements(groupId: number): Observable<SettlementResponse[]> {
    return this.http.get<SettlementResponse[]>(`${this.baseUrl}/groups/${groupId}/settlements`);
  }

  recordSettlement(
    groupId: number,
    request: { fromUserId: number; toUserId: number; amount: number }
  ): Observable<void> {
    return this.http.post<void>(`${this.baseUrl}/groups/${groupId}/settlements`, request);
  }
}