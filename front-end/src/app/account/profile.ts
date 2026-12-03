import { Component, computed, inject, OnInit, signal, DestroyRef } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';

import { Auth } from '../services/auth';
import { UserApi } from '../services/user-api';
import { ProductApi } from '../services/product-api';
import { FormError, Product, ProfileForm, PublicUser, User } from '../models';
import { pressEffect } from '../public-functions';
import { API_URL } from '../api.config';

// Limite d'upload fixée par la checklist (2 Mo)
const MAX_AVATAR_SIZE = 2 * 1024 * 1024;

@Component({
  selector: 'app-profile',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './profile.html',
})
export class Profile implements OnInit {
  private userApi = inject(UserApi);
  private productApi = inject(ProductApi);
  private auth = inject(Auth);
  private route = inject(ActivatedRoute);
  private builder = inject(FormBuilder);

  protected readonly isMe = signal(false);

  readonly user = signal<PublicUser>({ id: '', name: '', avatar: null, role: 'CLIENT' });
  protected readonly isSeller = computed(() => this.user().role === 'SELLER');

  // URL publique de l'avatar : GET /users/{id}/avatar
  // Le nom de fichier (UUID) change à chaque upload : on l'ajoute en paramètre
  // pour que le navigateur ne serve pas l'ancienne image depuis son cache
  protected readonly avatarUrl = computed(() => {
    const { id, avatar } = this.user();
    return avatar ? `${API_URL}/users/${id}/avatar?v=${avatar}` : null;
  });

  // Données complètes (email), disponibles uniquement pour son propre profil
  protected readonly me = signal<User | null>(null);

  protected readonly products = signal<Product[]>([]);

  protected readonly error = signal<FormError | null>(null);
  protected readonly avatarError = signal<string | null>(null);
  protected readonly saved = signal(false);
  protected readonly confirmingDelete = signal(false);

  protected form = this.builder.nonNullable.group({
    name: ['', [Validators.required, Validators.minLength(3), Validators.maxLength(25)]],
    email: ['', [Validators.required, Validators.email]],
  });

  protected get name() {
    return this.form.controls.name;
  }
  protected get email() {
    return this.form.controls.email;
  }
  private readonly router = inject(Router);

  private destroyRef = inject(DestroyRef);

  ngOnInit(): void {
    this.route.paramMap.pipe(takeUntilDestroyed(this.destroyRef)).subscribe((params) => {
      const profileId = params.get('id');
      if (profileId) {
        this.loadProfile(profileId);
      }
    });
  }

  private loadProfile(profileId: string): void {
    // Remise à zéro de l'état du profil précédent
    this.user.set({ id: '', name: '', avatar: null, role: 'CLIENT' });
    this.me.set(null);
    this.products.set([]);
    this.error.set(null);
    this.avatarError.set(null);
    this.saved.set(false);
    this.confirmingDelete.set(false);

    this.isMe.set(profileId === this.auth.userId());

    if (this.isMe()) {
      this.userApi.getMe().subscribe({
        next: (me) => {
          this.applyMe(me);
          this.loadProducts(me.id, me.role);
        },
        error: (err: HttpErrorResponse) => this.error.set(this.toFormError(err)),
      });
    } else {
      this.userApi.getUser(profileId).subscribe({
        next: (user) => {
          if (!user) {
            this.error.set({ code: 404, message: 'Utilisateur introuvable.' });
            return;
          }
          this.user.set(user);
          this.loadProducts(user.id, user.role);
        },
        error: (err: HttpErrorResponse) => this.error.set(this.toFormError(err)),
      });
    }
  }

  public reset(target: EventTarget | null) {
    pressEffect(target);
    const me = this.me();
    if (me) {
      this.form.reset({ name: me.name, email: me.email });
    }
    this.saved.set(false);
    this.error.set(null);
  }

  public sendForm(target: EventTarget | null) {
    pressEffect(target);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const profile: ProfileForm = {
      name: this.form.controls.name.value,
      email: this.form.controls.email.value,
    };

    this.error.set(null);
    this.saved.set(false);
    this.userApi.updateMe(profile).subscribe({
      next: (me) => {
        this.applyMe(me);
        this.saved.set(true);
      },
      error: (err: HttpErrorResponse) => this.error.set(this.toFormError(err)),
    });
  }

  public onAvatarSelected(event: Event) {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    input.value = '';

    if (!file) {
      return;
    }

    this.avatarError.set(null);

    if (file.size > MAX_AVATAR_SIZE) {
      this.avatarError.set('Le fichier est trop volumineux (2 Mo maximum).');
      return;
    }

    this.userApi.uploadAvatar(file).subscribe({
      next: (me) => this.applyMe(me),
      error: (err: HttpErrorResponse) => this.avatarError.set(this.toFormError(err).message),
    });
  }

  public removeAvatar(target: EventTarget | null) {
    pressEffect(target);
    this.avatarError.set(null);

    this.userApi.removeAvatar().subscribe({
      next: () => {
        this.user.update((u) => ({ ...u, avatar: null }));
        this.me.update((m) => (m ? { ...m, avatar: null } : m));
      },
      error: (err: HttpErrorResponse) => this.avatarError.set(this.toFormError(err).message),
    });
  }

  public askDeleteAccount(target: EventTarget | null) {
    pressEffect(target);
    setTimeout(() => {
      this.confirmingDelete.set(true);
    }, 100);
  }

  public cancelDeleteAccount(target: EventTarget | null) {
    pressEffect(target);
    setTimeout(() => {
      this.confirmingDelete.set(false);
    }, 100);
  }

  public confirmDeleteAccount(target: EventTarget | null) {
    pressEffect(target);
    this.error.set(null);

    setTimeout(() => {
      this.userApi.deleteMe().subscribe({
        next: () => this.auth.logout(),
        error: (err: HttpErrorResponse) => {
          this.confirmingDelete.set(false);
          this.error.set(this.toFormError(err));
        },
      });
    }, 100);
  }

  private applyMe(me: User): void {
    this.me.set(me);
    this.user.set({ id: me.id, name: me.name, avatar: me.avatar, role: me.role });
    this.form.reset({ name: me.name, email: me.email });
  }

  private loadProducts(userId: string, role: PublicUser['role']): void {
    if (role !== 'SELLER') {
      return;
    }

    this.productApi.getBySeller(userId).subscribe({
      next: (products) => this.products.set(products),
      error: (err: HttpErrorResponse) => this.error.set(this.toFormError(err)),
    });
  }

  private toFormError(err: HttpErrorResponse): FormError {
    return {
      code: err.status != 0 ? err.status : 503,
      message: err.error?.message ?? 'Le serveur ne répond pas. Réessayez plus tard.',
    };
  }

  public openShopManager(target: EventTarget | null) {
    pressEffect(target);
    this.router.navigate(['/products/me']);
  }
}
