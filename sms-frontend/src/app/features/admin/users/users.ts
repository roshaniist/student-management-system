
import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';

import {
  AdminService,
  AdminUser,
  CreateUserRequest
} from '../../../core/services/admin.service';

type UserRole = 'STUDENT' | 'TEACHER' | 'PARENT';

@Component({
  selector: 'app-users',
  standalone: true,
  imports: [RouterLink, FormsModule],
  templateUrl: './users.html',
  styleUrl: './users.css'
})
export class Users implements OnInit {

  users: AdminUser[] = [];

  loading = true;
  errorMessage = '';

  actionLoading = false;
  actionErrorMessage = '';
  successMessage = '';

  // Add User Form
  showAddUserForm = false;

  selectedRole: UserRole = 'STUDENT';

  fullName = '';
  email = '';
  password = '';

  // Student Details
  admissionNumber = '';
  dateOfBirth = '';
  parentId = 0;
  classRoomId = 0;

  // Teacher Details
  employeeNumber = '';
  qualification = '';
  specialization = '';
  joiningDate = '';

  // Parent Details
  occupation = '';
  alternatePhoneNumber = '';

  constructor(
    private adminService: AdminService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadUsers();
  }

  // Load All Users
  loadUsers(): void {

    this.loading = true;
    this.errorMessage = '';

    this.adminService.getAllUsers().subscribe({

      next: (response: AdminUser[]) => {

        this.users = response;
        this.loading = false;

        this.cdr.detectChanges();
      },

      error: (error) => {

        console.error('Users API Error:', error);

        this.errorMessage = 'Unable to load users.';
        this.loading = false;

        this.cdr.detectChanges();
      }

    });

  }

  // Open Add User Form
  openAddUserForm(): void {
    this.showAddUserForm = true;
    this.actionErrorMessage = '';
    this.successMessage = '';
  }

  // Close Add User Form
  closeAddUserForm(): void {
    this.showAddUserForm = false;
    this.resetForm();
  }

  // Change Selected Role
  onRoleChange(): void {
    this.actionErrorMessage = '';
  }

  // Create User
  createUser(): void {

    this.actionLoading = true;
    this.actionErrorMessage = '';
    this.successMessage = '';

    const request: CreateUserRequest = {
      fullName: this.fullName,
      email: this.email,
      password: this.password,
      role: this.selectedRole
    };

    if (this.selectedRole === 'STUDENT') {
      request.studentDetails = {
        admissionNumber: this.admissionNumber,
        dateOfBirth: this.dateOfBirth,
        parentId: Number(this.parentId),
        classRoomId: Number(this.classRoomId)
      };
    }

    if (this.selectedRole === 'TEACHER') {
      request.teacherDetails = {
        employeeNumber: this.employeeNumber,
        qualification: this.qualification,
        specialization: this.specialization,
        joiningDate: this.joiningDate
      };
    }

    if (this.selectedRole === 'PARENT') {
      request.parentDetails = {
        occupation: this.occupation,
        alternatePhoneNumber: this.alternatePhoneNumber
      };
    }

    this.adminService.createUser(request).subscribe({

      next: () => {

        this.successMessage = 'User created successfully.';
        this.actionLoading = false;

        this.closeAddUserForm();
        this.loadUsers();

        this.cdr.detectChanges();
      },

      error: (error) => {

        console.error('Create User Error:', error);

        this.actionErrorMessage =
          error.error?.message || 'Unable to create user.';

        this.actionLoading = false;

        this.cdr.detectChanges();
      }

    });

  }

  // Reset Form
  resetForm(): void {

    this.selectedRole = 'STUDENT';

    this.fullName = '';
    this.email = '';
    this.password = '';

    this.admissionNumber = '';
    this.dateOfBirth = '';
    this.parentId = 0;
    this.classRoomId = 0;

    this.employeeNumber = '';
    this.qualification = '';
    this.specialization = '';
    this.joiningDate = '';

    this.occupation = '';
    this.alternatePhoneNumber = '';

  }

  // Activate User
  activateUser(userId: number): void {

    this.actionLoading = true;
    this.actionErrorMessage = '';
    this.successMessage = '';

    this.adminService.activateUser(userId).subscribe({

      next: () => {

        this.successMessage = 'User activated successfully.';
        this.actionLoading = false;

        this.loadUsers();

        this.cdr.detectChanges();
      },

      error: (error) => {

        console.error('Activate User Error:', error);

        this.actionErrorMessage = 'Unable to activate user.';
        this.actionLoading = false;

        this.cdr.detectChanges();
      }

    });

  }

  // Deactivate User
  deactivateUser(userId: number): void {

    this.actionLoading = true;
    this.actionErrorMessage = '';
    this.successMessage = '';

    this.adminService.deactivateUser(userId).subscribe({

      next: () => {

        this.successMessage = 'User deactivated successfully.';
        this.actionLoading = false;

        this.loadUsers();

        this.cdr.detectChanges();
      },

      error: (error) => {

        console.error('Deactivate User Error:', error);

        this.actionErrorMessage = 'Unable to deactivate user.';
        this.actionLoading = false;

        this.cdr.detectChanges();
      }

    });

  }

}
