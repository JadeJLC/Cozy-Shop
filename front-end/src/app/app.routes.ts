import { Routes } from '@angular/router';
import { Home } from './products/home';
import { ProductPage } from './products/productpage';
import { Register } from './auth/register';
import { Login } from './auth/login';

export const routes: Routes = [
  { path: '', component: Home },
  { path: 'product/:id', component: ProductPage },
  { path: 'register', component: Register },
  { path: 'login', component: Login },
  { path: '**', redirectTo: '' },
];
