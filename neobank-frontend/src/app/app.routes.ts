import { Routes } from '@angular/router';
import { authGuard } from './core/auth-guard';

export const routes: Routes = [
  { path: '', redirectTo: 'login', pathMatch: 'full' },
  { path: 'login',    loadComponent: () => import('./auth/login/login').then(m => m.Login) },
  { path: 'register', loadComponent: () => import('./auth/register/register').then(m => m.Register) },
  {
    path: 'dashboard',
    canActivate: [authGuard],
    loadComponent: () => import('./dashboard/dashboard').then(m => m.Dashboard)
  },
  {
    path: 'accounts',
    canActivate: [authGuard],
    loadComponent: () => import('./accounts/account-list/account-list').then(m => m.AccountList)
  },
  {
    path: 'accounts/:id/transactions',
    canActivate: [authGuard],
    loadComponent: () => import('./transactions/transaction-list/transaction-list').then(m => m.TransactionList)
  },
  {
    path: 'profile',
    canActivate: [authGuard],
    loadComponent: () => import('./user/profile/profile').then(m => m.Profile)
  },
  {
    path: 'admin',
    canActivate: [authGuard],
    loadChildren: () => import('./admin/admin.routes').then(m => m.ADMIN_ROUTES)
  },
  { path: '**', redirectTo: 'login' }
];

