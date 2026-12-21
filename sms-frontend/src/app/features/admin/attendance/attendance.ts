
import {
  Component,
  OnInit,
  ChangeDetectorRef
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';

import {
  AdminService,
  AdminAttendance,
  AdminStudentSummary,
  AttendanceRequest,
  AttendanceStatus
} from '../../../core/services/admin.service';

@Component({
  selector: 'app-attendance',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './attendance.html',
  styleUrl: './attendance.css'
})
export class Attendance implements OnInit {

  // Attendance records
  attendanceList: AdminAttendance[] = [];

  // Active students for dropdown
  students: AdminStudentSummary[] = [];

  // Loading and messages
  isLoading = false;
  isSaving = false;
  errorMessage = '';
  successMessage = '';

  // Form visibility
  isFormVisible = false;
  isDetailsVisible = false;

  // Selected attendance
  selectedAttendance: AdminAttendance | null = null;

  // Edit mode
  editingAttendanceId: number | null = null;

  // Attendance form
  formData: AttendanceRequest = {
    studentId: 0,
    attendanceDate: this.getTodayDate(),
    status: 'PRESENT',
    remarks: ''
  };

  // Filter properties
  searchTerm = '';
  filterDate = '';
  filterStatus: AttendanceStatus | '' = '';
  filterStudentId: number | '' = '';

  readonly attendanceStatuses: AttendanceStatus[] = [
    'PRESENT',
    'ABSENT'
  ];

  constructor(
    private adminService: AdminService,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadAttendance();
    this.loadStudents();
  }

  // ==================== NAVIGATION ====================

  goToDashboard(): void {
    this.router.navigate(['/admin/dashboard']);
  }

  // Get today's date in local format
  private getTodayDate(): string {
    const today = new Date();

    const year = today.getFullYear();
    const month = String(today.getMonth() + 1).padStart(2, '0');
    const day = String(today.getDate()).padStart(2, '0');

    return `${year}-${month}-${day}`;
  }

  // ==================== LOAD ATTENDANCE ====================

  loadAttendance(): void {
    this.isLoading = true;
    this.errorMessage = '';
    this.cdr.detectChanges();

    this.adminService.getAllAttendance().subscribe({
      next: (response) => {
        this.attendanceList = response || [];
        this.isLoading = false;
        this.cdr.detectChanges();
      },
      error: (error) => {
        console.error('Error loading attendance:', error);

        this.errorMessage =
          error.error?.message || 'Failed to load attendance records.';

        this.isLoading = false;
        this.cdr.detectChanges();
      }
    });
  }

  // ==================== LOAD STUDENTS ====================

  loadStudents(): void {
    this.adminService.getAllStudents().subscribe({
      next: (response) => {
        this.students = (response || []).filter(
          student => student.active
        );

        this.cdr.detectChanges();
      },
      error: (error) => {
        console.error('Error loading students:', error);

        this.errorMessage = 'Failed to load students.';
        this.cdr.detectChanges();
      }
    });
  }

  // ==================== OPEN CREATE FORM ====================

  openCreateForm(): void {
    this.resetForm();

    this.editingAttendanceId = null;
    this.isFormVisible = true;
    this.isDetailsVisible = false;
    this.errorMessage = '';
    this.successMessage = '';

    this.cdr.detectChanges();
  }

  // ==================== OPEN EDIT FORM ====================

  openEditForm(attendance: AdminAttendance): void {
    this.editingAttendanceId = attendance.id;

    this.formData = {
      studentId: attendance.studentId,
      attendanceDate: attendance.attendanceDate,
      status: attendance.status,
      remarks: attendance.remarks || ''
    };

    this.isFormVisible = true;
    this.isDetailsVisible = false;

    this.errorMessage = '';
    this.successMessage = '';

    this.cdr.detectChanges();
  }

  // ==================== SAVE ATTENDANCE ====================

  saveAttendance(): void {

    if (
      !this.formData.studentId ||
      !this.formData.attendanceDate ||
      !this.formData.status
    ) {
      this.errorMessage = 'Please fill all required fields.';
      return;
    }

    this.isSaving = true;
    this.errorMessage = '';
    this.successMessage = '';

    const request: AttendanceRequest = {
      studentId: Number(this.formData.studentId),
      attendanceDate: this.formData.attendanceDate,
      status: this.formData.status,
      remarks: this.formData.remarks || ''
    };

    this.cdr.detectChanges();

    if (this.editingAttendanceId !== null) {

      this.adminService.updateAttendance(
        this.editingAttendanceId,
        request
      ).subscribe({
        next: () => {
          this.successMessage = 'Attendance updated successfully.';
          this.isSaving = false;
          this.isFormVisible = false;

          this.loadAttendance();
          this.cdr.detectChanges();
        },
        error: (error) => {
          console.error('Error updating attendance:', error);

          this.errorMessage =
            error.error?.message || 'Failed to update attendance.';

          this.isSaving = false;
          this.cdr.detectChanges();
        }
      });

    } else {

      this.adminService.markAttendance(request).subscribe({
        next: () => {
          this.successMessage = 'Attendance marked successfully.';
          this.isSaving = false;
          this.isFormVisible = false;

          this.loadAttendance();
          this.cdr.detectChanges();
        },
        error: (error) => {
          console.error('Error marking attendance:', error);

          this.errorMessage =
            error.error?.message || 'Failed to mark attendance.';

          this.isSaving = false;
          this.cdr.detectChanges();
        }
      });
    }
  }

  // ==================== VIEW ATTENDANCE DETAILS ====================

  viewAttendance(attendance: AdminAttendance): void {
    this.selectedAttendance = attendance;
    this.isDetailsVisible = true;
    this.isFormVisible = false;

    this.cdr.detectChanges();
  }

  // ==================== DELETE ATTENDANCE ====================

  deleteAttendance(attendanceId: number): void {

    const confirmed = window.confirm(
      'Are you sure you want to delete this attendance record?'
    );

    if (!confirmed) {
      return;
    }

    this.errorMessage = '';
    this.successMessage = '';

    this.adminService.deleteAttendance(attendanceId).subscribe({
      next: () => {
        this.successMessage = 'Attendance deleted successfully.';

        this.isDetailsVisible = false;
        this.selectedAttendance = null;

        this.loadAttendance();
        this.cdr.detectChanges();
      },
      error: (error) => {
        console.error('Error deleting attendance:', error);

        this.errorMessage =
          error.error?.message || 'Failed to delete attendance.';

        this.cdr.detectChanges();
      }
    });
  }

  // ==================== SEARCH AND FILTER ====================

  get filteredAttendance(): AdminAttendance[] {

    return this.attendanceList.filter(attendance => {

      const matchesSearch =
        !this.searchTerm ||
        attendance.studentName
          .toLowerCase()
          .includes(this.searchTerm.toLowerCase());

      const matchesDate =
        !this.filterDate ||
        attendance.attendanceDate === this.filterDate;

      const matchesStatus =
        !this.filterStatus ||
        attendance.status === this.filterStatus;

      const matchesStudent =
        !this.filterStudentId ||
        attendance.studentId === Number(this.filterStudentId);

      return (
        matchesSearch &&
        matchesDate &&
        matchesStatus &&
        matchesStudent
      );
    });
  }

  // Reset all filters
  resetFilters(): void {
    this.searchTerm = '';
    this.filterDate = '';
    this.filterStatus = '';
    this.filterStudentId = '';
  }

  // ==================== CLOSE FORMS ====================

  closeForm(): void {
    this.isFormVisible = false;
    this.editingAttendanceId = null;
    this.resetForm();

    this.cdr.detectChanges();
  }

  closeDetails(): void {
    this.isDetailsVisible = false;
    this.selectedAttendance = null;

    this.cdr.detectChanges();
  }

  // ==================== RESET FORM ====================

  private resetForm(): void {
    this.formData = {
      studentId: 0,
      attendanceDate: this.getTodayDate(),
      status: 'PRESENT',
      remarks: ''
    };
  }
}
