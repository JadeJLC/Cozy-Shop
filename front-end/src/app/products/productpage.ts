import { Component, inject, OnInit, signal, computed } from '@angular/core';
import { ProductApi } from '../services/product-api';
import { Product, PublicUser, FormError } from '../models';
import { UserApi } from '../services/user-api';
import { ActivatedRoute, RouterLink, Router } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';

import { avatarUrl } from '../api.config';
import { Auth } from '../services/auth';
import { pressEffect } from '../public-functions';

import { ProductEdit } from './product-edit';
import { ImageCarousel } from './image-carousel';

@Component({
  selector: 'app-product',
  imports: [RouterLink, ProductEdit, ImageCarousel],
  templateUrl: './productpage.html',
})
export class ProductPage implements OnInit {
  private productApi = inject(ProductApi);
  private userApi = inject(UserApi);
  private auth = inject(Auth);

  readonly seller = signal<PublicUser>({ id: '', name: '', avatar: '', role: 'CLIENT' });
  readonly loadingerror = signal<string | null>(null);

  protected readonly avatarUrl = avatarUrl;

  protected readonly editing = signal(false);
  protected readonly editError = signal<FormError | null>(null);
  protected readonly saved = signal(false);

  private route = inject(ActivatedRoute);
  private router = inject(Router);
  protected readonly confirmingDelete = signal(false);

  readonly isSelf = computed(() => {
    const me = this.auth.userId();
    return me !== null && me === this.product()?.userId;
  });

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
      },
      error: () => {
        this.loadingerror.set('Impossible de charger les produits pour le moment.');
      },
    });
  }

  public editArticlePage(target: EventTarget | null): void {
    pressEffect(target);
    this.saved.set(false);
    this.editError.set(null);
    this.editing.set(true);
  }

  protected replaceSavedProduct(updated: Product): void {
    this.product.set(updated);
    this.editing.set(false);
    this.saved.set(true);
  }

  protected onEditCancelled(): void {
    this.editing.set(false);
    this.editError.set(null);
  }

  private loadSeller(product: Product): void {
    this.userApi.getUser(product.userId).subscribe({
      next: (user) => this.seller.set(user ?? { id: '', name: '', avatar: '' }),
      error: () => this.loadingerror.set('Impossible de charger le vendeur.'),
    });
  }

  // Supprimer un produit
  protected askDeleteProduct(target: EventTarget | null): void {
    pressEffect(target);
    setTimeout(() => {
      this.editError.set(null);
      this.saved.set(false);
      this.confirmingDelete.set(true);
    }, 100);
  }

  protected cancelDeleteProduct(target: EventTarget | null): void {
    pressEffect(target);
    setTimeout(() => {
      this.confirmingDelete.set(false);
    }, 100);
  }

  protected confirmDeleteProduct(target: EventTarget | null): void {
    pressEffect(target);
    this.editError.set(null);

    setTimeout(() => {
      this.productApi.delete(this.product().id).subscribe({
        next: () => this.router.navigate(['/products/me'], { replaceUrl: true }),
        error: (err: HttpErrorResponse) => {
          this.confirmingDelete.set(false);
          this.editError.set({
            code: err.status != 0 ? err.status : 503,
            message: err.error?.message ?? 'Le serveur ne répond pas. Réessayez plus tard.',
          });
        },
      });
    }, 100);
  }
}
