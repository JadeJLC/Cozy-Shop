export function pressEffect(target: EventTarget | null): void {
  if (!(target instanceof HTMLElement)) return;

  target.classList.add('pressed');
  setTimeout(() => target.classList.remove('pressed'), 150);
}

import { Router } from '@angular/router';
import { Role } from './models';

export function openRegisterForm(target: EventTarget | null, type: Role, router: Router) {
  pressEffect(target);

  router.navigate(['/register'], {
    state: { returnUrl: router.url, role: type },
  });
}

export function openLoginForm(target: EventTarget | null, router: Router) {
  pressEffect(target);

  router.navigate(['/login'], {
    state: { returnUrl: router.url },
  });
}

export function openProfilePage(target: EventTarget | null, userId: string, router: Router) {
  pressEffect(target);
  const profilePath: String = '/profile/' + userId;
  router.navigate([profilePath]);
}
