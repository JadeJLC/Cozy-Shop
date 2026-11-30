import { CanActivateFn, RedirectCommand, Router, Routes } from '@angular/router';
import { Home } from './products/home';
import { ProductPage } from './products/productpage';
import { Register } from './auth/register';
import { Login } from './auth/login';
import { inject } from '@angular/core';
import { Auth } from './services/auth';
import { Profile } from './account/profile';

const guestGuard: CanActivateFn = () => {
  const auth = inject(Auth);
  const router = inject(Router);

  return auth.isLoggedIn() ? router.createUrlTree(['/']) : true;
};

const loggedInGuard: CanActivateFn = (_, state) => {
  const auth = inject(Auth);
  const router = inject(Router);

  return auth.isLoggedIn()
    ? true
    : new RedirectCommand(router.parseUrl('/login'), {
        state: { returnUrl: state.url },
      });
};

export const routes: Routes = [
  { path: '', component: Home },
  { path: 'product/:id', component: ProductPage },
  { path: 'register', component: Register, canActivate: [guestGuard] },
  { path: 'login', component: Login, canActivate: [guestGuard] },
  { path: 'profile/:id', component: Profile, canActivate: [loggedInGuard] },
  { path: '**', redirectTo: '' },
];
