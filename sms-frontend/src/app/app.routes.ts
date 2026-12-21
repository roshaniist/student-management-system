
import { Routes } from '@angular/router';

import { authGuard } from './core/guards/auth.guard';

export const routes: Routes = [

  // Login
  {
    path: 'login',
    loadComponent: () =>
      import('./features/auth/login/login')
        .then(m => m.Login)
  },

  // Register
  {
    path: 'register',
    loadComponent: () =>
      import('./features/auth/register/register')
        .then(m => m.Register)
  },

  // Admin Dashboard
  {
    path: 'admin/dashboard',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/admin/dashboard/admin-dashboard')
        .then(m => m.AdminDashboard)
  },

  // Admin Users Management
  {
    path: 'admin/users',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/admin/users/users')
        .then(m => m.Users)
  },

  // Admin Students Management
  {
    path: 'admin/students',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/admin/student/student')
        .then(m => m.Students)
  },

  // Admin Reports Management
  {
    path: 'admin/reports',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/report/report')
        .then(m => m.Reports)
  },

  // Admin Teachers Management
  {
    path: 'admin/teachers',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/admin/teacher/teacher')
        .then(m => m.Teachers)
  },

  // Admin Parents Management
  {
    path: 'admin/parents',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/admin/parent/parent')
        .then(m => m.Parents)
  },

  // Admin Classrooms Management
  {
    path: 'admin/classrooms',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/admin/classroom/classroom')
        .then(m => m.Classrooms)
  },

  // Admin Attendance Management
  {
    path: 'admin/attendance',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/admin/attendance/attendance')
        .then(m => m.Attendance)
  },

  // Admin Leave Management
  {
    path: 'admin/leaves',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/admin/leave/leave')
        .then(m => m.Leave)
  },

  // Default Route
  {
    path: '',
    redirectTo: 'login',
    pathMatch: 'full'
  },

  // Wildcard Route
  {
    path: '**',
    redirectTo: 'login'
  }

];
