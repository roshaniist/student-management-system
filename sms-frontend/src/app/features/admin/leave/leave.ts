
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
  AdminLeaveSummary,
  LeaveStatus
} from '../../../core/services/admin.service';

@Component({
  selector: 'app-leave',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './leave.html',
  styleUrl: './leave.css'
})
export class Leave implements OnInit {

  // Leave records
  leaveRequests: AdminLeaveSummary[] = [];

  // Loading and messages
  isLoading = false;
  isSaving = false;
  errorMessage = '';
  successMessage = '';

  // Selected leave
  selectedLeave: AdminLeaveSummary | null = null;

  // Visibility controls
  isDetailsVisible = false;
  isRejectFormVisible = false;

  // Rejection reason
  rejectionReason = '';

  // Search and filter
  searchTerm = '';
  filterStatus: LeaveStatus | '' = '';

  readonly leaveStatuses: LeaveStatus[] = [
    'PENDING',
    'APPROVED',
    'REJECTED'
  ];

  constructor(
    private adminService: AdminService,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadLeaveRequests();
  }

  // ==================== NAVIGATION ====================

  goToDashboard(): void {
    this.router.navigate(['/admin/dashboard']);
  }

  // ==================== LOAD LEAVE REQUESTS ====================

  loadLeaveRequests(): void {
    this.isLoading = true;
    this.errorMessage = '';

    this.adminService.getAllLeaveRequests().subscribe({
      next: (response) => {
        this.leaveRequests = response || [];
        this.isLoading = false;
        this.cdr.detectChanges();
      },
      error: (error) => {
        console.error('Error loading leave requests:', error);

        this.errorMessage =
          error.error?.message || 'Failed to load leave requests.';

        this.isLoading = false;
        this.cdr.detectChanges();
      }
    });
  }

  // ==================== VIEW LEAVE DETAILS ====================

  viewLeave(leave: AdminLeaveSummary): void {
    this.selectedLeave = leave;
    this.isDetailsVisible = true;
    this.isRejectFormVisible = false;

    this.errorMessage = '';
    this.cdr.detectChanges();
  }

  // ==================== APPROVE LEAVE ====================

  approveLeave(leaveId: number): void {

    const confirmed = window.confirm(
      'Are you sure you want to approve this leave request?'
    );

    if (!confirmed) {
      return;
    }

    this.isSaving = true;
    this.errorMessage = '';
    this.successMessage = '';

    this.adminService.approveLeave(leaveId).subscribe({
      next: () => {
        this.successMessage = 'Leave request approved successfully.';
        this.isSaving = false;

        this.isDetailsVisible = false;
        this.selectedLeave = null;

        this.loadLeaveRequests();
        this.cdr.detectChanges();
      },
      error: (error) => {
        console.error('Error approving leave:', error);

        this.errorMessage =
          error.error?.message || 'Failed to approve leave request.';

        this.isSaving = false;
        this.cdr.detectChanges();
      }
    });
  }

  // ==================== OPEN REJECT FORM ====================

  openRejectForm(leave: AdminLeaveSummary): void {
    this.selectedLeave = leave;
    this.rejectionReason = '';
    this.isDetailsVisible = false;
    this.isRejectFormVisible = true;

    this.errorMessage = '';
    this.successMessage = '';

    this.cdr.detectChanges();
  }

  // ==================== REJECT LEAVE ====================

  confirmReject(): void {

    if (!this.selectedLeave) {
      return;
    }

    const reason = this.rejectionReason.trim();

    if (!reason) {
      this.errorMessage = 'Rejection reason is required.';
      return;
    }

    this.isSaving = true;
    this.errorMessage = '';
    this.successMessage = '';

    this.adminService.rejectLeave(
      this.selectedLeave.id,
      reason
    ).subscribe({
      next: () => {
        this.successMessage = 'Leave request rejected successfully.';
        this.isSaving = false;

        this.isRejectFormVisible = false;
        this.selectedLeave = null;
        this.rejectionReason = '';

        this.loadLeaveRequests();
        this.cdr.detectChanges();
      },
      error: (error) => {
        console.error('Error rejecting leave:', error);

        this.errorMessage =
          error.error?.message || 'Failed to reject leave request.';

        this.isSaving = false;
        this.cdr.detectChanges();
      }
    });
  }

  // ==================== CANCEL REJECTION ====================

  cancelReject(): void {
    this.isRejectFormVisible = false;
    this.selectedLeave = null;
    this.rejectionReason = '';
    this.errorMessage = '';

    this.cdr.detectChanges();
  }

  // ==================== CLOSE DETAILS ====================

  closeDetails(): void {
    this.isDetailsVisible = false;
    this.selectedLeave = null;

    this.cdr.detectChanges();
  }

  // ==================== SEARCH AND FILTER ====================

  get filteredLeaveRequests(): AdminLeaveSummary[] {

    return this.leaveRequests.filter(leave => {

      const matchesSearch =
        !this.searchTerm ||
        leave.studentName
          .toLowerCase()
          .includes(this.searchTerm.toLowerCase());

      const matchesStatus =
        !this.filterStatus ||
        leave.status === this.filterStatus;

      return matchesSearch && matchesStatus;
    });
  }

  // ==================== RESET FILTERS ====================

  resetFilters(): void {
    this.searchTerm = '';
    this.filterStatus = '';
  }

}
