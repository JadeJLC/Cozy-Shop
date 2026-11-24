import { Component, inject, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';

import { Auth } from './services/auth';
import { pressEffect, openRegisterForm } from './public-functions';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet],
  templateUrl: './app.html',
})
export class App {
  protected readonly title = signal('Cozy shop');

  private authService = inject(Auth);

  public isLoggedin(): boolean {
    return this.authService.isLoggedIn();
  }

  public openLoginForm(target: EventTarget | null) {
    pressEffect(target);
    console.log('Ouverture du formulaire de connexion');
  }

  public registerAccount(target: EventTarget | null) {
    pressEffect(target);
    console.log("Ouverture du formulaire d'inscription");

    openRegisterForm(target, 'DEFAULT');
  }

  public openProfile(target: EventTarget | null) {
    pressEffect(target);
    console.log('Ouverture du profil');
  }
}
