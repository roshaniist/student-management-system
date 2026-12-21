
import { Component, ChangeDetectorRef } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { Router } from '@angular/router';

import {
  LucideAngularModule,
  Eye,
  EyeOff
} from 'lucide-angular';

import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-login',
  imports: [
    FormsModule,
    LucideAngularModule
  ],
  templateUrl: './login.html',
  styleUrl: './login.css',
})
export class Login {

  email: string = '';
  password: string = '';

  rememberMe: boolean = false;
  showPassword: boolean = false;

  loginError: string = '';
  isSubmitting: boolean = false;

  readonly Eye = Eye;
  readonly EyeOff = EyeOff;

  constructor(
    private authService: AuthService,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  togglePasswordVisibility(): void {
    this.showPassword = !this.showPassword;
  }

  onLogin(): void {

    if (this.isSubmitting) {
      return;
    }

    this.loginError = '';

    if (!this.email.trim() || !this.password) {
      this.loginError = 'Please enter your email and password.';
      return;
    }

    this.isSubmitting = true;
    this.cdr.markForCheck();

    const request = {
      email: this.email.trim(),
      password: this.password
    };

    this.authService.login(request)
      .subscribe({

        next: (response) => {

          // Check valid user role
          const validRoles = [
            'ADMIN',
            'PARENT',
            'STUDENT',
            'TEACHER'
          ];

          if (!validRoles.includes(response.role)) {

            this.loginError = 'Invalid user role.';
            this.isSubmitting = false;
            this.cdr.markForCheck();
            return;
          }

          // Save JWT Token
          this.authService.saveToken(
            response.token,
            this.rememberMe
          );

          // Save Logged-in User Details
          this.authService.saveUser(
            response,
            this.rememberMe
          );

          this.isSubmitting = false;
          this.cdr.markForCheck();

          // All roles use the same dashboard
          this.router.navigate(['/admin/dashboard']);

        },

        error: (error: HttpErrorResponse) => {

          this.loginError =
            error.error?.message ||
            'Invalid email or password. Please try again.';

          this.isSubmitting = false;
          this.cdr.markForCheck();
        }

      });
  }
}
