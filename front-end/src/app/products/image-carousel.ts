import { Component, computed, inject, input, OnInit, signal } from '@angular/core';

import { MediaApi } from '../services/media-api';
import { Media } from '../models';
import { mediaUrl } from '../api.config';

@Component({
  selector: 'app-image-carousel',
  templateUrl: './image-carousel.html',
  // Le composant n'ajoute pas de boîte : utile seulement si le CSS cible un enfant direct
  host: { style: 'display: contents' },
})
export class ImageCarousel implements OnInit {
  private mediaApi = inject(MediaApi);

  // Produit dont on affiche les images
  readonly productId = input.required<string>();
  // Texte alternatif des images
  readonly alt = input<string>('');

  protected readonly mediaUrl = mediaUrl;
  protected readonly medias = signal<Media[]>([]);

  private readonly index = signal(0);
  protected readonly error = signal('');

  // Reste valide si le nombre d'images change
  protected readonly current = computed(() =>
    Math.min(this.index(), Math.max(this.medias().length - 1, 0)),
  );

  ngOnInit(): void {
    this.mediaApi.getByProduct(this.productId()).subscribe({
      next: (medias) => this.medias.set(medias),
      error: () => {
        this.error.set('Impossible de charger les produits pour le moment.');
      },
    });
  }

  protected showPrevious(): void {
    const count = this.medias().length;
    this.index.set((this.current() - 1 + count) % count);
  }

  protected showNext(): void {
    const count = this.medias().length;
    this.index.set((this.current() + 1) % count);
  }
}
