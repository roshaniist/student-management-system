
import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import {
  AdminService,
  AdminClassRoom,
  ClassRoomRequest
} from '../../../core/services/admin.service';

@Component({
  selector: 'app-classrooms',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './classroom.html',
  styleUrl: './classroom.css'
})
export class Classrooms implements OnInit {

  classrooms: AdminClassRoom[] = [];

  // Classroom-wise active student count
  studentCounts: { [classRoomId: number]: number } = {};

  loading = false;
  saving = false;

  errorMessage = '';
  successMessage = '';

  showForm = false;
  showDetails = false;
  isEditMode = false;

  selectedClassRoom: AdminClassRoom | null = null;

  classroomForm: ClassRoomRequest = {
    className: '',
    section: '',
    academicYear: '',
    capacity: 0
  };

  constructor(
    private adminService: AdminService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadClassRooms();
  }

  // ==================== LOAD CLASSROOMS ====================

  loadClassRooms(): void {
    this.loading = true;
    this.errorMessage = '';

    this.adminService.getAllClassRooms().subscribe({
      next: (response) => {
        this.classrooms = response;

        // Fetch all students to calculate classroom-wise count
        this.adminService.getAllStudents().subscribe({
          next: (students) => {

            this.studentCounts = {};

            // Count only active students
            students
              .filter(student => student.active)
              .forEach(student => {

                const classRoomId = student.classRoomId;

                this.studentCounts[classRoomId] =
                  (this.studentCounts[classRoomId] || 0) + 1;

              });

            this.loading = false;
            this.cdr.detectChanges();
          },
          error: () => {
            this.errorMessage = 'Failed to load student counts.';
            this.loading = false;
            this.cdr.detectChanges();
          }
        });
      },
      error: (error) => {
        this.errorMessage =
          error?.error?.message || 'Failed to load classrooms.';

        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  // ==================== CREATE CLASSROOM ====================

  openCreateForm(): void {
    this.resetForm();

    this.isEditMode = false;
    this.showDetails = false;
    this.showForm = true;
  }

  createClassRoom(): void {
    this.saving = true;
    this.errorMessage = '';
    this.successMessage = '';

    this.adminService.createClassRoom(this.classroomForm).subscribe({
      next: () => {
        this.successMessage = 'Classroom created successfully!';
        this.saving = false;
        this.showForm = false;

        this.loadClassRooms();
        this.cdr.detectChanges();
      },
      error: (error) => {
        this.errorMessage =
          error?.error?.message || 'Failed to create classroom.';

        this.saving = false;
        this.cdr.detectChanges();
      }
    });
  }

  // ==================== VIEW CLASSROOM ====================

  viewClassRoom(classroom: AdminClassRoom): void {
    this.loading = true;
    this.errorMessage = '';

    this.adminService.getClassRoomById(classroom.id).subscribe({
      next: (response) => {
        this.selectedClassRoom = response;
        this.showDetails = true;
        this.showForm = false;

        this.loading = false;
        this.cdr.detectChanges();
      },
      error: (error) => {
        this.errorMessage =
          error?.error?.message || 'Failed to load classroom details.';

        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  // ==================== EDIT CLASSROOM ====================

  openEditForm(classroom: AdminClassRoom): void {
    this.selectedClassRoom = classroom;

    this.classroomForm = {
      className: classroom.className,
      section: classroom.section,
      academicYear: classroom.academicYear,
      capacity: classroom.capacity
    };

    this.isEditMode = true;
    this.showDetails = false;
    this.showForm = true;

    this.errorMessage = '';
    this.successMessage = '';
  }

  updateClassRoom(): void {
    if (!this.selectedClassRoom) {
      return;
    }

    this.saving = true;
    this.errorMessage = '';
    this.successMessage = '';

    this.adminService.updateClassRoom(
      this.selectedClassRoom.id,
      this.classroomForm
    ).subscribe({
      next: () => {
        this.successMessage = 'Classroom updated successfully!';
        this.saving = false;
        this.showForm = false;
        this.selectedClassRoom = null;

        this.loadClassRooms();
        this.cdr.detectChanges();
      },
      error: (error) => {
        this.errorMessage =
          error?.error?.message || 'Failed to update classroom.';

        this.saving = false;
        this.cdr.detectChanges();
      }
    });
  }

  // ==================== DEACTIVATE CLASSROOM ====================

  deactivateClassRoom(classroom: AdminClassRoom): void {
    const confirmed = confirm(
      `Are you sure you want to deactivate classroom ${classroom.className} - ${classroom.section}?`
    );

    if (!confirmed) {
      return;
    }

    this.errorMessage = '';
    this.successMessage = '';

    this.adminService.deactivateClassRoom(classroom.id).subscribe({
      next: () => {
        this.successMessage = 'Classroom deactivated successfully!';
        this.loadClassRooms();
      },
      error: (error) => {
        this.errorMessage =
          error?.error?.message || 'Failed to deactivate classroom.';

        this.cdr.detectChanges();
      }
    });
  }

  // ==================== CLOSE FORM / DETAILS ====================

  closeForm(): void {
    this.showForm = false;
    this.isEditMode = false;
    this.selectedClassRoom = null;
    this.resetForm();
  }

  closeDetails(): void {
    this.showDetails = false;
    this.selectedClassRoom = null;
  }

  // ==================== RESET FORM ====================

  private resetForm(): void {
    this.classroomForm = {
      className: '',
      section: '',
      academicYear: '',
      capacity: 0
    };

    this.errorMessage = '';
    this.successMessage = '';
  }
}
