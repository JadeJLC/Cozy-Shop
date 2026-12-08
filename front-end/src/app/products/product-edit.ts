import { Component, inject, input, OnInit, output, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import {
  AbstractControl,
  FormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  Validators,
} from '@angular/forms';

import { MediaApi } from '../services/media-api';
import { ProductApi } from '../services/product-api';
import { FormError, Media, Product, ProductForm } from '../models';
import { pressEffect } from '../public-functions';
import { mediaUrl } from '../api.config';

// Limite d'upload fixée par la checklist (2 Mo), identique à celle des avatars
const MAX_IMAGE_SIZE = 2 * 1024 * 1024;

@Component({
  selector: 'app-product-edit',
  imports: [ReactiveFormsModule],
  templateUrl: './product-edit.html',
  host: { style: 'display: contents' },
})
export class ProductEdit implements OnInit {
  private productApi = inject(ProductApi);
  private mediaApi = inject(MediaApi);
  private builder = inject(FormBuilder);

  readonly product = input.required<Product>();
  readonly updatedProduct = output<Product>();

  readonly cancelled = output<void>();
  readonly failed = output<FormError | null>();

  readonly mediasChanged = output<Media[]>();

  protected readonly mediaUrl = mediaUrl;
  protected readonly medias = signal<Media[]>([]);
  protected readonly saving = signal(false);
  protected readonly uploading = signal(false);
  protected readonly imageError = signal<string | null>(null);

  ngOnInit(): void {
    this.fillForm();

    this.mediaApi.getByProduct(this.product().id).subscribe({
      next: (medias) => this.medias.set(medias),
      error: (err: HttpErrorResponse) => this.failed.emit(this.toFormError(err)),
    });
  }

  // Formulaire
  protected form = this.builder.nonNullable.group({
    name: ['', [Validators.required, Validators.minLength(3), Validators.maxLength(60)]],
    description: ['', [Validators.maxLength(900)]],
    price: [0, [Validators.required, Validators.min(0), Validators.max(8000)]],
    quantity: [0, [Validators.required, Validators.min(0), Validators.max(20), this.integerOnly]],
  });

  private integerOnly(control: AbstractControl): ValidationErrors | null {
    const value = control.value;
    if (value === null || value === '') {
      return null;
    }
    return Number.isInteger(Number(value)) ? null : { integer: true };
  }

  protected get name() {
    return this.form.controls.name;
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

  private fillForm(): void {
    const { name, description, price, quantity } = this.product();
    this.form.reset({ name, description: description ?? '', price, quantity });
  }

  public cancel(target: EventTarget | null) {
    pressEffect(target);
    this.fillForm();
    this.failed.emit(null);
    this.cancelled.emit();
  }

  public sendForm(target: EventTarget | null) {
    pressEffect(target);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const payload: ProductForm = {
      name: this.name.value,
      description: this.description.value,
      price: Number(this.price.value),
      quantity: Number(this.quantity.value),
    };

    this.failed.emit(null);
    this.saving.set(true);
    this.productApi.update(this.product().id, payload).subscribe({
      next: (updated) => {
        this.saving.set(false);
        this.updatedProduct.emit(updated);
      },
      error: (err: HttpErrorResponse) => {
        this.saving.set(false);
        this.failed.emit(this.toFormError(err));
      },
    });
  }

  private toFormError(err: HttpErrorResponse): FormError {
    return {
      code: err.status != 0 ? err.status : 503,
      message: err.error?.message ?? 'Le serveur ne répond pas. Réessayez plus tard.',
    };
  }

  // Images
  public onImageSelected(event: Event) {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    input.value = '';

    if (!file) {
      return;
    }

    this.imageError.set(null);
    this.failed.emit(null);

    if (file.size > MAX_IMAGE_SIZE) {
      this.imageError.set('Le fichier est trop volumineux (2 Mo maximum).');
      return;
    }

    this.uploading.set(true);
    this.mediaApi.upload(this.product().id, file).subscribe({
      next: (media) => {
        this.uploading.set(false);
        this.updateMedias([...this.medias(), media]);
      },
      error: (err: HttpErrorResponse) => {
        this.uploading.set(false);
        this.failed.emit(this.toFormError(err));
      },
    });
  }

  public removeImage(target: EventTarget | null, mediaId: string) {
    pressEffect(target);
    this.imageError.set(null);
    this.failed.emit(null);

    this.mediaApi.delete(mediaId).subscribe({
      next: () => this.updateMedias(this.medias().filter((m) => m.id !== mediaId)),
      error: (err: HttpErrorResponse) => this.failed.emit(this.toFormError(err)),
    });
  }

  private updateMedias(medias: Media[]): void {
    this.medias.set(medias);
    this.mediasChanged.emit(medias);
  }
}
