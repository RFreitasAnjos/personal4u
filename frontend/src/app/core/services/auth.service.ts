import { inject, Injectable, PLATFORM_ID } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { BehaviorSubject, Observable, tap, map } from 'rxjs';
import { isPlatformBrowser } from '@angular/common';
import { jwtDecode } from 'jwt-decode';
import { environment } from '../../../environments/environment';
import { API_ROUTES, TOKEN_KEY } from '../constants/api.constants';
import {
  AuthResponse,
  ChangePasswordRequest,
  JwtPayload,
  LoginRequest,
  RegisterRequest,
} from '../models/auth.model';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly platformId = inject(PLATFORM_ID);
  private readonly isBrowser = isPlatformBrowser(this.platformId);

  private readonly _isAuthenticated$ = new BehaviorSubject<boolean>(this.hasValidToken());
  readonly isAuthenticated$ = this._isAuthenticated$.asObservable();

  get token(): string | null {
    return this.isBrowser ? localStorage.getItem(TOKEN_KEY) : null;
  }

  get currentUser(): JwtPayload | null {
    const token = this.token;
    if (!token) return null;
    try {
      return jwtDecode<JwtPayload>(token);
    } catch {
      return null;
    }
  }

  login(payload: LoginRequest): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${environment.apiUrl}${API_ROUTES.AUTH.LOGIN}`, payload)
      .pipe(tap(res => this.saveToken(res.accessToken)));
  }

  register(payload: RegisterRequest): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${environment.apiUrl}${API_ROUTES.AUTH.REGISTER}`, payload)
      .pipe(tap(res => this.saveToken(res.accessToken)));
  }

  changePassword(payload: ChangePasswordRequest): Observable<void> {
    return this.http.post<void>(
      `${environment.apiUrl}${API_ROUTES.AUTH.CHANGE_PASSWORD}`,
      payload,
    );
  }

  logout(): void {
    if (this.isBrowser) localStorage.removeItem(TOKEN_KEY);
    this._isAuthenticated$.next(false);
    this.router.navigate(['/auth/login']);
  }

  private saveToken(token: string): void {
    if (this.isBrowser) localStorage.setItem(TOKEN_KEY, token);
    this._isAuthenticated$.next(true);
  }

  private hasValidToken(): boolean {
    if (!this.isBrowser) return false;
    const token = localStorage.getItem(TOKEN_KEY);
    if (!token) return false;
    try {
      const payload = jwtDecode<JwtPayload>(token);
      return payload.exp * 1000 > Date.now();
    } catch {
      return false;
    }
  }

  refreshAccessToken(): Observable<string> {
    return this.http
      .post<{ accessToken: string }>(`${environment.apiUrl}/auth/refresh`, {}, {
        withCredentials: true, // envia o cookie 'rt' automaticamente
      })
      .pipe(
        tap(res => this.saveToken(res.accessToken)),
        map(res => res.accessToken),
      );
  }
}
