import { Component, inject, OnInit, signal } from '@angular/core';
import {
  AbstractControl,
  FormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  Validators,
} from '@angular/forms';
import { Router } from '@angular/router';
import { FormError, Product, ProductForm } from '../models';
import { ProductApi } from '../services/product-api';
import { HttpErrorResponse } from '@angular/common/http';
import { Auth } from '../services/auth';
import { pressEffect } from '../public-functions';

import { ProductEdit } from '../products/product-edit';
import { ImageCarousel } from '../products/image-carousel';

@Component({
  selector: 'app-shop-manager',
  imports: [ReactiveFormsModule, ProductEdit, ImageCarousel],
  templateUrl: './shop-manager.html',
})
export class ShopManager implements OnInit {
  private auth = inject(Auth);
  private router = inject(Router);
  private productApi = inject(ProductApi);
  protected products = signal<Product[]>([]);

  protected readonly error = signal<FormError | null>(null);
  protected isExpanded = signal(false);
  protected readonly editingId = signal<string | null>(null);
  protected readonly deletingId = signal<string | null>(null);

  protected userId = '';

  //   Formulaire de création de produit
  private builder = inject(FormBuilder);

  protected get productname() {
    return this.form.controls.productname;
  }

  protected get description() {
    return this.form.controls.description;
  }

  protected get price() {
    return this.form.controls.price;
  }

  protected get quantity() {
    return this.form.controls.quantity;
  }

  protected form = this.builder.nonNullable.group({
    productname: ['', [Validators.required, Validators.minLength(3), Validators.maxLength(60)]],
    description: ['', [Validators.maxLength(900)]],
    price: ['', [Validators.required, Validators.min(0.1), Validators.max(8000)]],
    quantity: ['', [Validators.required, Validators.min(1), Validators.max(20), this.integerOnly]],
  });

  private integerOnly(control: AbstractControl): ValidationErrors | null {
    const value = control.value;
    if (value === null || value === '') {
      return null;
    }
    return Number.isInteger(Number(value)) ? null : { integer: true };
  }

  ngOnInit(): void {
    const userId = this.auth.userId();

    if (!userId) {
      this.router.navigate(['/login']);
      return;
    }

    this.userId = userId;

    this.loadProducts();
  }

  public loadProducts() {
    this.productApi.getBySeller(this.userId).subscribe({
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

  public reset(target: EventTarget | null) {
    pressEffect(target);
  }

  public sendForm(target: EventTarget | null) {
    pressEffect(target);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const product: ProductForm = {
      name: this.form.controls.productname.value,
      description: this.form.controls.description.value,
      price: Number(this.form.controls.price.value),
      quantity: Number(this.form.controls.quantity.value),
    };

    this.error.set(null);
    this.productApi.create(product).subscribe({
      next: () => {
        this.loadProducts();
      },
      error: (err: HttpErrorResponse) => {
        this.error.set({
          code: err.status != 0 ? err.status : 503,
          message: err.error?.message ?? 'Le serveur ne répond pas. Réessayez plus tard.',
        });
      },
    });
  }

  protected expandProductList() {
    this.isExpanded.set(true);
  }

  protected reduceProductList() {
    this.isExpanded.set(false);
  }

  // Modification d'un produit
  protected startEdit(target: EventTarget | null, productId: string) {
    pressEffect(target);
    this.error.set(null);
    this.deletingId.set(null);
    this.editingId.set(productId);
  }

  protected replaceSavedProduct(updated: Product) {
    this.products.update((list) => list.map((p) => (p.id === updated.id ? updated : p)));
    this.editingId.set(null);
  }

  protected onEditCancelled() {
    this.editingId.set(null);
    this.error.set(null);
  }

  // Suppression d'un produit
  protected askDeleteProduct(target: EventTarget | null, productId: string) {
    pressEffect(target);
    setTimeout(() => {
      this.error.set(null);
      this.deletingId.set(productId);
    }, 100);
  }

  protected cancelDeleteProduct(target: EventTarget | null) {
    pressEffect(target);
    setTimeout(() => {
      this.deletingId.set(null);
    }, 100);
  }

  protected confirmDeleteProduct(target: EventTarget | null, productId: string) {
    pressEffect(target);
    this.error.set(null);

    setTimeout(() => {
      this.productApi.delete(productId).subscribe({
        next: () => {
          this.products.update((list) => list.filter((p) => p.id !== productId));
          this.deletingId.set(null);
        },
        error: (err: HttpErrorResponse) => {
          this.deletingId.set(null);
          this.error.set({
            code: err.status != 0 ? err.status : 503,
            message: err.error?.message ?? 'Le serveur ne répond pas. Réessayez plus tard.',
          });
        },
      });
    }, 100);
  }
}
