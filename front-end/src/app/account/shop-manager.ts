import { Component, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { UserApi } from '../services/user-api';
import { FormError, Product, ProductForm, PublicUser } from '../models';
import { ProductApi } from '../services/product-api';
import { HttpErrorResponse } from '@angular/common/http';
import { Auth } from '../services/auth';
import { pressEffect } from '../public-functions';

@Component({
  selector: 'app-shop-manager',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './shop-manager.html',
})
export class ShopManager implements OnInit {
  private auth = inject(Auth);
  private router = inject(Router);
  private productApi = inject(ProductApi);
  protected products = signal<Product[]>([]);

  protected readonly error = signal<FormError | null>(null);
  protected isExpanded = signal(false);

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
    price: ['', Validators.min(0.1)],
    quantity: ['', Validators.min(1)],
  });

  ngOnInit(): void {
    const userId = this.auth.userId();

    if (!userId) {
      this.router.navigate(['/login']);
      return;
    }

    this.productApi.getBySeller(userId).subscribe({
      next: (products) => this.products.set(products),
      error: () => {},
    });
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
      next: () => {},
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
}
