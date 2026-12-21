
import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';

import { AuthService } from '../services/auth.service';

export const authGuard: CanActivateFn = (route, state) => {

  const authService = inject(AuthService);
  const router = inject(Router);

  const token = authService.getToken();
  const user = authService.getUser();

  // Check whether JWT token and user details exist
  if (!token || !user) {
    authService.removeToken();
    return router.createUrlTree(['/login']);
  }

  const role = user.role;

  // Allow only valid roles
  const validRoles = ['ADMIN', 'PARENT', 'STUDENT', 'TEACHER'];

  if (!validRoles.includes(role)) {
    authService.removeToken();
    return router.createUrlTree(['/login']);
  }

  // All authenticated roles can access the common dashboard
  if (state.url === '/admin/dashboard') {
    return true;
  }

  // Only ADMIN can access Admin Management modules
  if (role === 'ADMIN') {
    return true;
  }

  // Other roles cannot access Admin Management modules
  return router.createUrlTree(['/admin/dashboard']);
};
