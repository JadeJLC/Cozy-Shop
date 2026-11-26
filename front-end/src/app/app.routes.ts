import { Routes } from '@angular/router';
import { Home } from './products/home';
import { ProductPage } from './products/productpage';

export const routes: Routes = [
  { path: '', component: Home },
  { path: 'product/:id', component: ProductPage },
  { path: '**', redirectTo: '' },
];
