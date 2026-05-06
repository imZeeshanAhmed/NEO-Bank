import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink, RouterLinkActive, Router } from '@angular/router';
import { Auth } from '../../core/auth';
import { TokenStorage } from '../../core/token-storage';
import { ThemeService } from '../../core/theme.service';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [CommonModule, RouterLink, RouterLinkActive],
  templateUrl: './navbar.html',
  styleUrl: './navbar.scss'
})
export class Navbar {
  isAdmin = false;
  menuOpen = false;

  constructor(
    private authService: Auth,
    public ts: TokenStorage,
    private router: Router,
    public theme: ThemeService
  ) {
    this.isAdmin = ts.isAdmin();
  }

  logout() {
    this.authService.logout();
    this.router.navigate(['/login']);
  }

  toggleMenu() { this.menuOpen = !this.menuOpen; }
}
