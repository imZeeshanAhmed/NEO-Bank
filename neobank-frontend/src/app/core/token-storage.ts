import { Injectable, PLATFORM_ID, inject } from '@angular/core';
import { isPlatformBrowser } from '@angular/common';

const TOKEN_KEY = 'nb_token';

@Injectable({ providedIn: 'root' })
export class TokenStorage {
  private readonly isBrowser = isPlatformBrowser(inject(PLATFORM_ID));

  saveToken(token: string): void {
    if (this.isBrowser) sessionStorage.setItem(TOKEN_KEY, token);
  }

  getToken(): string | null {
    return this.isBrowser ? sessionStorage.getItem(TOKEN_KEY) : null;
  }

  removeToken(): void {
    if (this.isBrowser) sessionStorage.removeItem(TOKEN_KEY);
  }

  isLoggedIn(): boolean { return !!this.getToken(); }

  decodePayload(): any {
    const token = this.getToken();
    if (!token) return null;
    try {
      const payload = token.split('.')[1];
      return JSON.parse(atob(payload));
    } catch { return null; }
  }

  getRole(): string | null { return this.decodePayload()?.role ?? null; }
  getUserId(): number | null { return this.decodePayload()?.userId ?? null; }
  getEmail(): string | null { return this.decodePayload()?.sub ?? null; }
  isAdmin(): boolean { return this.getRole() === 'ADMIN'; }
}
