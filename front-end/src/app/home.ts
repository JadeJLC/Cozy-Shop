import { Component, inject, OnInit, signal } from '@angular/core';

import { avatarUrl, mediaUrl } from './api.config';
import { Auth } from './services/auth';
import { MediaApi } from './services/media-api';
import { ProductApi } from './services/product-api';
import { UserApi } from './services/user-api';
import { Media, Product, PublicUser } from './models';

const PREVIEW_LENGTH = 100;

@Component({
  selector: 'app-home',
  templateUrl: './home.html',
})
export class Home implements OnInit {
  private productApi = inject(ProductApi);
  private mediaApi = inject(MediaApi);
  private userApi = inject(UserApi);
  private auth = inject(Auth);

  protected readonly mediaUrl = mediaUrl;
  protected readonly avatarUrl = avatarUrl;

  readonly products = signal<Product[]>([]);
  readonly medias = signal<Map<string, Media[]>>(new Map());
  readonly sellers = signal<Map<string, PublicUser>>(new Map());
  readonly loading = signal(true);
  readonly error = signal<string | null>(null);

  // Index de l'image affichée, par produit (0 par défaut)
  private readonly imageIndexes = signal<Map<string, number>>(new Map());

  currentIndex(productId: string): number {
    return this.imageIndexes().get(productId) ?? 0;
  }

  showPrevious(productId: string, count: number): void {
    this.moveTo(productId, (this.currentIndex(productId) - 1 + count) % count);
  }

  showNext(productId: string, count: number): void {
    this.moveTo(productId, (this.currentIndex(productId) + 1) % count);
  }

  private moveTo(productId: string, index: number): void {
    this.imageIndexes.update((map) => new Map(map).set(productId, index));
  }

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

  // Un appel par produit : chaque produit affiche ses images dès qu'elles arrivent
  private loadMedias(products: Product[]): void {
    for (const product of products) {
      this.mediaApi.getByProduct(product.id).subscribe({
        next: (medias) => this.medias.update((map) => new Map(map).set(product.id, medias)),
        error: () => {
          // un produit sans images reste affiché
        },
      });
    }
  }

  private loadSellers(products: Product[]): void {
    this.userApi.getPublic(products.map((p) => p.userId)).subscribe({
      next: (users) => this.sellers.set(new Map(users.map((u) => [u.id, u]))),
      error: () => {
        // les vendeurs sont un plus : la liste reste affichée sans eux
      },
    });
  }

  isLoggedin(): boolean {
    return this.auth.isLoggedIn();
  }

  isSeller(): boolean {
    return this.auth.isSeller();
  }

  createPreview(description: string): string {
    return description.length > PREVIEW_LENGTH
      ? description.slice(0, PREVIEW_LENGTH).trimEnd() + '…'
      : description;
  }
}
