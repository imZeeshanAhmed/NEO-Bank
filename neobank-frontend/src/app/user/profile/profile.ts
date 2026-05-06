import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Auth } from '../../core/auth';
import { TokenStorage } from '../../core/token-storage';
import { User } from '../../models/user.model';
import { ToastService } from '../../core/toast.service';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './profile.html',
  styleUrl: './profile.scss'
})
export class Profile implements OnInit {
  user: User | null = null;
  form: FormGroup;
  isAdmin = false;
  saving = false;

  constructor(
    private authService: Auth,
    public ts: TokenStorage,
    private fb: FormBuilder,
    private toast: ToastService
  ) {
    this.form = this.fb.group({
      fullName: ['', [Validators.required, Validators.minLength(2)]],
      email:    ['', [Validators.required, Validators.email]]
    });
  }

  ngOnInit() {
    this.isAdmin = this.ts.isAdmin();
    this.authService.getProfile().subscribe(u => {
      this.user = u;
      this.form.patchValue({ fullName: u.fullName, email: u.email });
    });
  }

  save() {
    if (this.form.invalid) return;
    this.saving = true;
    this.authService.updateProfile(this.form.value).subscribe({
      next: u => { this.user = u; this.toast.success('Profile updated successfully!'); this.saving = false; },
      error: err => { this.toast.error(err.error?.message || 'Update failed.'); this.saving = false; }
    });
  }
}
