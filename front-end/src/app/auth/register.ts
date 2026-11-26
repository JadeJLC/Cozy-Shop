import { Component, inject, OnInit, signal } from '@angular/core';

import { Auth } from '../services/auth';
import { Media, Product, PublicUser, RegisterRequest, Role, User } from '../models';

import { pressEffect } from '../public-functions';
import { Router } from '@angular/router';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';

import { AbstractControl, ValidationErrors } from '@angular/forms';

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
  protected userRole: Role = 'CLIENT';

  private builder = inject(FormBuilder);
  protected showPopup = false;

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
      role: [this.userRole, [Validators.required]],
      password: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(50)]],
      confirmPassword: ['', [Validators.required]],
    },
    { validators: passwordsMatch },
  );

  ngOnInit(): void {
    const state = history.state as { returnUrl?: string; role?: Role };

    if (state.returnUrl?.startsWith('/') && !state.returnUrl.startsWith('//')) {
      this.returnUrl = state.returnUrl;
    }
    if (state.role === 'SELLER') {
      this.userRole = 'SELLER';
      this.form.controls.role.setValue('SELLER');
    }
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
    this.userRole = this.role.value;

    const request: RegisterRequest = {
      name: this.form.controls.name.value,
      password: this.form.controls.password.value,
      email: this.form.controls.email.value,
      role: this.form.controls.role.value,
    };

    this.auth.register(request);

    this.showPopup = true;
  }

  public confirmRegistration(target: EventTarget | null) {
    pressEffect(target);
    this.showPopup = false;
    this.router.navigateByUrl(this.returnUrl);
  }
}
