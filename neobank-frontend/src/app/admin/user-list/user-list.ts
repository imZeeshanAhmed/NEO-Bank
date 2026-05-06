import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Auth } from '../../core/auth';
import { TokenStorage } from '../../core/token-storage';
import { User } from '../../models/user.model';
import { ToastService } from '../../core/toast.service';

@Component({
  selector: 'app-user-list',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './user-list.html',
  styleUrl: './user-list.scss'
})
export class UserListComponent implements OnInit {
  allUsers: User[] = [];
  loadingUsers = false;
  togglingId: number | null = null;

  constructor(private authService: Auth, public ts: TokenStorage, private toast: ToastService) {}

  ngOnInit() {
    this.loadUsers();
  }

  loadUsers() {
    this.loadingUsers = true;
    this.authService.getAllUsers().subscribe({
      next: u => { this.allUsers = u; this.loadingUsers = false; },
      error: err => { this.toast.error(err.error?.message || 'Failed to load users.'); this.loadingUsers = false; }
    });
  }

  toggleUserStatus(u: User) {
    this.togglingId = u.id;
    const action = u.isActive ? this.authService.deactivateUser(u.id) : this.authService.activateUser(u.id);
    action.subscribe({
      next: updated => {
        const idx = this.allUsers.findIndex(x => x.id === updated.id);
        if (idx > -1) this.allUsers[idx] = updated;
        this.toast.success(`User ${updated.fullName} has been ${updated.isActive ? 'activated' : 'deactivated'}.`);
        this.togglingId = null;
      },
      error: err => { this.toast.error(err.error?.message || 'Action failed.'); this.togglingId = null; }
    });
  }
}

