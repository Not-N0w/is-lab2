import { inject, Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { environment } from '../environment';
import { AuthRequest, AuthResponse } from '../model/Model';

export type UserRole = 'ADMIN' | 'USER';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private url = `${environment.apiUrl}/auth/public`;

  username = signal<string | null>(null);
  role = signal<UserRole | null>(null);

  login(request: AuthRequest): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${this.url}/login`, request)
      .pipe(tap((res) => this.saveTokens(res)));
  }

  register(request: AuthRequest): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${this.url}/register`, request)
      .pipe(tap((res) => this.saveTokens(res)));
  }

  refresh(): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${this.url}/refresh`, { refreshToken: this.getRefreshToken() })
      .pipe(tap((res) => this.saveTokens(res)));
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

  private saveTokens(res: AuthResponse): void {
    localStorage.setItem('accessToken', res.accessToken);
    localStorage.setItem('refreshToken', res.refreshToken);
    this.loadName();
  }
}
