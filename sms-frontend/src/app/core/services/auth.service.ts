
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface RegisterRequest {
  fullName: string;
  email: string;
  password: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface LoginResponse {
  message: string;
  token: string;
  userId: number;
  fullName: string;
  email: string;
  role: string;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private readonly apiUrl = 'http://localhost:8085/api/auth';

  private readonly tokenKey = 'sms_token';
  private readonly userKey = 'sms_user';

  constructor(private http: HttpClient) {}

  register(request: RegisterRequest): Observable<unknown> {
    return this.http.post<unknown>(
      `${this.apiUrl}/register`,
      request
    );
  }

  login(request: LoginRequest): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(
      `${this.apiUrl}/login`,
      request
    );
  }

  // Save JWT token
  saveToken(token: string, rememberMe: boolean): void {

    if (rememberMe) {
      localStorage.setItem(this.tokenKey, token);
      sessionStorage.removeItem(this.tokenKey);
    } else {
      sessionStorage.setItem(this.tokenKey, token);
      localStorage.removeItem(this.tokenKey);
    }
  }

  // Get JWT token
  getToken(): string | null {
    return (
      localStorage.getItem(this.tokenKey) ||
      sessionStorage.getItem(this.tokenKey)
    );
  }

  // Save logged-in user details
  saveUser(user: LoginResponse, rememberMe: boolean): void {

    const userDetails = {
      userId: user.userId,
      fullName: user.fullName,
      email: user.email,
      role: user.role
    };

    const userData = JSON.stringify(userDetails);

    if (rememberMe) {
      localStorage.setItem(this.userKey, userData);
      sessionStorage.removeItem(this.userKey);
    } else {
      sessionStorage.setItem(this.userKey, userData);
      localStorage.removeItem(this.userKey);
    }
  }

  // Get logged-in user details
  getUser(): Pick<LoginResponse, 'userId' | 'fullName' | 'email' | 'role'> | null {

    const userData =
      localStorage.getItem(this.userKey) ||
      sessionStorage.getItem(this.userKey);

    if (!userData) {
      return null;
    }

    try {
      return JSON.parse(userData);
    } catch {
      return null;
    }
  }

  // Remove token and user details
  removeToken(): void {
    localStorage.removeItem(this.tokenKey);
    sessionStorage.removeItem(this.tokenKey);

    localStorage.removeItem(this.userKey);
    sessionStorage.removeItem(this.userKey);
  }
}
