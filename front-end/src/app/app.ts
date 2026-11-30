import { Component, inject, signal } from '@angular/core';
import { Location } from '@angular/common';
import { Router, RouterOutlet } from '@angular/router';

import { Auth } from './services/auth';
import { pressEffect, openRegisterForm, openLoginForm, openProfilePage } from './public-functions';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet],
  templateUrl: './app.html',
})
export class App {
  protected readonly title = signal('Cozy shop');

  private authService = inject(Auth);
  private router = inject(Router);

  constructor(private location: Location) {}

  backToPreviousPage(target: EventTarget | null) {
    pressEffect(target);
    this.location.back();
  }

  public isLoggedin(): boolean {
    return this.authService.isLoggedIn();
  }

  public loginAccount(target: EventTarget | null) {
    openLoginForm(target, this.router);
  }

  public registerAccount(target: EventTarget | null) {
    openRegisterForm(target, 'CLIENT', this.router);
  }

  public openProfile(target: EventTarget | null) {
    const userId = this.authService.userId();
    if (!userId) return;
    openProfilePage(target, userId, this.router);
    console.log('Ouverture du profil');
  }
}
