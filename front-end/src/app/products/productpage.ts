import { Component, inject, OnInit, signal } from '@angular/core';
import { ProductApi } from '../services/product-api';
import { MediaApi } from '../services/media-api';
import { Media, Product, PublicUser } from '../models';
import { UserApi } from '../services/user-api';
import { ActivatedRoute } from '@angular/router';

import { avatarUrl, mediaUrl } from '../api.config';

@Component({
  selector: 'app-product',
  templateUrl: './productpage.html',
})
export class ProductPage implements OnInit {
  private productApi = inject(ProductApi);
  private mediaApi = inject(MediaApi);
  private userApi = inject(UserApi);

  readonly medias = signal<Map<string, Media[]>>(new Map());
  readonly seller = signal<PublicUser>({ id: '', name: '', avatar: '' });
  readonly loading = signal(true);
  readonly error = signal<string | null>(null);

  protected readonly mediaUrl = mediaUrl;
  protected readonly avatarUrl = avatarUrl;

  private readonly imageIndexes = signal<Map<string, number>>(new Map());

  readonly product = signal<Product>({
    id: '',
    name: '',
    description: '',
    price: 0.0,
    quantity: 0,
    userId: '',
  });

  ngOnInit(): void {
    const productId = this.route.snapshot.paramMap.get('id');
    if (!productId) {
      this.error.set('Produit introuvable.');
      this.loading.set(false);
      return;
    }
    this.productApi.getById(productId).subscribe({
      next: (product) => {
        this.product.set(product);
        this.loading.set(false);
        this.loadSeller(product);
        this.loadMedias(product);
      },
      error: () => {
        this.error.set('Impossible de charger les produits pour le moment.');
        this.loading.set(false);
      },
    });
  }

  private loadSeller(product: Product): void {
    this.userApi.getUser(product.userId).subscribe({
      next: (user) => this.seller.set(user ?? { id: '', name: '', avatar: '' }),
      error: () => {},
    });
  }

  private loadMedias(product: Product): void {
    this.mediaApi.getByProduct(product.id).subscribe({
      next: (medias) => this.medias.update((map) => new Map(map).set(product.id, medias)),
      error: () => {},
    });
  }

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

  private route = inject(ActivatedRoute);
}
