import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { TransactionService } from '../../core/transaction';
import { ToastService } from '../../core/toast.service';

@Component({
  selector: 'app-transaction-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './transaction-form.html',
  styleUrl: './transaction-form.scss'
})
export class TransactionForm {
  @Input() accountId!: number;
  @Output() created = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  form: FormGroup;
  loading = false;

  constructor(private txService: TransactionService, private fb: FormBuilder, private toast: ToastService) {
    this.form = this.fb.group({
      type:        ['CREDIT', Validators.required],
      amount:      [null, [Validators.required, Validators.min(0.01)]],
      description: ['', [Validators.required, Validators.maxLength(500)]]
    });
  }

  field(name: string) { return this.form.get(name)!; }

  submit() {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.loading = true;
    this.txService.createTransaction(this.accountId, this.form.value).subscribe({
      next: () => {
        this.loading = false;
        this.form.reset({ type: 'CREDIT' });
        this.toast.success('Transaction completed successfully!');
        this.created.emit();
      },
      error: err => {
        this.toast.error(err.status === 422
          ? 'Insufficient balance. Debit amount exceeds current balance.'
          : (err.error?.message || 'Transaction failed.'));
        this.loading = false;
      }
    });
  }

  cancel() { this.form.reset({ type: 'CREDIT' }); this.cancelled.emit(); }
}
