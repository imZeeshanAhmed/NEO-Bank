import { Component, OnInit } from '@angular/core';
import { CommonModule, CurrencyPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { AccountService } from '../core/account';
import { Account } from '../models/account.model';
import { AccountCreate } from '../accounts/account-create/account-create';
import { TokenStorage } from '../core/token-storage';
import { ToastService } from '../core/toast.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink, AccountCreate],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.scss'
})
export class Dashboard implements OnInit {
  accounts: Account[] = [];
  loading = true;
  showCreateForm = false;

  constructor(private accountService: AccountService, public ts: TokenStorage, private toast: ToastService) {}

  ngOnInit() { this.loadAccounts(); }

  loadAccounts() {
    this.loading = true;
    this.accountService.getAccounts().subscribe({
      next: data => { this.accounts = data; this.loading = false; },
      error: err => { this.toast.error(err.error?.message || 'Failed to load accounts.'); this.loading = false; }
    });
  }

  onAccountCreatedSuccess() {
    this.toast.success('Account opened successfully!');
    this.onAccountCreated();
  }

  get totalBalance(): number {
    return this.accounts.reduce((s, a) => s + a.balance, 0);
  }

  get savingsCount(): number { return this.accounts.filter(a => a.accountType === 'SAVINGS').length; }
  get currentCount(): number { return this.accounts.filter(a => a.accountType === 'CURRENT').length; }

  onAccountCreated() {
    this.showCreateForm = false;
    this.loadAccounts();
  }
}
