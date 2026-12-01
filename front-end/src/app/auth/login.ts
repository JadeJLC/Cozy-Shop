import { Component, inject, OnInit, signal } from '@angular/core';

import { Auth } from '../services/auth';
import { FormError, LoginRequest, Role, User } from '../models';

import { openRegisterForm, pressEffect } from '../public-functions';
import { Router } from '@angular/router';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule],
  templateUrl: './login.html',
})
export class Login implements OnInit {
  private auth = inject(Auth);

  private readonly router = inject(Router);
  private returnUrl = '/';

  private builder = inject(FormBuilder);
  protected readonly showPopup = signal(false);

  protected get email() {
    return this.form.controls.email;
  }
  protected get password() {
    return this.form.controls.password;
  }

  protected form = this.builder.nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required]],
  });

  protected readonly error = signal<FormError | null>(null);

  private AUTH_ROUTES = ['/login', '/register'];

  ngOnInit(): void {
    const state = history.state as { returnUrl?: string; role?: Role };
    const url = state.returnUrl;

    if (
      url?.startsWith('/') &&
      !url.startsWith('//') &&
      !this.AUTH_ROUTES.some((r) => url.startsWith(r))
    ) {
      this.returnUrl = url;
    }
  }

  public openRegisterForm(target: EventTarget | null) {
    pressEffect(target);
    openRegisterForm(target, 'CLIENT', this.router);
  }

  public reset(target: EventTarget | null) {
    pressEffect(target);
  }

  public sendForm(target: EventTarget | null) {
    pressEffect(target);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const request: LoginRequest = {
      password: this.form.controls.password.value,
      email: this.form.controls.email.value,
    };

    this.error.set(null);
    this.auth.login(request).subscribe({
      next: () => {
        this.showPopup.set(true);

        setTimeout(() => {
          this.router.navigateByUrl(this.returnUrl, { replaceUrl: true });
          this.showPopup.set(false);
        }, 200);
      },
      error: (err: HttpErrorResponse) => {
        this.showPopup.set(false);
        this.error.set({
          code: err.status != 0 ? err.status : 503,
          message: err.error?.message ?? 'Le serveur ne répond pas. Réessayez plus tard.',
        });
      },
    });
  }
}
