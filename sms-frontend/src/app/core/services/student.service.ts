
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface StudentProfile {
  id: number;
  admissionNumber: string;
  studentName: string;
  dateOfBirth: string;
  parentName: string;
  classRoomId: number;
  className: string;
  section: string;
  academicYear: string;
  active: boolean;
}

@Injectable({
  providedIn: 'root'
})
export class StudentService {

  private readonly apiUrl = 'http://localhost:8085/api/student';

  constructor(private http: HttpClient) {}

  getMyProfile(): Observable<StudentProfile> {
    return this.http.get<StudentProfile>(
      `${this.apiUrl}/me/profile`
    );
  }
}
