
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
  AdminReport,
  ReportRequest
} from '../../core/services/admin.service';

@Component({
  selector: 'app-reports',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule
  ],
 templateUrl: './report.html',
styleUrls: ['./report.css']
})
export class Reports implements OnInit {

  reports: AdminReport[] = [];

  filteredReports: AdminReport[] = [];

  selectedReport: AdminReport | null = null;

  loading = false;

  saving = false;

  errorMessage = '';

  successMessage = '';

  searchTerm = '';

  selectedAcademicYear = '';

  showAddForm = false;

  showEditForm = false;

  showViewReport = false;

  newReport: ReportRequest = {
    examName: '',
    academicYear: '',
    totalMarks: 0,
    obtainedMarks: 0,
    grade: '',
    remarks: '',
    studentId: 0
  };

  editingReport: ReportRequest = {
    examName: '',
    academicYear: '',
    totalMarks: 0,
    obtainedMarks: 0,
    grade: '',
    remarks: '',
    studentId: 0
  };

  constructor(
    private adminService: AdminService,
    private cdr: ChangeDetectorRef,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadReports();
  }

  // ==================== LOAD REPORTS ====================

  loadReports(): void {

    this.loading = true;

    this.errorMessage = '';

    this.successMessage = '';

    this.showAddForm = false;
    this.showEditForm = false;
    this.showViewReport = false;

    this.adminService.getAllReports().subscribe({

      next: (response) => {

        this.reports = response || [];

        this.applyFilters();

        this.loading = false;

        this.cdr.detectChanges();
      },

      error: (error) => {

        console.error('Failed to load reports:', error);

        this.reports = [];

        this.filteredReports = [];

        this.errorMessage =
          error?.error?.message ||
          'Unable to load reports. Please try again.';

        this.loading = false;

        this.cdr.detectChanges();
      }
    });
  }

  // ==================== FILTER REPORTS ====================

  applyFilters(): void {

    const search = this.searchTerm.trim().toLowerCase();

    this.filteredReports = this.reports.filter(report => {

      const matchesSearch =
        !search ||
        report.examName.toLowerCase().includes(search) ||
        report.studentName.toLowerCase().includes(search) ||
        report.grade.toLowerCase().includes(search);

      const matchesAcademicYear =
        !this.selectedAcademicYear ||
        report.academicYear === this.selectedAcademicYear;

      return matchesSearch && matchesAcademicYear;
    });
  }

  // ==================== GET ACADEMIC YEARS ====================

  getAcademicYears(): string[] {

    return [
      ...new Set(
        this.reports.map(report => report.academicYear)
      )
    ];
  }

  // ==================== OPEN ADD FORM ====================

  openAddForm(): void {

    this.resetForm();

    this.showAddForm = true;

    this.showEditForm = false;

    this.showViewReport = false;

    this.clearMessages();
  }

  // ==================== CREATE REPORT ====================

  createReport(): void {

    if (this.saving) {
      return;
    }

    this.clearMessages();

    if (!this.isValidReport(this.newReport)) {
      return;
    }

    this.saving = true;

    this.adminService.createReport(this.newReport).subscribe({

      next: () => {

        this.saving = false;

        this.showAddForm = false;

        this.successMessage =
          'Report created successfully.';

        this.resetForm();

        this.loadReports();

        this.cdr.detectChanges();
      },

      error: (error) => {

        console.error('Failed to create report:', error);

        this.saving = false;

        this.errorMessage =
          error?.error?.message ||
          'Unable to create report. Please try again.';

        this.cdr.detectChanges();
      }
    });
  }

  // ==================== VIEW REPORT ====================

  viewReport(report: AdminReport): void {

    this.selectedReport = report;

    this.showViewReport = true;

    this.showAddForm = false;

    this.showEditForm = false;

    this.clearMessages();
  }

  // ==================== OPEN EDIT FORM ====================

  editReport(report: AdminReport): void {

    this.selectedReport = report;

    this.editingReport = {

      examName: report.examName,

      academicYear: report.academicYear,

      totalMarks: report.totalMarks,

      obtainedMarks: report.obtainedMarks,

      grade: report.grade,

      remarks: report.remarks,

      studentId: report.studentId
    };

    this.showEditForm = true;

    this.showAddForm = false;

    this.showViewReport = false;

    this.clearMessages();
  }

  // ==================== UPDATE REPORT ====================

  updateReport(): void {

    if (this.saving || !this.selectedReport) {
      return;
    }

    this.clearMessages();

    if (!this.isValidReport(this.editingReport)) {
      return;
    }

    this.saving = true;

    const reportId = this.selectedReport.id;

    this.adminService.updateReport(
      reportId,
      this.editingReport
    ).subscribe({

      next: () => {

        this.saving = false;

        this.showEditForm = false;

        this.successMessage =
          'Report updated successfully.';

        this.loadReports();

        this.cdr.detectChanges();
      },

      error: (error) => {

        console.error('Failed to update report:', error);

        this.saving = false;

        this.errorMessage =
          error?.error?.message ||
          'Unable to update report. Please try again.';

        this.cdr.detectChanges();
      }
    });
  }

  // ==================== DELETE REPORT ====================

  deleteReport(report: AdminReport): void {

    const confirmed = confirm(
      `Are you sure you want to delete the report for ${report.studentName}?`
    );

    if (!confirmed) {
      return;
    }

    this.clearMessages();

    this.adminService.deleteReport(report.id).subscribe({

      next: () => {

        this.successMessage =
          'Report deleted successfully.';

        this.loadReports();

        this.cdr.detectChanges();
      },

      error: (error) => {

        console.error('Failed to delete report:', error);

        this.errorMessage =
          error?.error?.message ||
          'Unable to delete report. Please try again.';

        this.cdr.detectChanges();
      }
    });
  }

  // ==================== FORM VALIDATION ====================

  private isValidReport(request: ReportRequest): boolean {

    if (
      !request.examName.trim() ||
      !request.academicYear.trim() ||
      !request.grade.trim() ||
      request.studentId <= 0
    ) {

      this.errorMessage =
        'Please fill in all required fields.';

      return false;
    }

    if (
      request.totalMarks <= 0 ||
      request.obtainedMarks < 0 ||
      request.obtainedMarks > request.totalMarks
    ) {

      this.errorMessage =
        'Obtained marks must be between 0 and total marks.';

      return false;
    }

    return true;
  }

  // ==================== RESET FORM ====================

  private resetForm(): void {

    this.newReport = {

      examName: '',

      academicYear: '',

      totalMarks: 0,

      obtainedMarks: 0,

      grade: '',

      remarks: '',

      studentId: 0
    };

    this.editingReport = {

      examName: '',

      academicYear: '',

      totalMarks: 0,

      obtainedMarks: 0,

      grade: '',

      remarks: '',

      studentId: 0
    };
  }

  // ==================== CLOSE FORMS ====================

  closeForms(): void {

    this.showAddForm = false;

    this.showEditForm = false;

    this.showViewReport = false;

    this.selectedReport = null;

    this.clearMessages();
  }

  // ==================== CLEAR MESSAGES ====================

  private clearMessages(): void {

    this.errorMessage = '';

    this.successMessage = '';
  }

  // ==================== DASHBOARD ====================

  goToDashboard(): void {

    this.router.navigate(['/admin/dashboard']);
  }
}
