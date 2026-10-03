import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map, switchMap } from 'rxjs';

export interface AuthenticatedUser {
  id: string;
  email: string;
  createdAt: string;
}

export interface Credentials {
  email: string;
  password: string;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);

  currentUser(): Observable<AuthenticatedUser> {
    return this.http.get<AuthenticatedUser>('/api/auth/me');
  }

  register(credentials: Credentials): Observable<AuthenticatedUser> {
    return this.getCsrfToken().pipe(
      switchMap(() => this.http.post<AuthenticatedUser>('/api/auth/register', credentials)),
      switchMap(() => this.login(credentials)),
    );
  }

  login(credentials: Credentials): Observable<AuthenticatedUser> {
    return this.getCsrfToken().pipe(
      switchMap(() => this.http.post<AuthenticatedUser>('/api/auth/login', credentials)),
      switchMap((user) => this.getCsrfToken().pipe(map(() => user))),
    );
  }

  logout(): Observable<void> {
    return this.getCsrfToken().pipe(
      switchMap(() => this.http.post<void>('/api/auth/logout', {})),
    );
  }

  private getCsrfToken(): Observable<{ token: string }> {
    return this.http.get<{ token: string }>('/api/auth/csrf');
  }
}
