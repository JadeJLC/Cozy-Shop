import { Component, inject, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';

import { Auth } from './services/auth';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet],
  templateUrl: './app.html',
})
export class App {
  protected readonly title = signal('Cozy shop');

  private authService = inject(Auth);

  handleButtonPressEffect(target: EventTarget | null) {
    if (!target) return;

    const button = target as HTMLElement;
    button.classList.add('pressed');

    setTimeout(() => {
      button.classList.remove('pressed');
    }, 150);
  }

  public isLoggedin(): boolean {
    return this.authService.isLoggedIn();
  }

  public openLoginForm(target: EventTarget | null) {
    this.handleButtonPressEffect(target);
    console.log('Ouverture du formulaire de connexion');
  }

  public openRegisterForm(target: EventTarget | null) {
    this.handleButtonPressEffect(target);
    console.log("Ouverture du formulaire d'inscription");
  }

  public openProfile(target: EventTarget | null) {
    this.handleButtonPressEffect(target);
    console.log('Ouverture du profil');
  }
}
