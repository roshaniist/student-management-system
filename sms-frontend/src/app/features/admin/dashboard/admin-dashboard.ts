
import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';

import { AuthService } from '../../../core/services/auth.service';

import {
  AdminService,
  AdminDashboardSummary,
  AdminStudentSummary,
  AdminLeaveSummary,
  ParentProfile,
  ParentChild,
  AdminReport,
  StudentProfile,
  StudentClassRoom,
  StudentAttendance,
  StudentLeave,
  StudentLeaveRequest,
  TeacherProfile,
  TeacherClassRoom,
  TeacherStudent,
  TeacherAttendance,
  TeacherReport,
  TeacherLeave
} from '../../../core/services/admin.service';

type UserRole = 'ADMIN' | 'PARENT' | 'STUDENT' | 'TEACHER';

type ParentSection = 'dashboard' | 'profile' | 'children' | 'reports';

type StudentSection =
  | 'dashboard'
  | 'profile'
  | 'classroom'
  | 'attendance'
  | 'reports'
  | 'apply-leave'
  | 'leave-status';

type TeacherSection =
  | 'dashboard'
  | 'profile'
  | 'classrooms'
  | 'students'
  | 'attendance'
  | 'leaves'
  | 'reports';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './admin-dashboard.html',
  styleUrl: './admin-dashboard.css'
})
export class AdminDashboard implements OnInit {

  private readonly RECENT_ACTIVITY_LIMIT = 5;

  // ==================== LOGGED-IN USER DETAILS ====================

  userName = 'User';
  userInitial = 'U';
  userRole: UserRole | null = null;

  activeSection: ParentSection | StudentSection | TeacherSection = 'dashboard';

  get roleLabel(): string {
    return this.userRole || 'USER';
  }

  get adminName(): string {
    return this.userName;
  }

  get adminInitial(): string {
    return this.userInitial;
  }

  // ==================== ADMIN DASHBOARD DATA ====================

  dashboardSummary: AdminDashboardSummary | null = null;

  totalStudents = 0;
  activeStudents = 0;
  inactiveStudents = 0;

  totalLeaveRequests = 0;
  pendingLeaves = 0;
  approvedLeaves = 0;
  rejectedLeaves = 0;

  recentActivities: AdminLeaveSummary[] = [];

  loading = false;
  errorMessage = '';

  studentsLoading = false;
  studentsErrorMessage = '';

  leavesLoading = false;
  leavesErrorMessage = '';

  // ==================== PARENT DASHBOARD DATA ====================

  parentProfile: ParentProfile | null = null;

  children: ParentChild[] = [];

  selectedChild: ParentChild | null = null;

  childProfile: ParentChild | null = null;

  childReports: AdminReport[] = [];

  parentLoading = false;
  parentErrorMessage = '';

  childrenLoading = false;
  childrenErrorMessage = '';

  childrenLoaded = false;

  childProfileLoading = false;
  childReportsLoading = false;

  parentDataError = '';
  childReportsError = '';

  // ==================== STUDENT DASHBOARD DATA ====================

  studentProfile: StudentProfile | null = null;

  studentClassRoom: StudentClassRoom | null = null;

  studentAttendance: StudentAttendance[] = [];

  studentReports: AdminReport[] = [];

  studentLeaves: StudentLeave[] = [];

  studentProfileLoading = false;
  studentClassRoomLoading = false;
  studentAttendanceLoading = false;
  studentReportsLoading = false;
  studentLeavesLoading = false;

  studentProfileError = '';
  studentClassRoomError = '';
  studentAttendanceError = '';
  studentReportsError = '';
  studentLeavesError = '';

  // ==================== STUDENT LEAVE APPLICATION ====================

  leaveForm: StudentLeaveRequest = {
    leaveType: '',
    reason: '',
    startDate: '',
    endDate: ''
  };

  leaveSubmitting = false;
  leaveSubmitMessage = '';
  leaveSubmitError = '';

  // ==================== TEACHER DASHBOARD DATA ====================

  teacherProfile: TeacherProfile | null = null;

  teacherClassRooms: TeacherClassRoom[] = [];

  teacherStudents: TeacherStudent[] = [];

  teacherAttendance: TeacherAttendance[] = [];

  teacherReports: TeacherReport[] = [];

  teacherLeaves: TeacherLeave[] = [];

  teacherPendingLeaves: TeacherLeave[] = [];

  selectedTeacherClassRoom: TeacherClassRoom | null = null;

  teacherProfileLoading = false;
  teacherClassRoomsLoading = false;
  teacherStudentsLoading = false;
  teacherAttendanceLoading = false;
  teacherReportsLoading = false;
  teacherLeavesLoading = false;

  teacherProfileError = '';
  teacherClassRoomsError = '';
  teacherStudentsError = '';
  teacherAttendanceError = '';
  teacherReportsError = '';
  teacherLeavesError = '';

  teacherActionMessage = '';
  teacherActionError = '';

  // ==================== TEACHER TEMPLATE GETTERS ====================

  get teacherLoading(): boolean {
    return (
      this.teacherProfileLoading ||
      this.teacherClassRoomsLoading ||
      this.teacherAttendanceLoading ||
      this.teacherReportsLoading ||
      this.teacherLeavesLoading
    );
  }

  get teacherErrorMessage(): string {
    return (
      this.teacherProfileError ||
      this.teacherClassRoomsError ||
      this.teacherAttendanceError ||
      this.teacherReportsError ||
      this.teacherLeavesError
    );
  }

  get teacherApprovedLeaves(): TeacherLeave[] {
    return this.teacherLeaves.filter(
      leave => leave.status === 'APPROVED'
    );
  }

  get teacherRejectedLeaves(): TeacherLeave[] {
    return this.teacherLeaves.filter(
      leave => leave.status === 'REJECTED'
    );
  }

  // ==================== CONSTRUCTOR ====================

  constructor(
    private authService: AuthService,
    private adminService: AdminService,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  // ==================== INITIALIZATION ====================

  ngOnInit(): void {

    if (!this.loadLoggedInUser()) {
      return;
    }

    switch (this.userRole) {

      case 'ADMIN':
        this.loadAdminDashboard();
        break;

      case 'PARENT':
        this.loadParentChildren();
        break;

      case 'STUDENT':
        this.loadStudentDashboard();
        break;

      case 'TEACHER':
        this.loadTeacherDashboard();
        break;
    }
  }

  // ==================== LOAD LOGGED-IN USER ====================

  loadLoggedInUser(): boolean {

    const user = this.authService.getUser();

    if (!user) {
      this.authService.removeToken();
      this.router.navigate(['/login']);
      return false;
    }

    const validRoles: UserRole[] = [
      'ADMIN',
      'PARENT',
      'STUDENT',
      'TEACHER'
    ];

    if (!validRoles.includes(user.role as UserRole)) {
      this.authService.removeToken();
      this.router.navigate(['/login']);
      return false;
    }

    this.userName = user.fullName || 'User';
    this.userInitial = this.userName.charAt(0).toUpperCase();
    this.userRole = user.role as UserRole;

    this.cdr.markForCheck();

    return true;
  }

  // ==================== PARENT MENU NAVIGATION ====================

  showSection(section: ParentSection): void {

    this.activeSection = section;

    switch (section) {

      case 'dashboard':
        break;

      case 'profile':
        this.loadParentProfile();
        break;

      case 'children':
        if (!this.childrenLoaded) {
          this.loadParentChildren();
        }
        break;

      case 'reports':
        if (!this.childrenLoaded) {
          this.loadParentChildren(true);
        } else {
          this.loadReportsForSelectedChild();
        }
        break;
    }

    this.cdr.detectChanges();
  }

  // ==================== ADMIN DASHBOARD ====================

  loadAdminDashboard(): void {

    this.loadDashboardSummary();
    this.loadStudentsOverview();
    this.loadLeaveRequestsOverview();
  }

  loadDashboardSummary(): void {

    this.loading = true;
    this.errorMessage = '';

    this.adminService.getDashboardSummary().subscribe({

      next: (response: AdminDashboardSummary) => {

        this.dashboardSummary = response;
        this.loading = false;

        this.cdr.detectChanges();
      },

      error: (error) => {

        console.error('Dashboard API Error:', error);

        this.errorMessage = 'Unable to load dashboard data.';
        this.loading = false;

        this.cdr.detectChanges();
      }

    });

  }

  loadStudentsOverview(): void {

    this.studentsLoading = true;
    this.studentsErrorMessage = '';

    this.adminService.getAllStudents().subscribe({

      next: (students: AdminStudentSummary[]) => {

        this.totalStudents = students.length;

        this.activeStudents = students.filter(
          student => student.active === true
        ).length;

        this.inactiveStudents = students.filter(
          student => student.active === false
        ).length;

        this.studentsLoading = false;

        this.cdr.detectChanges();
      },

      error: (error) => {

        console.error('Students API Error:', error);

        this.studentsErrorMessage =
          'Unable to load student statistics.';

        this.studentsLoading = false;

        this.cdr.detectChanges();
      }

    });

  }

  loadLeaveRequestsOverview(): void {

    this.leavesLoading = true;
    this.leavesErrorMessage = '';

    this.adminService.getAllLeaveRequests().subscribe({

      next: (leaves: AdminLeaveSummary[]) => {

        this.totalLeaveRequests = leaves.length;

        this.pendingLeaves = leaves.filter(
          leave => leave.status === 'PENDING'
        ).length;

        this.approvedLeaves = leaves.filter(
          leave => leave.status === 'APPROVED'
        ).length;

        this.rejectedLeaves = leaves.filter(
          leave => leave.status === 'REJECTED'
        ).length;

        this.recentActivities = [...leaves]
          .filter(leave => leave.actionDate)
          .sort((a, b) => {
            return new Date(b.actionDate!).getTime() -
                   new Date(a.actionDate!).getTime();
          })
          .slice(0, this.RECENT_ACTIVITY_LIMIT);

        this.leavesLoading = false;

        this.cdr.detectChanges();
      },

      error: (error) => {

        console.error('Leave Requests API Error:', error);

        this.leavesErrorMessage =
          'Unable to load leave request statistics.';

        this.leavesLoading = false;

        this.cdr.detectChanges();
      }

    });

  }

  // ==================== PARENT PROFILE ====================

  loadParentProfile(): void {

    this.parentLoading = true;
    this.parentErrorMessage = '';

    this.adminService.getMyParentProfile().subscribe({

      next: (response: ParentProfile) => {

        this.parentProfile = response;
        this.parentLoading = false;

        this.cdr.detectChanges();
      },

      error: (error) => {

        console.error('Parent Profile API Error:', error);

        this.parentErrorMessage =
          'Unable to load parent profile.';

        this.parentLoading = false;

        this.cdr.detectChanges();
      }

    });

  }

  // ==================== PARENT CHILDREN ====================

  loadParentChildren(loadReportsAfterLoading = false): void {

    if (this.childrenLoading) {
      return;
    }

    if (this.childrenLoaded) {

      if (loadReportsAfterLoading) {
        this.loadReportsForSelectedChild();
      }

      return;
    }

    this.childrenLoading = true;
    this.childrenErrorMessage = '';

    this.adminService.getMyChildren().subscribe({

      next: (response: ParentChild[]) => {

        this.children = response;

        this.childrenLoading = false;
        this.childrenLoaded = true;

        if (
          this.children.length > 0 &&
          !this.selectedChild
        ) {
          this.selectedChild = this.children[0];
        }

        if (loadReportsAfterLoading) {
          this.loadReportsForSelectedChild();
        }

        this.cdr.detectChanges();
      },

      error: (error) => {

        console.error('Parent Children API Error:', error);

        this.childrenErrorMessage =
          'Unable to load children information.';

        this.childrenLoading = false;

        this.cdr.detectChanges();
      }

    });

  }

  // ==================== SELECT CHILD ====================

  selectChild(child: ParentChild): void {

    this.selectedChild = child;

    this.childProfile = null;
    this.parentDataError = '';

    this.loadChildProfile(child.id);
  }

  // ==================== CHILD PROFILE ====================

  loadChildProfile(studentId: number): void {

    this.childProfileLoading = true;
    this.parentDataError = '';

    this.adminService.getMyChildProfile(studentId).subscribe({

      next: (response: ParentChild) => {

        this.childProfile = response;
        this.childProfileLoading = false;

        this.cdr.detectChanges();
      },

      error: (error) => {

        console.error('Child Profile API Error:', error);

        this.parentDataError =
          'Unable to load child profile.';

        this.childProfileLoading = false;

        this.cdr.detectChanges();
      }

    });

  }

  // ==================== CHILD ACADEMIC REPORTS ====================

  loadReportsForSelectedChild(): void {

    if (!this.selectedChild) {
      this.childReports = [];
      this.childReportsError =
        'No child is linked to your account.';
      return;
    }

    this.loadChildReports(this.selectedChild.id);
  }

  loadChildReports(studentId: number): void {

    this.childReportsLoading = true;
    this.childReportsError = '';

    this.adminService.getMyChildReports(studentId).subscribe({

      next: (response: AdminReport[]) => {

        this.childReports = response;
        this.childReportsLoading = false;

        this.cdr.detectChanges();
      },

      error: (error) => {

        console.error('Child Reports API Error:', error);

        this.childReportsError =
          'Unable to load child academic reports.';

        this.childReportsLoading = false;

        this.cdr.detectChanges();
      }

    });

  }

  // ==================== STUDENT DASHBOARD ====================

  loadStudentDashboard(): void {

    this.loadStudentProfile();
    this.loadStudentClassRoom();
    this.loadStudentAttendance();
    this.loadStudentReports();
    this.loadStudentLeaves();
  }

  // ==================== STUDENT MENU NAVIGATION ====================

  showStudentSection(section: StudentSection): void {

    this.activeSection = section;

    switch (section) {

      case 'dashboard':
        break;

      case 'profile':
        if (!this.studentProfile) {
          this.loadStudentProfile();
        }
        break;

      case 'classroom':
        if (!this.studentClassRoom) {
          this.loadStudentClassRoom();
        }
        break;

      case 'attendance':
        this.loadStudentAttendance();
        break;

      case 'reports':
        this.loadStudentReports();
        break;

      case 'apply-leave':
        this.leaveSubmitMessage = '';
        this.leaveSubmitError = '';
        break;

      case 'leave-status':
        this.loadStudentLeaves();
        break;
    }

    this.cdr.detectChanges();
  }

  // ==================== STUDENT PROFILE ====================

  loadStudentProfile(): void {

    this.studentProfileLoading = true;
    this.studentProfileError = '';

    this.adminService.getMyStudentProfile().subscribe({

      next: (response: StudentProfile) => {

        this.studentProfile = response;
        this.studentProfileLoading = false;

        this.cdr.detectChanges();
      },

      error: (error) => {

        console.error('Student Profile API Error:', error);

        this.studentProfileError =
          'Unable to load student profile.';

        this.studentProfileLoading = false;

        this.cdr.detectChanges();
      }

    });

  }

  // ==================== STUDENT CLASSROOM ====================

  loadStudentClassRoom(): void {

    this.studentClassRoomLoading = true;
    this.studentClassRoomError = '';

    this.adminService.getMyClassRoom().subscribe({

      next: (response: StudentClassRoom) => {

        this.studentClassRoom = response;
        this.studentClassRoomLoading = false;

        this.cdr.detectChanges();
      },

      error: (error) => {

        console.error('Student Classroom API Error:', error);

        this.studentClassRoomError =
          'Unable to load classroom information.';

        this.studentClassRoomLoading = false;

        this.cdr.detectChanges();
      }

    });

  }

  // ==================== STUDENT ATTENDANCE ====================

  loadStudentAttendance(): void {

    this.studentAttendanceLoading = true;
    this.studentAttendanceError = '';

    this.adminService.getMyAttendance().subscribe({

      next: (response: StudentAttendance[]) => {

        this.studentAttendance = response;
        this.studentAttendanceLoading = false;

        this.cdr.detectChanges();
      },

      error: (error) => {

        console.error('Student Attendance API Error:', error);

        this.studentAttendanceError =
          'Unable to load attendance records.';

        this.studentAttendanceLoading = false;

        this.cdr.detectChanges();
      }

    });

  }

  // ==================== STUDENT REPORTS ====================

  loadStudentReports(): void {

    this.studentReportsLoading = true;
    this.studentReportsError = '';

    this.adminService.getMyReports().subscribe({

      next: (response: AdminReport[]) => {

        this.studentReports = response;
        this.studentReportsLoading = false;

        this.cdr.detectChanges();
      },

      error: (error) => {

        console.error('Student Reports API Error:', error);

        this.studentReportsError =
          'Unable to load academic reports.';

        this.studentReportsLoading = false;

        this.cdr.detectChanges();
      }

    });

  }

  // ==================== STUDENT LEAVE HISTORY ====================

  loadStudentLeaves(): void {

    this.studentLeavesLoading = true;
    this.studentLeavesError = '';

    this.adminService.getMyLeaves().subscribe({

      next: (response: StudentLeave[]) => {

        this.studentLeaves = response;
        this.studentLeavesLoading = false;

        this.cdr.detectChanges();
      },

      error: (error) => {

        console.error('Student Leaves API Error:', error);

        this.studentLeavesError =
          'Unable to load leave history.';

        this.studentLeavesLoading = false;

        this.cdr.detectChanges();
      }

    });

  }

  // ==================== APPLY FOR LEAVE ====================

  applyForLeave(): void {

    this.leaveSubmitMessage = '';
    this.leaveSubmitError = '';

    if (
      !this.leaveForm.leaveType.trim() ||
      !this.leaveForm.reason.trim() ||
      !this.leaveForm.startDate ||
      !this.leaveForm.endDate
    ) {
      this.leaveSubmitError =
        'Please fill in all leave application fields.';
      return;
    }

    if (this.leaveForm.endDate < this.leaveForm.startDate) {
      this.leaveSubmitError =
        'End date cannot be before start date.';
      return;
    }

    const request: StudentLeaveRequest = {
      leaveType: this.leaveForm.leaveType.trim(),
      reason: this.leaveForm.reason.trim(),
      startDate: this.leaveForm.startDate,
      endDate: this.leaveForm.endDate
    };

    this.leaveSubmitting = true;

    this.adminService.applyForLeave(request).subscribe({

      next: (response: StudentLeave) => {

        this.studentLeaves = [
          response,
          ...this.studentLeaves
        ];

        this.leaveForm = {
          leaveType: '',
          reason: '',
          startDate: '',
          endDate: ''
        };

        this.leaveSubmitting = false;

        this.leaveSubmitMessage =
          'Leave application submitted successfully.';

        this.cdr.detectChanges();
      },

      error: (error) => {

        console.error('Apply Leave API Error:', error);

        this.leaveSubmitting = false;

        this.leaveSubmitError =
          error.error?.message ||
          'Unable to submit leave application. Please try again.';

        this.cdr.detectChanges();
      }

    });

  }

  // ==================== STUDENT ATTENDANCE COUNTS ====================

  get presentAttendanceCount(): number {
    return this.studentAttendance.filter(
      attendance => attendance.status === 'PRESENT'
    ).length;
  }

  get absentAttendanceCount(): number {
    return this.studentAttendance.filter(
      attendance => attendance.status === 'ABSENT'
    ).length;
  }

  // ==========================================================
  //                    TEACHER DASHBOARD
  // ==========================================================

  // ==================== TEACHER MENU NAVIGATION ====================

  showTeacherSection(section: TeacherSection): void {

    this.activeSection = section;

    this.teacherActionMessage = '';
    this.teacherActionError = '';

    switch (section) {

      case 'dashboard':
        this.loadTeacherDashboard();
        break;

      case 'profile':
        this.loadTeacherProfile();
        break;

      case 'classrooms':
        this.loadTeacherClassRooms();
        break;

      case 'students':
        this.loadTeacherClassRooms();
        break;

      case 'attendance':
        this.loadTeacherAttendance();
        break;

      case 'leaves':
        this.loadTeacherLeaves();
        break;

      case 'reports':
        this.loadTeacherReports();
        break;
    }

    this.cdr.detectChanges();
  }

  // ==================== TEACHER DASHBOARD OVERVIEW ====================

  loadTeacherDashboard(): void {

    this.loadTeacherProfile();
    this.loadTeacherClassRooms();
    this.loadTeacherAttendance();
    this.loadTeacherLeaves();
    this.loadTeacherReports();
  }

  // ==================== TEACHER PROFILE ====================

  loadTeacherProfile(): void {

    this.teacherProfileLoading = true;
    this.teacherProfileError = '';

    this.adminService.getMyTeacherProfile().subscribe({

      next: (response: TeacherProfile) => {

        this.teacherProfile = response;
        this.teacherProfileLoading = false;

        this.cdr.detectChanges();
      },

      error: (error) => {

        console.error('Teacher Profile API Error:', error);

        this.teacherProfileError =
          'Unable to load teacher profile.';

        this.teacherProfileLoading = false;

        this.cdr.detectChanges();
      }

    });

  }

  // ==================== TEACHER CLASSROOMS ====================

  loadTeacherClassRooms(): void {

    this.teacherClassRoomsLoading = true;
    this.teacherClassRoomsError = '';

    this.adminService.getMyTeacherClassRooms().subscribe({

      next: (response: TeacherClassRoom[]) => {

        this.teacherClassRooms = response;

        this.teacherClassRoomsLoading = false;

        if (
          this.teacherClassRooms.length > 0 &&
          !this.selectedTeacherClassRoom
        ) {
          this.selectedTeacherClassRoom =
            this.teacherClassRooms[0];
        }

        this.cdr.detectChanges();
      },

      error: (error) => {

        console.error('Teacher Classrooms API Error:', error);

        this.teacherClassRoomsError =
          'Unable to load assigned classrooms.';

        this.teacherClassRoomsLoading = false;

        this.cdr.detectChanges();
      }

    });

  }

  // ==================== TEACHER STUDENTS ====================

  loadTeacherStudents(classRoomId: number): void {

    this.teacherStudentsLoading = true;
    this.teacherStudentsError = '';

    this.adminService.getTeacherClassRoomStudents(classRoomId).subscribe({

      next: (response: TeacherStudent[]) => {

        this.teacherStudents = response;

        this.teacherStudentsLoading = false;

        this.cdr.detectChanges();
      },

      error: (error) => {

        console.error('Teacher Students API Error:', error);

        this.teacherStudentsError =
          'Unable to load students for this classroom.';

        this.teacherStudentsLoading = false;

        this.cdr.detectChanges();
      }

    });

  }

  // ==================== SELECT TEACHER CLASSROOM ====================

  selectTeacherClassRoom(classRoom: TeacherClassRoom): void {

    this.selectedTeacherClassRoom = classRoom;

    this.teacherStudents = [];

    this.loadTeacherStudents(classRoom.id);
  }

  // ==================== CLASSROOM SELECT CHANGE EVENT ====================

  onTeacherClassRoomChange(event: Event): void {

    const selectElement = event.target as HTMLSelectElement;

    const classRoomId = Number(selectElement.value);

    if (!classRoomId) {
      this.selectedTeacherClassRoom = null;
      this.teacherStudents = [];
      this.teacherStudentsError = '';
      this.teacherStudentsLoading = false;
      return;
    }

    const selectedClassRoom = this.teacherClassRooms.find(
      classRoom => classRoom.id === classRoomId
    );

    if (selectedClassRoom) {
      this.selectTeacherClassRoom(selectedClassRoom);
    }

  }

  // ==================== TEACHER ATTENDANCE ====================

  loadTeacherAttendance(): void {

    this.teacherAttendanceLoading = true;
    this.teacherAttendanceError = '';

    this.adminService.getTeacherAttendance().subscribe({

      next: (response: TeacherAttendance[]) => {

        this.teacherAttendance = response;

        this.teacherAttendanceLoading = false;

        this.cdr.detectChanges();
      },

      error: (error) => {

        console.error('Teacher Attendance API Error:', error);

        this.teacherAttendanceError =
          'Unable to load teacher attendance records.';

        this.teacherAttendanceLoading = false;

        this.cdr.detectChanges();
      }

    });

  }

  // ==================== TEACHER REPORTS ====================

  loadTeacherReports(): void {

    this.teacherReportsLoading = true;
    this.teacherReportsError = '';

    this.adminService.getTeacherReports().subscribe({

      next: (response: TeacherReport[]) => {

        this.teacherReports = response;

        this.teacherReportsLoading = false;

        this.cdr.detectChanges();
      },

      error: (error) => {

        console.error('Teacher Reports API Error:', error);

        this.teacherReportsError =
          'Unable to load teacher reports.';

        this.teacherReportsLoading = false;

        this.cdr.detectChanges();
      }

    });

  }

  // ==================== TEACHER LEAVE REQUESTS ====================

  loadTeacherLeaves(): void {

    this.teacherLeavesLoading = true;
    this.teacherLeavesError = '';

    this.adminService.getTeacherLeaves().subscribe({

      next: (response: TeacherLeave[]) => {

        this.teacherLeaves = response;

        this.teacherPendingLeaves = response.filter(
          leave => leave.status === 'PENDING'
        );

        this.teacherLeavesLoading = false;

        this.cdr.detectChanges();
      },

      error: (error) => {

        console.error('Teacher Leaves API Error:', error);

        this.teacherLeavesError =
          'Unable to load teacher leave requests.';

        this.teacherLeavesLoading = false;

        this.cdr.detectChanges();
      }

    });

  }

  // ==================== APPROVE TEACHER LEAVE ====================

  approveTeacherLeave(leaveId: number): void {

    this.teacherActionMessage = '';
    this.teacherActionError = '';

    this.adminService.approveTeacherLeave(leaveId).subscribe({

      next: () => {

        this.teacherActionMessage =
          'Leave request approved successfully.';

        this.loadTeacherLeaves();

        this.cdr.detectChanges();
      },

      error: (error) => {

        console.error('Approve Leave API Error:', error);

        this.teacherActionError =
          error.error?.message ||
          'Unable to approve leave request.';

        this.cdr.detectChanges();
      }

    });

  }

  // ==================== REJECT TEACHER LEAVE ====================

  rejectTeacherLeave(
    leaveId: number,
    rejectionReason: string
  ): void {

    this.teacherActionMessage = '';
    this.teacherActionError = '';

    const reason = rejectionReason.trim();

    if (!reason) {
      this.teacherActionError =
        'Rejection reason is required.';
      return;
    }

    const user = this.authService.getUser();

    if (!user?.userId) {
      this.teacherActionError =
        'Unable to identify the logged-in user.';
      return;
    }

    this.adminService.rejectTeacherLeave(
      leaveId,
      user.userId,
      reason
    ).subscribe({

      next: () => {

        this.teacherActionMessage =
          'Leave request rejected successfully.';

        this.loadTeacherLeaves();

        this.cdr.detectChanges();
      },

      error: (error) => {

        console.error('Reject Leave API Error:', error);

        this.teacherActionError =
          error.error?.message ||
          'Unable to reject leave request.';

        this.cdr.detectChanges();
      }

    });

  }

  // ==================== TEACHER ATTENDANCE COUNTS ====================

  get teacherPresentCount(): number {
    return this.teacherAttendance.filter(
      attendance => attendance.status === 'PRESENT'
    ).length;
  }

  get teacherAbsentCount(): number {
    return this.teacherAttendance.filter(
      attendance => attendance.status === 'ABSENT'
    ).length;
  }

  // ==================== TEACHER LEAVE COUNTS ====================

  get teacherApprovedLeavesCount(): number {
    return this.teacherApprovedLeaves.length;
  }

  get teacherRejectedLeavesCount(): number {
    return this.teacherRejectedLeaves.length;
  }

  get teacherPendingLeavesCount(): number {
    return this.teacherPendingLeaves.length;
  }

  // ==================== LOGOUT ====================

  logout(): void {

    this.authService.removeToken();

    this.router.navigate(['/login']);
  }

}
