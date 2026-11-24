import { Routes } from '@angular/router';
import { Home } from './products/home';

export const routes: Routes = [
  { path: '', component: Home },
  { path: '**', redirectTo: '' },
];
