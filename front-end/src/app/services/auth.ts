import { HttpClient } from '@angular/common/http';
import { computed, inject, Injectable, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { API_URL } from '../api.config';
import { LoginRequest, LoginResponse, RegisterRequest, TokenClaims, User } from '../models';

const TOKEN_KEY = 'cozy_token';

@Injectable({ providedIn: 'root' })
export class Auth {
  private http = inject(HttpClient);
  private router = inject(Router);

  private tokenSignal = signal<string | null>(this.readToken());
  readonly token = this.tokenSignal.asReadonly();
  private claims = computed(() => this.decode(this.tokenSignal()));

  login(request: LoginRequest): Observable<LoginResponse> {
    return this.http
      .post<LoginResponse>(`${API_URL}/auth/login`, request)
      .pipe(tap((response) => this.setToken(response.token)));
  }

  register(request: RegisterRequest): Observable<User> {
    return this.http.post<User>(`${API_URL}/auth/register`, request);
  }

  logout(): void {
    this.setToken(null);
    this.router.navigate(['/login']);
  }

  isLoggedIn(): boolean {
    const claims = this.claims();
    return claims !== null && claims.exp * 1000 > Date.now();
  }

  isSeller(): boolean {
    return this.isLoggedIn() && this.claims()?.role === 'SELLER';
  }

  userId(): string | null {
    return this.isLoggedIn() ? this.claims()!.sub : null;
  }

  private setToken(token: string | null): void {
    this.tokenSignal.set(token);
    try {
      if (token) {
        localStorage.setItem(TOKEN_KEY, token);
      } else {
        localStorage.removeItem(TOKEN_KEY);
      }
    } catch {
      // stockage indisponible : la session reste valable tant que la page est ouverte
    }
  }

  private readToken(): string | null {
    try {
      return localStorage.getItem(TOKEN_KEY);
    } catch {
      return null;
    }
  }

  // Lecture du contenu du token, pour l'affichage uniquement : c'est le serveur qui décide des droits
  private decode(token: string | null): TokenClaims | null {
    if (!token) {
      return null;
    }
    try {
      const payload = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
      return JSON.parse(atob(payload)) as TokenClaims;
    } catch {
      return null;
    }
  }
}
