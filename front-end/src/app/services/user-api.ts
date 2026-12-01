import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { forkJoin, map, Observable, of } from 'rxjs';
import { API_URL } from '../api.config';
import { ProfileForm, PublicUser, User } from '../models';

// Doit rester égal à la limite d'identifiants acceptée par GET /users/public
const MAX_IDS_PER_REQUEST = 50;

@Injectable({ providedIn: 'root' })
export class UserApi {
  private http = inject(HttpClient);
  private url = `${API_URL}/users`;

  getMe(): Observable<User> {
    return this.http.get<User>(`${this.url}/me`);
  }

  updateMe(profile: ProfileForm): Observable<User> {
    return this.http.put<User>(`${this.url}/me`, profile);
  }

  deleteMe(): Observable<void> {
    return this.http.delete<void>(`${this.url}/me`);
  }

  uploadAvatar(file: File): Observable<User> {
    const form = new FormData();
    form.append('file', file);
    return this.http.post<User>(`${this.url}/me/avatar`, form);
  }

  removeAvatar(): Observable<void> {
    return this.http.delete<void>(`${this.url}/me/avatar`);
  }

  // Nom et avatar de plusieurs vendeurs, en découpant par paquets
  getPublic(ids: string[]): Observable<PublicUser[]> {
    const unique = [...new Set(ids)];
    if (unique.length === 0) {
      return of([]);
    }

    const chunks: string[][] = [];
    for (let i = 0; i < unique.length; i += MAX_IDS_PER_REQUEST) {
      chunks.push(unique.slice(i, i + MAX_IDS_PER_REQUEST));
    }

    return forkJoin(
      chunks.map((chunk) =>
        this.http.get<PublicUser[]>(`${this.url}/public`, { params: { ids: chunk.join(',') } }),
      ),
    ).pipe(map((results) => results.flat()));
  }

  getUser(id: string): Observable<PublicUser> {
    return this.getPublic([id]).pipe(map((users) => users[0]));
  }
}
