import { Component, Output, EventEmitter, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { AccountService } from '../../core/account';
import { KycService } from '../../core/kyc.service';
import { ToastService } from '../../core/toast.service';
import { KycResponse } from '../../models/kyc.model';

@Component({
  selector: 'app-account-create',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './account-create.html',
  styleUrl: './account-create.scss'
})
export class AccountCreate implements OnInit {
  @Output() created = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  accountForm: FormGroup;
  kycForm: FormGroup;
  loading = false;
  kycStatus: KycResponse | null = null;
  step: 'loading' | 'kyc' | 'account' = 'loading';

  constructor(
    private accountService: AccountService,
    private kycService: KycService,
    private fb: FormBuilder,
    private toast: ToastService
  ) {
    this.accountForm = this.fb.group({
      accountType: ['SAVINGS', Validators.required]
    });
    this.kycForm = this.fb.group({
      documentType: ['AADHAAR', Validators.required],
      documentNumber: ['', [Validators.required, Validators.minLength(6)]],
      fullName: ['', [Validators.required, Validators.minLength(2)]]
    });
  }

  ngOnInit() {
    this.checkKycStatus();
  }

  checkKycStatus() {
    this.step = 'loading';
    this.kycService.getKycStatus().subscribe({
      next: (res) => {
        this.kycStatus = res;
        this.step = res.kycStatus === 'VERIFIED' ? 'account' : 'kyc';
      },
      error: () => {
        this.step = 'kyc';
      }
    });
  }

  submitKyc() {
    if (this.kycForm.invalid) return;
    this.loading = true;
    this.kycService.submitKyc(this.kycForm.value).subscribe({
      next: (res) => {
        this.loading = false;
        this.kycStatus = res;
        if (res.kycStatus === 'VERIFIED') {
          this.step = 'account';
          this.toast.success('KYC verified successfully!');
        } else {
          this.toast.success('KYC submitted. Status: ' + res.kycStatus);
        }
      },
      error: (err) => {
        this.loading = false;
        this.toast.error(err.error?.message || 'KYC submission failed.');
      }
    });
  }

  submitAccount() {
    if (this.accountForm.invalid) return;
    this.loading = true;
    this.accountService.createAccount(this.accountForm.value).subscribe({
      next: () => {
        this.loading = false;
        this.accountForm.reset({ accountType: 'SAVINGS' });
        this.toast.success('Account opened successfully!');
        this.created.emit();
      },
      error: (err) => {
        this.toast.error(err.error?.message || 'Failed to create account.');
        this.loading = false;
      }
    });
  }
}
