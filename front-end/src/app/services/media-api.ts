import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../api.config';
import { Media } from '../models';

@Injectable({ providedIn: 'root' })
export class MediaApi {
  private http = inject(HttpClient);
  private url = `${API_URL}/media`;

  getByProduct(productId: string): Observable<Media[]> {
    return this.http.get<Media[]>(`${this.url}/product/${productId}`);
  }

  upload(productId: string, file: File): Observable<Media> {
    const form = new FormData();
    form.append('file', file);
    return this.http.post<Media>(`${this.url}/product/${productId}`, form);
  }

  delete(mediaId: string): Observable<void> {
    return this.http.delete<void>(`${this.url}/${mediaId}`);
  }
}
