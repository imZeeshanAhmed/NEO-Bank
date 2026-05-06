import { Route } from '@angular/router';
import { UserListComponent } from './user-list/user-list';

export const ADMIN_ROUTES: Route[] = [
  { path: '', component: UserListComponent }
];
