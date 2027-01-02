import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ApiService } from '../../services/api.service';
import { GroupResponse , UserResponse} from '../../models/smart-split.models';

@Component({
  selector: 'app-groups',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './groups.component.html',
  styleUrl: './groups.component.css'
})
export class GroupsComponent implements OnInit {
  private readonly api = inject(ApiService);

  users: UserResponse[] = [];
  groups: GroupResponse[] = [];
  loading = true;
  error = '';
  success = '';

  //add user form 
  newUserName = '';
  newUserEmail = '';
  addingUser = false;

  newGroupName = '';
  createdByUserId: number | null = null;
  selectedMemberIds = new Set<number>();
  creatingGroup = false;

  ngOnInit(): void {
    this.loadData();
  }

  loadData(): void {
    this.loading = true;
    this.error = '';

    this.api.getUsers().subscribe({
      next: (users) => {
        this.users = users;
        if (users.length > 0 && this.createdByUserId === null) {
          this.createdByUserId = users[0].id;
        }
      },
      error: () => {
        this.error = 'Failed to load users. Make sure Spring Boot is running on port 8080.';
      }
    });

    this.api.getGroups().subscribe({
      next: (groups) => {
        this.groups = groups;
        this.loading = false;
      },
      error: () => {
        this.error = 'Failed to load groups. Make sure Spring Boot is running on port 8080.';
        this.loading = false;
      }
    });
  }

  addUser(): void {
    if (!this.newUserName.trim() || !this.newUserEmail.trim()) return;

    this.addingUser = true;
    this.error = '';
    this.success = '';

    this.api
      .createUser({
        name: this.newUserName.trim(),
        email: this.newUserEmail.trim()
      })
      .subscribe({
        next: (created) => {
          this.users = [...this.users, created];
          if (this.createdByUserId === null) {
            this.createdByUserId = created.id;
          }
          this.selectedMemberIds.add(created.id);
          this.newUserName = '';
          this.newUserEmail = '';
          this.success = `Added ${created.name} (ID #${created.id}).`;
          this.addingUser = false;
        },
        error: () => {
          this.error = 'Could not add user. Check if the email is valid and not already used.';
          this.addingUser = false;
        }
      });
  }

  toggleMember(userId: number, checked: boolean): void {
    if (checked) {
      this.selectedMemberIds.add(userId);
    } else {
      this.selectedMemberIds.delete(userId);
    }
  }

  createGroup(): void {
    if (!this.newGroupName.trim() || !this.createdByUserId) return;

    const memberIds = new Set(this.selectedMemberIds);
    memberIds.add(Number(this.createdByUserId));

    this.creatingGroup = true;
    this.error = '';
    this.success = '';

    this.api
      .createGroup({
        name: this.newGroupName.trim(),
        createdByUserId: Number(this.createdByUserId),
        memberUserIds: Array.from(memberIds)
      })
      .subscribe({
        next: (created) => {
          this.groups = [created, ...this.groups];
          this.newGroupName = '';
          this.selectedMemberIds.clear();
          this.success = `Created group "${created.name}".`;
          this.creatingGroup = false;
        },
        error: () => {
          this.error = 'Could not create group. Make sure you have at least one user selected.';
          this.creatingGroup = false;
        }
      });
  }
}