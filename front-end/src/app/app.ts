import { Component, inject, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { ProductApi } from './services/product-api';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  protected readonly title = signal('front-end');

  private productApi = inject(ProductApi);

  constructor() {
    this.productApi.getAll().subscribe({
      next: (products) => console.log('Produits reçus :', products),
      error: (err) => console.error('Erreur API :', err),
    });
  }
}
