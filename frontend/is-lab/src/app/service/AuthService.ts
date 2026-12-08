import { inject, Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { filter, fromEvent, Observable, tap } from 'rxjs';
import { environment } from '../environment';
import { AuthRequest, AuthResponse } from '../model/Model';

export type UserRole = 'ADMIN' | 'USER';

export interface YandexLoginConfig {
  clientId: string;
  redirectUri: string;
  state: string;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private url = `${environment.apiUrl}/auth/public`;

  readonly loginFromAnotherTab$ = fromEvent<StorageEvent>(window, 'storage').pipe(
    filter(event => event.storageArea === localStorage && event.key === 'accessToken' && !!event.newValue),
  );

  username = signal<string | null>(null);
  role = signal<UserRole | null>(null);

  authenticate(action: 'login' | 'register', request: AuthRequest) {
    return this.requestTokens(action, request);
  }

  startYandexLogin() {
    return this.http.get<YandexLoginConfig>(`${this.url}/yandex/start`);
  }

  exchangeYandexToken(accessToken: string, state: string) {
    return this.requestTokens('yandex/exchange', { accessToken, state });
  }

  refresh() {
    return this.requestTokens('refresh', { refreshToken: this.getRefreshToken() });
  }

  private requestTokens(path: string, body: object): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.url}/${path}`, body).pipe(
      tap(({ accessToken, refreshToken }) => {
        localStorage.setItem('refreshToken', refreshToken);
        localStorage.setItem('accessToken', accessToken);
      }),
    );
  }

  loadName() {
    this.http
      .get(`${environment.apiUrl}/auth/name`, { responseType: 'text' })
      .subscribe((name) => this.username.set(name));
    this.http
      .get(`${environment.apiUrl}/auth/role`, { responseType: 'text' })
      .subscribe((role) => this.role.set(role as UserRole));
  }

  logout(): void {
    localStorage.removeItem('accessToken');
    localStorage.removeItem('refreshToken');
    this.username.set(null);
    this.role.set(null);
  }

  isAuthenticated(): boolean {
    return this.getAccessToken() !== null;
  }

  getAccessToken(): string | null {
    return localStorage.getItem('accessToken');
  }

  getRefreshToken(): string | null {
    return localStorage.getItem('refreshToken');
  }
}
