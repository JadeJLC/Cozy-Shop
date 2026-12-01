import { Component, inject, OnInit, signal, computed } from '@angular/core';
import { ProductApi } from '../services/product-api';
import { MediaApi } from '../services/media-api';
import { Media, Product, PublicUser } from '../models';
import { UserApi } from '../services/user-api';
import { ActivatedRoute, RouterLink } from '@angular/router';

import { avatarUrl, mediaUrl } from '../api.config';
import { Auth } from '../services/auth';
import { pressEffect } from '../public-functions';

import { ImageCarousel } from '../products/image-carousel';

@Component({
  selector: 'app-product',
  imports: [RouterLink],
  templateUrl: './productpage.html',
})
export class ProductPage implements OnInit {
  private productApi = inject(ProductApi);
  private mediaApi = inject(MediaApi);
  private userApi = inject(UserApi);
  private auth = inject(Auth);

  readonly medias = signal<Map<string, Media[]>>(new Map());
  readonly seller = signal<PublicUser>({ id: '', name: '', avatar: '', role: 'CLIENT' });
  readonly loadingerror = signal<string | null>(null);

  protected readonly mediaUrl = mediaUrl;
  protected readonly avatarUrl = avatarUrl;
  protected editing = signal(false);

  private route = inject(ActivatedRoute);

  readonly isSelf = computed(() => {
    const me = this.auth.userId();
    return me !== null && me === this.product()?.userId;
  });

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
      this.loadingerror.set('Produit introuvable.');
      return;
    }
    this.productApi.getById(productId).subscribe({
      next: (product) => {
        this.product.set(product);

        this.loadSeller(product);
        this.loadMedias(product);
      },
      error: () => {
        this.loadingerror.set('Impossible de charger les produits pour le moment.');
      },
    });
  }

  public editArticlePage(target: EventTarget | null): void {
    pressEffect(target);
    this.editing.set(!this.editing());
  }

  private loadSeller(product: Product): void {
    this.userApi.getUser(product.userId).subscribe({
      next: (user) => this.seller.set(user ?? { id: '', name: '', avatar: '' }),
      error: () => this.loadingerror.set('Impossible de charger le vendeur.'),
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
}
