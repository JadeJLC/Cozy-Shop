import { Component, inject, OnInit, signal } from '@angular/core';
import { Location } from '@angular/common';
import { Router, RouterOutlet, RouterLink } from '@angular/router';

import { Auth } from './services/auth';
import { pressEffect, openRegisterForm, openLoginForm, openProfilePage } from './public-functions';
import { UserApi } from './services/user-api';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink],
  templateUrl: './app.html',
})
export class App implements OnInit {
  protected readonly title = signal('Cozy shop');

  private authService = inject(Auth);
  private userApi = inject(UserApi);
  private router = inject(Router);

  protected username = signal('');

  constructor(private location: Location) {}

  backToPreviousPage(target: EventTarget | null) {
    pressEffect(target);
    this.location.back();
  }

  ngOnInit(): void {
    if (this.isLoggedin()) {
      this.userApi.getMe().subscribe({
        next: (user) => this.username.set(user.name),
        error: () => {},
      });
    }
  }

  public isLoggedin(): boolean {
    return this.authService.isLoggedIn();
  }

  public loginAccount(target: EventTarget | null) {
    openLoginForm(target, this.router);
  }

  public logoutAccount(target: EventTarget | null) {
    pressEffect(target);
    this.authService.logout();

    this.router.navigate(['/']);
  }

  public registerAccount(target: EventTarget | null) {
    openRegisterForm(target, 'CLIENT', this.router);
  }

  public openProfile(target: EventTarget | null) {
    const userId = this.authService.userId();
    if (!userId) return;
    openProfilePage(target, userId, this.router);
  }
}
