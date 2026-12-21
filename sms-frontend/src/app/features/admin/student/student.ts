
import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';

import {
  AdminService,
  AdminStudentSummary,
  UpdateStudentRequest
} from '../../../core/services/admin.service';

@Component({
  selector: 'app-student',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './student.html',
  styleUrl: './student.css'
})
export class Students implements OnInit {

  students: AdminStudentSummary[] = [];

  loading = true;
  errorMessage = '';
  successMessage = '';

  selectedStudent: AdminStudentSummary | null = null;

  showView = false;
  showEdit = false;

  editStudent: UpdateStudentRequest = {
    admissionNumber: '',
    dateOfBirth: '',
    userId: 0,
    parentId: 0,
    classRoomId: 0
  };

  constructor(
    private adminService: AdminService,
    private cdr: ChangeDetectorRef,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadStudents();
  }

  // Go to Admin Dashboard
  goToDashboard(): void {
    this.router.navigate(['/admin/dashboard']);
  }

  // Load all students
  loadStudents(): void {

    this.loading = true;
    this.errorMessage = '';

    this.adminService.getAllStudents().subscribe({

      next: (response) => {
        this.students = response;
        this.loading = false;

        console.log('Students:', response);

        this.cdr.markForCheck();
      },

      error: (error) => {
        console.error('Students API Error:', error);

        this.errorMessage =
          error.error?.message || 'Unable to load students.';

        this.loading = false;

        this.cdr.markForCheck();
      }

    });
  }

  // View student details
  viewStudent(studentId: number): void {

    this.errorMessage = '';
    this.successMessage = '';

    this.adminService.getStudentById(studentId).subscribe({

      next: (response) => {
        this.selectedStudent = response;
        this.showView = true;
        this.showEdit = false;

        this.cdr.markForCheck();
      },

      error: (error) => {
        console.error('View Student Error:', error);

        this.errorMessage =
          error.error?.message || 'Unable to load student details.';

        this.cdr.markForCheck();
      }

    });
  }

  // Open edit form
  editStudentDetails(studentId: number): void {

    this.errorMessage = '';
    this.successMessage = '';

    this.adminService.getStudentById(studentId).subscribe({

      next: (response) => {

        this.selectedStudent = response;

        this.editStudent = {
          admissionNumber: response.admissionNumber,
          dateOfBirth: response.dateOfBirth,
          userId: response.userId,
          parentId: response.parentId,
          classRoomId: response.classRoomId
        };

        this.showView = false;
        this.showEdit = true;

        this.cdr.markForCheck();
      },

      error: (error) => {
        console.error('Edit Student Error:', error);

        this.errorMessage =
          error.error?.message || 'Unable to load student for editing.';

        this.cdr.markForCheck();
      }

    });
  }

  // Update student
  updateStudent(): void {

    if (!this.selectedStudent) {
      return;
    }

    this.errorMessage = '';
    this.successMessage = '';

    this.adminService.updateStudent(
      this.selectedStudent.id,
      this.editStudent
    ).subscribe({

      next: () => {

        this.successMessage = 'Student updated successfully.';

        this.showEdit = false;
        this.selectedStudent = null;

        this.loadStudents();

        this.cdr.markForCheck();
      },

      error: (error) => {
        console.error('Update Student Error:', error);

        this.errorMessage =
          error.error?.message || 'Unable to update student.';

        this.cdr.markForCheck();
      }

    });
  }

  // Deactivate student instead of permanent delete
  deactivateStudent(studentId: number): void {

    const confirmDeactivate = confirm(
      'Are you sure you want to deactivate this student?'
    );

    if (!confirmDeactivate) {
      return;
    }

    this.errorMessage = '';
    this.successMessage = '';

    this.adminService.deactivateStudent(studentId).subscribe({

      next: () => {

        this.successMessage = 'Student deactivated successfully.';

        this.showView = false;
        this.showEdit = false;
        this.selectedStudent = null;

        this.loadStudents();

        this.cdr.markForCheck();
      },

      error: (error) => {
        console.error('Deactivate Student Error:', error);

        this.errorMessage =
          error.error?.message || 'Unable to deactivate student.';

        this.cdr.markForCheck();
      }

    });
  }

  // Close view/edit section
  closeDetails(): void {

    this.selectedStudent = null;
    this.showView = false;
    this.showEdit = false;

    this.errorMessage = '';
    this.successMessage = '';

    this.cdr.markForCheck();
  }

}
