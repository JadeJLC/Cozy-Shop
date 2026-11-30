import { Component, inject, OnInit, signal } from '@angular/core';

import { Auth } from '../services/auth';
import { FormError, Media, Product, PublicUser, RegisterRequest, Role, User } from '../models';

import { openLoginForm, pressEffect } from '../public-functions';
import { Router } from '@angular/router';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';

import { AbstractControl, ValidationErrors } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';

function passwordsMatch(group: AbstractControl): ValidationErrors | null {
  const password = group.get('password')?.value;
  const confirm = group.get('confirmPassword')?.value;
  return password === confirm ? null : { mismatch: true };
}

@Component({
  selector: 'app-register',
  imports: [ReactiveFormsModule],
  templateUrl: './register.html',
})
export class Register implements OnInit {
  private auth = inject(Auth);

  private readonly router = inject(Router);
  private returnUrl = '/';
  private user: User | null = null;
  protected readonly userRole = signal<Role>('CLIENT');

  private builder = inject(FormBuilder);
  protected readonly showPopup = signal(false);

  protected get name() {
    return this.form.controls.name;
  }
  protected get email() {
    return this.form.controls.email;
  }
  protected get role() {
    return this.form.controls.role;
  }
  protected get password() {
    return this.form.controls.password;
  }
  protected get confirmPassword() {
    return this.form.controls.confirmPassword;
  }

  protected form = this.builder.nonNullable.group(
    {
      name: ['', [Validators.required, Validators.minLength(3), Validators.maxLength(25)]],
      email: ['', [Validators.required, Validators.email]],
      role: [this.userRole(), [Validators.required]],
      password: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(25)]],
      confirmPassword: ['', [Validators.required]],
    },
    { validators: passwordsMatch },
  );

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
    if (state.role === 'SELLER') {
      this.userRole.set('SELLER');
      this.form.controls.role.setValue('SELLER');
    }
  }

  public loginAccount(target: EventTarget | null) {
    pressEffect(target);
    openLoginForm(target, this.router);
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
    this.userRole.set(this.role.value);

    const request: RegisterRequest = {
      name: this.form.controls.name.value,
      password: this.form.controls.password.value,
      email: this.form.controls.email.value,
      role: this.form.controls.role.value,
    };

    this.error.set(null);
    this.auth.register(request).subscribe({
      next: () => {
        this.auth.login({ email: request.email, password: request.password }).subscribe({
          next: () => this.showPopup.set(true),
          error: (err: HttpErrorResponse) => {
            this.showPopup.set(false);
            this.error.set({
              code: err.status != 0 ? err.status : 503,
              message:
                err.error?.message ??
                'La création de compte a réussi, mais la connexion a échoué. Veuillez vous connecter.',
            });
          },
        });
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

  public confirmRegistration(target: EventTarget | null) {
    pressEffect(target);
    this.showPopup.set(false);
    this.router.navigateByUrl(this.returnUrl, { replaceUrl: true });
  }
}
