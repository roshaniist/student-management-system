
import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import {
  AdminService,
  AdminTeacher,
  CreateUserRequest,
  TeacherRequest
} from '../../../core/services/admin.service';

@Component({
  selector: 'app-teachers',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './teacher.html',
  styleUrl: './teacher.css'
})
export class Teachers implements OnInit {

  teachers: AdminTeacher[] = [];

  loading = false;
  saving = false;
  errorMessage = '';
  successMessage = '';

  showForm = false;
  showDetails = false;
  isEditMode = false;

  selectedTeacher: AdminTeacher | null = null;

  teacherForm: TeacherRequest = {
    employeeNumber: '',
    qualification: '',
    specialization: '',
    joiningDate: '',
    userId: 0
  };

  fullName = '';
  email = '';
  password = '';

  constructor(
    private adminService: AdminService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadTeachers();
  }

  loadTeachers(): void {
    this.loading = true;
    this.errorMessage = '';

    this.adminService.getAllTeachers().subscribe({
      next: (response) => {
        this.teachers = response;
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: (error) => {
        this.errorMessage =
          error.error?.message || 'Unable to load teachers.';
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  openCreateForm(): void {
    this.resetForm();
    this.isEditMode = false;
    this.showForm = true;
    this.showDetails = false;
  }

  openEditForm(teacher: AdminTeacher): void {
    this.selectedTeacher = teacher;

    this.teacherForm = {
      employeeNumber: teacher.employeeNumber,
      qualification: teacher.qualification,
      specialization: teacher.specialization,
      joiningDate: teacher.joiningDate,
      userId: teacher.userId
    };

    this.isEditMode = true;
    this.showForm = true;
    this.showDetails = false;
  }

  createTeacher(): void {
    this.errorMessage = '';
    this.successMessage = '';

    const request: CreateUserRequest = {
      fullName: this.fullName,
      email: this.email,
      password: this.password,
      role: 'TEACHER',
      teacherDetails: {
        employeeNumber: this.teacherForm.employeeNumber,
        qualification: this.teacherForm.qualification,
        specialization: this.teacherForm.specialization,
        joiningDate: this.teacherForm.joiningDate
      }
    };

    this.saving = true;

    this.adminService.createUser(request).subscribe({
      next: () => {
        this.successMessage = 'Teacher created successfully.';
        this.saving = false;
        this.showForm = false;
        this.resetForm();
        this.loadTeachers();
        this.cdr.detectChanges();
      },
      error: (error) => {
        this.errorMessage =
          error.error?.message || 'Unable to create teacher.';
        this.saving = false;
        this.cdr.detectChanges();
      }
    });
  }

  updateTeacher(): void {
    if (!this.selectedTeacher) {
      return;
    }

    this.errorMessage = '';
    this.successMessage = '';
    this.saving = true;

    this.adminService.updateTeacher(
      this.selectedTeacher.id,
      this.teacherForm
    ).subscribe({
      next: () => {
        this.successMessage = 'Teacher updated successfully.';
        this.saving = false;
        this.showForm = false;
        this.resetForm();
        this.loadTeachers();
        this.cdr.detectChanges();
      },
      error: (error) => {
        this.errorMessage =
          error.error?.message || 'Unable to update teacher.';
        this.saving = false;
        this.cdr.detectChanges();
      }
    });
  }

  viewTeacher(teacher: AdminTeacher): void {
    this.selectedTeacher = teacher;
    this.showDetails = true;
    this.showForm = false;
  }

  deactivateTeacher(teacher: AdminTeacher): void {
    const confirmed = confirm(
      `Are you sure you want to deactivate ${teacher.teacherName}?`
    );

    if (!confirmed) {
      return;
    }

    this.errorMessage = '';
    this.successMessage = '';

    this.adminService.deactivateTeacher(teacher.id).subscribe({
      next: () => {
        this.successMessage = 'Teacher deactivated successfully.';
        this.loadTeachers();
        this.cdr.detectChanges();
      },
      error: (error) => {
        this.errorMessage =
          error.error?.message || 'Unable to deactivate teacher.';
        this.cdr.detectChanges();
      }
    });
  }

  closeForm(): void {
    this.showForm = false;
    this.resetForm();
  }

  closeDetails(): void {
    this.showDetails = false;
    this.selectedTeacher = null;
  }

  private resetForm(): void {
    this.teacherForm = {
      employeeNumber: '',
      qualification: '',
      specialization: '',
      joiningDate: '',
      userId: 0
    };

    this.fullName = '';
    this.email = '';
    this.password = '';
    this.selectedTeacher = null;
  }
}
