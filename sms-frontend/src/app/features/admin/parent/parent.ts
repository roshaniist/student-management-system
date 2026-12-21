
import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import {
  AdminService,
  AdminParent,
  CreateUserRequest,
  ParentRequest
} from '../../../core/services/admin.service';

@Component({
  selector: 'app-parents',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './parent.html',
  styleUrl: './parent.css'
})
export class Parents implements OnInit {

  parents: AdminParent[] = [];

  loading = false;
  saving = false;

  errorMessage = '';
  successMessage = '';

  showForm = false;
  showDetails = false;
  isEditMode = false;

  selectedParent: AdminParent | null = null;

  parentForm: ParentRequest = {
    occupation: '',
    alternatePhoneNumber: '',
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
    this.loadParents();
  }

  // ==================== LOAD PARENTS ====================

  loadParents(): void {
    this.loading = true;
    this.errorMessage = '';

    this.adminService.getAllParents().subscribe({
      next: (response) => {
        this.parents = response;
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: (error) => {
        this.errorMessage =
          error.error?.message || 'Unable to load parents.';
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  // ==================== CREATE PARENT ====================

  openCreateForm(): void {
    this.resetForm();
    this.isEditMode = false;
    this.showForm = true;
    this.showDetails = false;
  }

  createParent(): void {
    this.errorMessage = '';
    this.successMessage = '';

    const request: CreateUserRequest = {
      fullName: this.fullName,
      email: this.email,
      password: this.password,
      role: 'PARENT',
      parentDetails: {
        occupation: this.parentForm.occupation,
        alternatePhoneNumber: this.parentForm.alternatePhoneNumber
      }
    };

    this.saving = true;

    this.adminService.createUser(request).subscribe({
      next: () => {
        this.successMessage = 'Parent created successfully.';
        this.saving = false;
        this.showForm = false;
        this.resetForm();
        this.loadParents();
        this.cdr.detectChanges();
      },
      error: (error) => {
        this.errorMessage =
          error.error?.message || 'Unable to create parent.';
        this.saving = false;
        this.cdr.detectChanges();
      }
    });
  }

  // ==================== UPDATE PARENT ====================

  openEditForm(parent: AdminParent): void {
    this.selectedParent = parent;

    this.parentForm = {
      occupation: parent.occupation || '',
      alternatePhoneNumber: parent.alternatePhoneNumber || '',
      userId: parent.userId
    };

    this.isEditMode = true;
    this.showForm = true;
    this.showDetails = false;
  }

  updateParent(): void {
    if (!this.selectedParent) {
      return;
    }

    this.errorMessage = '';
    this.successMessage = '';
    this.saving = true;

    this.adminService.updateParent(
      this.selectedParent.id,
      this.parentForm
    ).subscribe({
      next: () => {
        this.successMessage = 'Parent updated successfully.';
        this.saving = false;
        this.showForm = false;
        this.resetForm();
        this.loadParents();
        this.cdr.detectChanges();
      },
      error: (error) => {
        this.errorMessage =
          error.error?.message || 'Unable to update parent.';
        this.saving = false;
        this.cdr.detectChanges();
      }
    });
  }

  // ==================== VIEW PARENT ====================

  viewParent(parent: AdminParent): void {
    this.selectedParent = parent;
    this.showDetails = true;
    this.showForm = false;
  }

  // ==================== DEACTIVATE PARENT ====================

  deactivateParent(parent: AdminParent): void {
    const confirmed = confirm(
      `Are you sure you want to deactivate ${parent.parentName}?`
    );

    if (!confirmed) {
      return;
    }

    this.errorMessage = '';
    this.successMessage = '';

    this.adminService.deactivateParent(parent.id).subscribe({
      next: () => {
        this.successMessage = 'Parent deactivated successfully.';
        this.loadParents();
        this.cdr.detectChanges();
      },
      error: (error) => {
        this.errorMessage =
          error.error?.message || 'Unable to deactivate parent.';
        this.cdr.detectChanges();
      }
    });
  }

  // ==================== ACTIVATE PARENT ====================

  activateParent(parent: AdminParent): void {
    const confirmed = confirm(
      `Are you sure you want to activate ${parent.parentName}?`
    );

    if (!confirmed) {
      return;
    }

    this.errorMessage = '';
    this.successMessage = '';

    this.adminService.activateParent(parent.id).subscribe({
      next: () => {
        this.successMessage = 'Parent activated successfully.';
        this.loadParents();
        this.cdr.detectChanges();
      },
      error: (error) => {
        this.errorMessage =
          error.error?.message || 'Unable to activate parent.';
        this.cdr.detectChanges();
      }
    });
  }

  // ==================== CLOSE FORMS ====================

  closeForm(): void {
    this.showForm = false;
    this.resetForm();
  }

  closeDetails(): void {
    this.showDetails = false;
    this.selectedParent = null;
  }

  // ==================== RESET FORM ====================

  private resetForm(): void {
    this.parentForm = {
      occupation: '',
      alternatePhoneNumber: '',
      userId: 0
    };

    this.fullName = '';
    this.email = '';
    this.password = '';

    this.selectedParent = null;
  }
}
