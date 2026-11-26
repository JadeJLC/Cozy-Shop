import { Routes } from '@angular/router';
import { Home } from './products/home';
import { ProductPage } from './products/productpage';
import { Register } from './auth/register';

export const routes: Routes = [
  { path: '', component: Home },
  { path: 'product/:id', component: ProductPage },
  { path: 'register', component: Register },
  { path: '**', redirectTo: '' },
];
