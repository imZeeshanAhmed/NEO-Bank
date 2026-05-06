import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import { TokenStorage } from './token-storage';
import {
  LoginRequest, RegisterRequest, AuthResponse,
  User, UpdateProfileRequest
} from '../models/user.model';

@Injectable({ providedIn: 'root' })
export class Auth {
  private base = environment.apiUrl;

  constructor(private http: HttpClient, private ts: TokenStorage) {}

  // ── FR-1: Auth ────────────────────────────────────────────────
  register(payload: RegisterRequest): Observable<User> {
    return this.http.post<User>(`${this.base}/auth/register`, payload);
  }

  login(payload: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.base}/auth/login`, payload).pipe(
      tap(res => this.ts.saveToken(res.token))
    );
  }

  logout(): void { this.ts.removeToken(); }

  // ── FR-1: Profile ─────────────────────────────────────────────
  getProfile(): Observable<User> {
    return this.http.get<User>(`${this.base}/users/me`);
  }

  updateProfile(payload: UpdateProfileRequest): Observable<User> {
    return this.http.put<User>(`${this.base}/users/me`, payload);
  }

  // ── FR-1: Admin ───────────────────────────────────────────────
  /** GET /api/admin/users — ADMIN role only */
  getAllUsers(): Observable<User[]> {
    return this.http.get<User[]>(`${this.base}/admin/users`);
  }

  /** PUT /api/admin/users/{id}/deactivate — ADMIN only */
  deactivateUser(id: number): Observable<User> {
    return this.http.put<User>(`${this.base}/admin/users/${id}/deactivate`, {});
  }

  /** PUT /api/admin/users/{id}/activate — ADMIN only */
  activateUser(id: number): Observable<User> {
    return this.http.put<User>(`${this.base}/admin/users/${id}/activate`, {});
  }

  isLoggedIn(): boolean { return this.ts.isLoggedIn(); }
  isAdmin(): boolean    { return this.ts.isAdmin(); }
}
