import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { TransactionService } from '../../core/transaction';
import { AccountService } from '../../core/account';
import { Transaction } from '../../models/transaction.model';
import { Account } from '../../models/account.model';
import { TransactionForm } from '../transaction-form/transaction-form';
import { ToastService } from '../../core/toast.service';

@Component({
  selector: 'app-transaction-list',
  standalone: true,
  imports: [CommonModule, TransactionForm, RouterLink],
  templateUrl: './transaction-list.html',
  styleUrl: './transaction-list.scss'
})
export class TransactionList implements OnInit {
  account: Account | null = null;
  transactions: Transaction[] = [];
  filtered: Transaction[] = [];
  accountId!: number;
  filter: 'ALL' | 'DEBIT' | 'CREDIT' = 'ALL';
  sortAsc = false;
  loading = true;
  currentPage = 0;
  totalPages = 1;
  pageSize = 20;
  showForm = false;

  constructor(
    private route: ActivatedRoute,
    private txService: TransactionService,
    private accountService: AccountService,
    private toast: ToastService
  ) {}

  ngOnInit() {
    this.accountId = Number(this.route.snapshot.paramMap.get('id'));
    this.accountService.getAccount(this.accountId).subscribe(a => this.account = a);
    this.load();
  }

  load() {
    this.loading = true;
    this.txService.getTransactions(this.accountId, this.currentPage, this.pageSize).subscribe({
      next: page => {
        this.transactions = page.content;
        this.totalPages = page.totalPages;
        this.applyFilter();
        this.loading = false;
      },
      error: err => { this.toast.error(err.error?.message || 'Failed to load transactions.'); this.loading = false; }
    });
  }

  applyFilter() {
    let data = this.filter === 'ALL' ? [...this.transactions] : this.transactions.filter(t => t.type === this.filter);
    data.sort((a, b) => {
      const diff = new Date(a.transactionDate).getTime() - new Date(b.transactionDate).getTime();
      return this.sortAsc ? diff : -diff;
    });
    this.filtered = data;
  }

  setFilter(f: 'ALL' | 'DEBIT' | 'CREDIT') { this.filter = f; this.applyFilter(); }
  toggleSort() { this.sortAsc = !this.sortAsc; this.applyFilter(); }
  prevPage() { if (this.currentPage > 0) { this.currentPage--; this.load(); } }
  nextPage() { if (this.currentPage < this.totalPages - 1) { this.currentPage++; this.load(); } }

  onTransactionCreated() {
    this.showForm = false;
    this.currentPage = 0;
    this.accountService.getAccount(this.accountId).subscribe(a => this.account = a);
    this.load();
  }

  get totalCredits(): number { return this.transactions.filter(t => t.type === 'CREDIT').reduce((s, t) => s + t.amount, 0); }
  get totalDebits(): number  { return this.transactions.filter(t => t.type === 'DEBIT').reduce((s, t) => s + t.amount, 0); }
}
