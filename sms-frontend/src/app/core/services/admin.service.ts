
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

// ==================== DASHBOARD INTERFACES ====================

export interface AdminDashboardSummary {
  totalStudents: number;
  totalTeachers: number;
  totalParents: number;
  totalClassRooms: number;
}

// ==================== STUDENT INTERFACES ====================

export interface AdminStudentSummary {
  id: number;
  admissionNumber: string;
  studentName: string;
  dateOfBirth: string;
  parentName: string;
  userId: number;
  parentId: number;
  classRoomId: number;
  className: string;
  section: string;
  academicYear: string;
  active: boolean;
}

export interface UpdateStudentRequest {
  admissionNumber: string;
  dateOfBirth: string;
  userId: number;
  parentId: number;
  classRoomId: number;
}

// ==================== LEAVE INTERFACES ====================

export type LeaveStatus = 'PENDING' | 'APPROVED' | 'REJECTED';

export interface AdminLeaveSummary {
  id: number;
  leaveType: string;
  reason: string;
  startDate: string;
  endDate: string;
  status: LeaveStatus;
  rejectionReason: string | null;
  studentId: number;
  studentName: string;
  approvedByName: string | null;
  actionDate: string | null;
}

// ==================== USER INTERFACES ====================

export interface AdminUser {
  id: number;
  fullName: string;
  email: string;
  role: 'ADMIN' | 'TEACHER' | 'PARENT' | 'STUDENT';
  active: boolean;
}

export interface CreateUserRequest {
  fullName: string;
  email: string;
  password: string;
  role: 'STUDENT' | 'TEACHER' | 'PARENT';

  studentDetails?: {
    admissionNumber: string;
    dateOfBirth: string;
    parentId: number;
    classRoomId: number;
  };

  teacherDetails?: {
    employeeNumber: string;
    qualification: string;
    specialization: string;
    joiningDate: string;
  };

  parentDetails?: {
    occupation: string;
    alternatePhoneNumber: string;
  };
}

// ==================== REPORT INTERFACES ====================

export interface AdminReport {
  id: number;
  examName: string;
  academicYear: string;
  totalMarks: number;
  obtainedMarks: number;
  grade: string;
  remarks: string;
  studentId: number;
  studentName: string;
}

export interface ReportRequest {
  examName: string;
  academicYear: string;
  totalMarks: number;
  obtainedMarks: number;
  grade: string;
  remarks: string;
  studentId: number;
}

// ==================== TEACHER INTERFACES ====================

export interface AdminTeacher {
  id: number;
  employeeNumber: string;
  qualification: string;
  specialization: string;
  joiningDate: string;
  userId: number;
  teacherName: string;
  email: string;
  active: boolean;
}

export interface TeacherRequest {
  employeeNumber: string;
  qualification: string;
  specialization: string;
  joiningDate: string;
  userId: number;
}

export interface TeacherProfile extends AdminTeacher {}

export interface TeacherClassRoom {
  id: number;
  className: string;
  section: string;
  academicYear: string;
  capacity: number;
  active: boolean;
}

export interface TeacherStudent extends AdminStudentSummary {}

export interface TeacherAttendance extends AdminAttendance {}

export interface TeacherReport extends AdminReport {}

export interface TeacherLeave extends AdminLeaveSummary {}

// ==================== PARENT INTERFACES ====================

export interface AdminParent {
  id: number;
  occupation: string;
  alternatePhoneNumber: string;
  userId: number;
  parentName: string;
  email: string;
  active: boolean;
}

export interface ParentRequest {
  occupation: string;
  alternatePhoneNumber: string;
  userId: number;
}

// ==================== LOGGED-IN PARENT INTERFACES ====================

export interface ParentProfile {
  id: number;
  occupation: string;
  alternatePhoneNumber: string;
  userId: number;
  parentName: string;
  email: string;
  active: boolean;
}

export interface ParentChild {
  id: number;
  admissionNumber: string;
  studentName: string;
  dateOfBirth: string;
  parentName: string;
  userId: number;
  parentId: number;
  classRoomId: number;
  className: string;
  section: string;
  academicYear: string;
  active: boolean;
}

// ==================== CLASSROOM INTERFACES ====================

export interface AdminClassRoom {
  id: number;
  className: string;
  section: string;
  academicYear: string;
  capacity: number;
  active: boolean;
}

export interface ClassRoomRequest {
  className: string;
  section: string;
  academicYear: string;
  capacity: number;
}

// ==================== ATTENDANCE INTERFACES ====================

export type AttendanceStatus = 'PRESENT' | 'ABSENT';

export interface AdminAttendance {
  id: number;
  studentId: number;
  studentName: string;
  attendanceDate: string;
  status: AttendanceStatus;
  remarks: string;
}

export interface AttendanceRequest {
  studentId: number;
  attendanceDate: string;
  status: AttendanceStatus;
  remarks: string;
}

// ==================== LOGGED-IN STUDENT INTERFACES ====================

export interface StudentProfile {
  id: number;
  admissionNumber: string;
  studentName: string;
  dateOfBirth: string;
  parentName: string;
  userId: number;
  parentId: number;
  classRoomId: number;
  className: string;
  section: string;
  academicYear: string;
  active: boolean;
}

export interface StudentClassRoom {
  id: number;
  className: string;
  section: string;
  academicYear: string;
  capacity: number;
  active: boolean;
}

export interface StudentAttendance {
  id: number;
  studentId: number;
  studentName: string;
  attendanceDate: string;
  status: AttendanceStatus;
  remarks: string;
}

export interface StudentLeave {
  id: number;
  leaveType: string;
  reason: string;
  startDate: string;
  endDate: string;
  status: LeaveStatus;
  rejectionReason: string | null;
  studentId: number;
  studentName: string;
  approvedByName: string | null;
  actionDate: string | null;
}

export interface StudentLeaveRequest {
  leaveType: string;
  reason: string;
  startDate: string;
  endDate: string;
}

// ==================== ADMIN SERVICE ====================

@Injectable({
  providedIn: 'root'
})
export class AdminService {

  private readonly apiUrl = 'http://localhost:8085/api/admin';
  private readonly parentApiUrl = 'http://localhost:8085/api/parent';
  private readonly studentApiUrl = 'http://localhost:8085/api/student';
  private readonly teacherApiUrl = 'http://localhost:8085/api/teacher';

  constructor(private http: HttpClient) {}

  // ==================== DASHBOARD APIs ====================

  getDashboardSummary(): Observable<AdminDashboardSummary> {
    return this.http.get<AdminDashboardSummary>(
      `${this.apiUrl}/dashboard`
    );
  }

  // ==================== STUDENT APIs ====================

  getAllStudents(): Observable<AdminStudentSummary[]> {
    return this.http.get<AdminStudentSummary[]>(
      `${this.apiUrl}/students`
    );
  }

  getStudentById(studentId: number): Observable<AdminStudentSummary> {
    return this.http.get<AdminStudentSummary>(
      `${this.apiUrl}/students/${studentId}`
    );
  }

  updateStudent(
    studentId: number,
    request: UpdateStudentRequest
  ): Observable<AdminStudentSummary> {
    return this.http.put<AdminStudentSummary>(
      `${this.apiUrl}/students/${studentId}`,
      request
    );
  }

  deactivateStudent(studentId: number): Observable<void> {
    return this.http.patch<void>(
      `${this.apiUrl}/students/${studentId}/deactivate`,
      {}
    );
  }

  // ==================== ADMIN LEAVE APIs ====================

  getAllLeaveRequests(): Observable<AdminLeaveSummary[]> {
    return this.http.get<AdminLeaveSummary[]>(
      `${this.apiUrl}/leaves`
    );
  }

  getLeaveById(leaveId: number): Observable<AdminLeaveSummary> {
    return this.http.get<AdminLeaveSummary>(
      `${this.apiUrl}/leaves/${leaveId}`
    );
  }

  getPendingLeaveRequests(): Observable<AdminLeaveSummary[]> {
    return this.http.get<AdminLeaveSummary[]>(
      `${this.apiUrl}/leaves/pending`
    );
  }

  approveLeave(leaveId: number): Observable<AdminLeaveSummary> {
    return this.http.patch<AdminLeaveSummary>(
      `${this.apiUrl}/leaves/${leaveId}/approve`,
      {}
    );
  }

  rejectLeave(
    leaveId: number,
    reason: string
  ): Observable<AdminLeaveSummary> {
    return this.http.patch<AdminLeaveSummary>(
      `${this.apiUrl}/leaves/${leaveId}/reject?reason=${encodeURIComponent(reason)}`,
      {}
    );
  }

  // ==================== USER APIs ====================

  getAllUsers(): Observable<AdminUser[]> {
    return this.http.get<AdminUser[]>(
      `${this.apiUrl}/users`
    );
  }

  createUser(request: CreateUserRequest): Observable<unknown> {
    return this.http.post<unknown>(
      `${this.apiUrl}/users`,
      request
    );
  }

  activateUser(userId: number): Observable<void> {
    return this.http.patch<void>(
      `${this.apiUrl}/users/${userId}/activate`,
      {}
    );
  }

  deactivateUser(userId: number): Observable<void> {
    return this.http.patch<void>(
      `${this.apiUrl}/users/${userId}/deactivate`,
      {}
    );
  }

  // ==================== ADMIN TEACHER APIs ====================

  getAllTeachers(): Observable<AdminTeacher[]> {
    return this.http.get<AdminTeacher[]>(
      `${this.apiUrl}/teachers`
    );
  }

  getTeacherById(teacherId: number): Observable<AdminTeacher> {
    return this.http.get<AdminTeacher>(
      `${this.apiUrl}/teachers/${teacherId}`
    );
  }

  createTeacher(request: TeacherRequest): Observable<AdminTeacher> {
    return this.http.post<AdminTeacher>(
      `${this.apiUrl}/teachers`,
      request
    );
  }

  updateTeacher(
    teacherId: number,
    request: TeacherRequest
  ): Observable<AdminTeacher> {
    return this.http.put<AdminTeacher>(
      `${this.apiUrl}/teachers/${teacherId}`,
      request
    );
  }

  deactivateTeacher(teacherId: number): Observable<void> {
    return this.http.patch<void>(
      `${this.apiUrl}/teachers/${teacherId}/deactivate`,
      {}
    );
  }

  activateTeacher(teacherId: number): Observable<void> {
    return this.http.patch<void>(
      `${this.apiUrl}/teachers/${teacherId}/activate`,
      {}
    );
  }

  // ==================== ADMIN PARENT APIs ====================

  getAllParents(): Observable<AdminParent[]> {
    return this.http.get<AdminParent[]>(
      `${this.apiUrl}/parents`
    );
  }

  getParentById(parentId: number): Observable<AdminParent> {
    return this.http.get<AdminParent>(
      `${this.apiUrl}/parents/${parentId}`
    );
  }

  updateParent(
    parentId: number,
    request: ParentRequest
  ): Observable<AdminParent> {
    return this.http.put<AdminParent>(
      `${this.apiUrl}/parents/${parentId}`,
      request
    );
  }

  activateParent(parentId: number): Observable<void> {
    return this.http.patch<void>(
      `${this.apiUrl}/parents/${parentId}/activate`,
      {}
    );
  }

  deactivateParent(parentId: number): Observable<void> {
    return this.http.patch<void>(
      `${this.apiUrl}/parents/${parentId}/deactivate`,
      {}
    );
  }

  // ==================== LOGGED-IN PARENT APIs ====================

  getMyParentProfile(): Observable<ParentProfile> {
    return this.http.get<ParentProfile>(
      `${this.parentApiUrl}/me/profile`
    );
  }

  getMyChildren(): Observable<ParentChild[]> {
    return this.http.get<ParentChild[]>(
      `${this.parentApiUrl}/me/children`
    );
  }

  getMyChildProfile(studentId: number): Observable<ParentChild> {
    return this.http.get<ParentChild>(
      `${this.parentApiUrl}/me/children/${studentId}/profile`
    );
  }

  getMyChildReports(studentId: number): Observable<AdminReport[]> {
    return this.http.get<AdminReport[]>(
      `${this.parentApiUrl}/me/children/${studentId}/reports`
    );
  }

  // ==================== CLASSROOM APIs ====================

  getAllClassRooms(): Observable<AdminClassRoom[]> {
    return this.http.get<AdminClassRoom[]>(
      `${this.apiUrl}/classrooms`
    );
  }

  getClassRoomById(classRoomId: number): Observable<AdminClassRoom> {
    return this.http.get<AdminClassRoom>(
      `${this.apiUrl}/classrooms/${classRoomId}`
    );
  }

  createClassRoom(request: ClassRoomRequest): Observable<AdminClassRoom> {
    return this.http.post<AdminClassRoom>(
      `${this.apiUrl}/classrooms`,
      request
    );
  }

  updateClassRoom(
    classRoomId: number,
    request: ClassRoomRequest
  ): Observable<AdminClassRoom> {
    return this.http.put<AdminClassRoom>(
      `${this.apiUrl}/classrooms/${classRoomId}`,
      request
    );
  }

  deactivateClassRoom(classRoomId: number): Observable<void> {
    return this.http.patch<void>(
      `${this.apiUrl}/classrooms/${classRoomId}/deactivate`,
      {}
    );
  }

  // ==================== ADMIN REPORT APIs ====================

  getAllReports(): Observable<AdminReport[]> {
    return this.http.get<AdminReport[]>(
      `${this.apiUrl}/reports`
    );
  }

  getReportById(reportId: number): Observable<AdminReport> {
    return this.http.get<AdminReport>(
      `${this.apiUrl}/reports/${reportId}`
    );
  }

  createReport(request: ReportRequest): Observable<AdminReport> {
    return this.http.post<AdminReport>(
      `${this.apiUrl}/reports`,
      request
    );
  }

  updateReport(
    reportId: number,
    request: ReportRequest
  ): Observable<AdminReport> {
    return this.http.put<AdminReport>(
      `${this.apiUrl}/reports/${reportId}`,
      request
    );
  }

  deleteReport(reportId: number): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}/reports/${reportId}`
    );
  }

  getReportsByStudent(studentId: number): Observable<AdminReport[]> {
    return this.http.get<AdminReport[]>(
      `${this.apiUrl}/reports/student/${studentId}`
    );
  }

  getReportsByAcademicYear(
    academicYear: string
  ): Observable<AdminReport[]> {
    return this.http.get<AdminReport[]>(
      `${this.apiUrl}/reports/academic-year/${encodeURIComponent(academicYear)}`
    );
  }

  // ==================== ADMIN ATTENDANCE APIs ====================

  getAllAttendance(): Observable<AdminAttendance[]> {
    return this.http.get<AdminAttendance[]>(
      `${this.apiUrl}/attendance`
    );
  }

  getAttendanceById(attendanceId: number): Observable<AdminAttendance> {
    return this.http.get<AdminAttendance>(
      `${this.apiUrl}/attendance/${attendanceId}`
    );
  }

  markAttendance(request: AttendanceRequest): Observable<AdminAttendance> {
    return this.http.post<AdminAttendance>(
      `${this.apiUrl}/attendance`,
      request
    );
  }

  updateAttendance(
    attendanceId: number,
    request: AttendanceRequest
  ): Observable<AdminAttendance> {
    return this.http.put<AdminAttendance>(
      `${this.apiUrl}/attendance/${attendanceId}`,
      request
    );
  }

  deleteAttendance(attendanceId: number): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}/attendance/${attendanceId}`
    );
  }

  getAttendanceByStudent(studentId: number): Observable<AdminAttendance[]> {
    return this.http.get<AdminAttendance[]>(
      `${this.apiUrl}/attendance/student/${studentId}`
    );
  }

  getAttendanceByDate(date: string): Observable<AdminAttendance[]> {
    return this.http.get<AdminAttendance[]>(
      `${this.apiUrl}/attendance/date/${date}`
    );
  }

  getAttendanceByStatus(
    status: AttendanceStatus
  ): Observable<AdminAttendance[]> {
    return this.http.get<AdminAttendance[]>(
      `${this.apiUrl}/attendance/status/${status}`
    );
  }

  // ==================== LOGGED-IN STUDENT APIs ====================

  getMyStudentProfile(): Observable<StudentProfile> {
    return this.http.get<StudentProfile>(
      `${this.studentApiUrl}/me/profile`
    );
  }

  getMyClassRoom(): Observable<StudentClassRoom> {
    return this.http.get<StudentClassRoom>(
      `${this.studentApiUrl}/me/classroom`
    );
  }

  getMyAttendance(): Observable<StudentAttendance[]> {
    return this.http.get<StudentAttendance[]>(
      `${this.studentApiUrl}/me/attendance`
    );
  }

  getMyReports(): Observable<AdminReport[]> {
    return this.http.get<AdminReport[]>(
      `${this.studentApiUrl}/me/reports`
    );
  }

  applyForLeave(request: StudentLeaveRequest): Observable<StudentLeave> {
    return this.http.post<StudentLeave>(
      `${this.studentApiUrl}/leaves`,
      request
    );
  }

  getMyLeaves(): Observable<StudentLeave[]> {
    return this.http.get<StudentLeave[]>(
      `${this.studentApiUrl}/me/leaves`
    );
  }

  // ==================== LOGGED-IN TEACHER APIs ====================

  getMyTeacherProfile(): Observable<TeacherProfile> {
    return this.http.get<TeacherProfile>(
      `${this.teacherApiUrl}/me/profile`
    );
  }

  getMyTeacherClassRooms(): Observable<TeacherClassRoom[]> {
    return this.http.get<TeacherClassRoom[]>(
      `${this.teacherApiUrl}/me/classrooms`
    );
  }

  getTeacherClassRoomStudents(
    classRoomId: number
  ): Observable<TeacherStudent[]> {
    return this.http.get<TeacherStudent[]>(
      `${this.teacherApiUrl}/classrooms/${classRoomId}/students`
    );
  }

  // ==================== TEACHER ATTENDANCE APIs ====================

  getTeacherAttendance(): Observable<TeacherAttendance[]> {
    return this.http.get<TeacherAttendance[]>(
      `${this.teacherApiUrl}/attendance`
    );
  }

  markTeacherAttendance(
    request: AttendanceRequest
  ): Observable<TeacherAttendance> {
    return this.http.post<TeacherAttendance>(
      `${this.teacherApiUrl}/attendance`,
      request
    );
  }

  updateTeacherAttendance(
    attendanceId: number,
    request: AttendanceRequest
  ): Observable<TeacherAttendance> {
    return this.http.put<TeacherAttendance>(
      `${this.teacherApiUrl}/attendance/${attendanceId}`,
      request
    );
  }

  deleteTeacherAttendance(attendanceId: number): Observable<void> {
    return this.http.delete<void>(
      `${this.teacherApiUrl}/attendance/${attendanceId}`
    );
  }

  getTeacherAttendanceById(
    attendanceId: number
  ): Observable<TeacherAttendance> {
    return this.http.get<TeacherAttendance>(
      `${this.teacherApiUrl}/attendance/${attendanceId}`
    );
  }

  // ==================== TEACHER REPORT APIs ====================

  getTeacherReports(): Observable<TeacherReport[]> {
    return this.http.get<TeacherReport[]>(
      `${this.teacherApiUrl}/reports`
    );
  }

  getTeacherReportById(reportId: number): Observable<TeacherReport> {
    return this.http.get<TeacherReport>(
      `${this.teacherApiUrl}/reports/${reportId}`
    );
  }

  createTeacherReport(
    request: ReportRequest
  ): Observable<TeacherReport> {
    return this.http.post<TeacherReport>(
      `${this.teacherApiUrl}/reports`,
      request
    );
  }

  updateTeacherReport(
    reportId: number,
    request: ReportRequest
  ): Observable<TeacherReport> {
    return this.http.put<TeacherReport>(
      `${this.teacherApiUrl}/reports/${reportId}`,
      request
    );
  }

  deleteTeacherReport(reportId: number): Observable<void> {
    return this.http.delete<void>(
      `${this.teacherApiUrl}/reports/${reportId}`
    );
  }

  // ==================== TEACHER LEAVE APIs ====================

  getTeacherLeaves(): Observable<TeacherLeave[]> {
    return this.http.get<TeacherLeave[]>(
      `${this.teacherApiUrl}/leaves`
    );
  }

  getTeacherPendingLeaves(): Observable<TeacherLeave[]> {
    return this.http.get<TeacherLeave[]>(
      `${this.teacherApiUrl}/leaves/pending`
    );
  }

  getTeacherLeaveById(leaveId: number): Observable<TeacherLeave> {
    return this.http.get<TeacherLeave>(
      `${this.teacherApiUrl}/leaves/${leaveId}`
    );
  }

  approveTeacherLeave(leaveId: number): Observable<TeacherLeave> {
    return this.http.patch<TeacherLeave>(
      `${this.teacherApiUrl}/leaves/${leaveId}/approve`,
      {}
    );
  }

  rejectTeacherLeave(
    leaveId: number,
    approverUserId: number,
    rejectionReason: string
  ): Observable<TeacherLeave> {
    return this.http.patch<TeacherLeave>(
      `${this.teacherApiUrl}/leaves/${leaveId}/reject?approverUserId=${approverUserId}&rejectionReason=${encodeURIComponent(rejectionReason)}`,
      {}
    );
  }
}
