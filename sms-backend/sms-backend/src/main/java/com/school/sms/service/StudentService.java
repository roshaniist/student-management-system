
package com.school.sms.service;

import com.school.sms.dto.student.StudentRequest;
import com.school.sms.dto.student.StudentResponse;
import com.school.sms.entity.Student;

import java.util.List;

public interface StudentService {

    // Create a new student
    StudentResponse createStudent(StudentRequest request);

    // Get all students
    List<StudentResponse> getAllStudents();

    // Get student by ID
    StudentResponse getStudentById(Long studentId);

    // Get actual Student entity by ID
    Student getStudentEntityById(Long studentId);

    // Update student details
    StudentResponse updateStudent(Long studentId, StudentRequest request);

    // Deactivate a student
    void deactivateStudent(Long studentId);

    // Get only active students
    List<StudentResponse> getActiveStudents();

    boolean isStudentLinkedToParent(Long studentId, Long parentId);

    // Get students belonging to a particular parent
    List<StudentResponse> getStudentsByParent(Long parentId);

    // Get students from a classroom assigned to a teacher
    List<StudentResponse> getStudentsByTeacherAndClassRoom(
            Long teacherId,
            Long classRoomId
    );

    // Get students belonging to a particular classroom
    List<StudentResponse> getStudentsByClassRoom(Long classRoomId);
}
