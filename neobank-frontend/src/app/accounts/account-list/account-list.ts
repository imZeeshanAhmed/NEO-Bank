import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { AccountService } from '../../core/account';
import { Account } from '../../models/account.model';
import { ToastService } from '../../core/toast.service';

@Component({
  selector: 'app-account-list',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './account-list.html',
  styleUrl: './account-list.scss'
})
export class AccountList implements OnInit {
  accounts: Account[] = [];
  loading = true;

  constructor(private accountService: AccountService, private toast: ToastService) {}

  ngOnInit() {
    this.accountService.getAccounts().subscribe({
      next: data => { this.accounts = data; this.loading = false; },
      error: err => { this.toast.error(err.error?.message || 'Failed to load accounts.'); this.loading = false; }
    });
  }
}
