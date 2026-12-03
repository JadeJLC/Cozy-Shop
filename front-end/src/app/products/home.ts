import { Component, inject, OnInit, signal } from '@angular/core';

import { avatarUrl, mediaUrl } from '../api.config';
import { Auth } from '../services/auth';
import { MediaApi } from '../services/media-api';
import { ProductApi } from '../services/product-api';
import { UserApi } from '../services/user-api';
import { Media, Product, PublicUser } from '../models';

import { pressEffect, openRegisterForm, openProfilePage } from '../public-functions';
import { Router } from '@angular/router';

const PREVIEW_LENGTH = 100;

@Component({
  selector: 'app-home',
  templateUrl: './home.html',
})
export class Home implements OnInit {
  private productApi = inject(ProductApi);
  private mediaApi = inject(MediaApi);
  private userApi = inject(UserApi);
  private authService = inject(Auth);
  private auth = inject(Auth);

  private readonly router = inject(Router);

  protected readonly mediaUrl = mediaUrl;
  protected readonly avatarUrl = avatarUrl;

  readonly products = signal<Product[]>([]);
  readonly medias = signal<Map<string, Media[]>>(new Map());
  readonly sellers = signal<Map<string, PublicUser>>(new Map());
  readonly loading = signal(true);
  readonly error = signal<string | null>(null);

  ngOnInit(): void {
    this.productApi.getAll().subscribe({
      next: (products) => {
        this.products.set(products);
        this.loading.set(false);
        this.loadSellers(products);
        this.loadMedias(products);
      },
      error: () => {
        this.error.set('Impossible de charger les produits pour le moment.');
        this.loading.set(false);
      },
    });
  }

  private loadMedias(products: Product[]): void {
    for (const product of products) {
      this.mediaApi.getByProduct(product.id).subscribe({
        next: (medias) => this.medias.update((map) => new Map(map).set(product.id, medias)),
        error: () => {
          this.error.set('Impossible de charger les images du produit.');
          this.loading.set(false);
        },
      });
    }
  }

  public registerSeller(target: EventTarget | null) {
    pressEffect(target);
    console.log("Ouverture du formulaire d'inscription");
    openRegisterForm(target, 'SELLER', this.router);
  }

  public seeProductDetails(target: EventTarget | null, productId: String) {
    pressEffect(target);
    const productPath: String = '/product/' + productId;
    this.router.navigate([productPath]);
  }

  private loadSellers(products: Product[]): void {
    this.userApi.getPublic(products.map((p) => p.userId)).subscribe({
      next: (users) => this.sellers.set(new Map(users.map((u) => [u.id, u]))),
      error: () => {
        this.error.set('Impossible de charger le vendeur du produit.');
        this.loading.set(false);
      },
    });
  }

  isLoggedin(): boolean {
    return this.auth.isLoggedIn();
  }

  isSeller(): boolean {
    return this.auth.isSeller();
  }

  public openProfile(target: EventTarget | null) {
    const userId = this.authService.userId();
    if (!userId) return;
    openProfilePage(target, userId, this.router);
  }

  createPreview(description: string): string {
    return description.length > PREVIEW_LENGTH
      ? description.slice(0, PREVIEW_LENGTH).trimEnd() + '…'
      : description;
  }
}
