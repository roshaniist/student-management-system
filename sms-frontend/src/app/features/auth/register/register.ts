
import { Component, ChangeDetectorRef, OnDestroy } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { LucideAngularModule, Eye, EyeOff } from 'lucide-angular';
import { finalize } from 'rxjs';

import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-register',
  imports: [FormsModule, LucideAngularModule],
  templateUrl: './register.html',
  styleUrl: './register.css',
})
export class Register implements OnDestroy {

  fullName: string = '';
  email: string = '';
  password: string = '';
  confirmPassword: string = '';

  showPassword: boolean = false;
  showConfirmPassword: boolean = false;

  passwordError: string = '';
  apiError: string = '';
  successMessage: string = '';

  isSubmitting: boolean = false;

  private successMessageTimer?: ReturnType<typeof setTimeout>;

  readonly Eye = Eye;
  readonly EyeOff = EyeOff;

  constructor(
    private authService: AuthService,
    private cdr: ChangeDetectorRef
  ) {}

  togglePasswordVisibility(): void {
    this.showPassword = !this.showPassword;
  }

  toggleConfirmPasswordVisibility(): void {
    this.showConfirmPassword = !this.showConfirmPassword;
  }

  validateForm(): boolean {

    this.passwordError = '';

    if (
      !this.fullName.trim() ||
      !this.email.trim() ||
      !this.password ||
      !this.confirmPassword
    ) {
      this.passwordError = 'Please fill in all fields.';
      return false;
    }

    if (this.password.length < 8) {
      this.passwordError =
        'Password must contain at least 8 characters.';
      return false;
    }

    if (this.password !== this.confirmPassword) {
      this.passwordError = 'Passwords do not match.';
      return false;
    }

    return true;
  }

  onSubmit(): void {

    if (this.isSubmitting) {
      return;
    }

    this.apiError = '';
    this.successMessage = '';

    if (this.successMessageTimer) {
      clearTimeout(this.successMessageTimer);
    }

    if (!this.validateForm()) {
      return;
    }

    this.isSubmitting = true;
    this.cdr.markForCheck();

    const request = {
      fullName: this.fullName.trim(),
      email: this.email.trim(),
      password: this.password
    };

    this.authService.register(request)
      .pipe(
        finalize(() => {
          this.isSubmitting = false;
          this.cdr.markForCheck();
        })
      )
      .subscribe({

        next: () => {

          this.successMessage =
            'Account created successfully. Please sign in.';

          this.fullName = '';
          this.email = '';
          this.password = '';
          this.confirmPassword = '';
          this.passwordError = '';

          // Remove success message after 4 seconds
          this.successMessageTimer = setTimeout(() => {
            this.successMessage = '';
            this.cdr.markForCheck();
          }, 2000);

          this.cdr.markForCheck();
        },

        error: (error: HttpErrorResponse) => {

          this.apiError =
            error.error?.message ||
            'Registration failed. Please try again.';

          this.cdr.markForCheck();
        }

      });
  }

  ngOnDestroy(): void {
    if (this.successMessageTimer) {
      clearTimeout(this.successMessageTimer);
    }
  }
}
