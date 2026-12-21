
package com.school.sms.dto.user;

import com.school.sms.enums.Role;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class CreateUserRequest {

    // Common User Details

    @NotBlank(message = "Full name is required")
    @Size(max = 100, message = "Full name cannot exceed 100 characters")
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;

    @NotNull(message = "Role is required")
    private Role role;


    // Student Details

    @Valid
    private StudentDetails studentDetails;


    // Teacher Details

    @Valid
    private TeacherDetails teacherDetails;


    // Parent Details

    @Valid
    private ParentDetails parentDetails;


    public CreateUserRequest() {
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public StudentDetails getStudentDetails() {
        return studentDetails;
    }

    public void setStudentDetails(StudentDetails studentDetails) {
        this.studentDetails = studentDetails;
    }

    public TeacherDetails getTeacherDetails() {
        return teacherDetails;
    }

    public void setTeacherDetails(TeacherDetails teacherDetails) {
        this.teacherDetails = teacherDetails;
    }

    public ParentDetails getParentDetails() {
        return parentDetails;
    }

    public void setParentDetails(ParentDetails parentDetails) {
        this.parentDetails = parentDetails;
    }


    // Nested Student Details DTO

    public static class StudentDetails {

        @NotBlank(message = "Admission number is required")
        @Size(max = 30, message = "Admission number cannot exceed 30 characters")
        private String admissionNumber;

        @NotNull(message = "Date of birth is required")
        private LocalDate dateOfBirth;

        @NotNull(message = "Parent ID is required")
        private Long parentId;

        @NotNull(message = "Classroom ID is required")
        private Long classRoomId;

        public String getAdmissionNumber() {
            return admissionNumber;
        }

        public void setAdmissionNumber(String admissionNumber) {
            this.admissionNumber = admissionNumber;
        }

        public LocalDate getDateOfBirth() {
            return dateOfBirth;
        }

        public void setDateOfBirth(LocalDate dateOfBirth) {
            this.dateOfBirth = dateOfBirth;
        }

        public Long getParentId() {
            return parentId;
        }

        public void setParentId(Long parentId) {
            this.parentId = parentId;
        }

        public Long getClassRoomId() {
            return classRoomId;
        }

        public void setClassRoomId(Long classRoomId) {
            this.classRoomId = classRoomId;
        }
    }


    // Nested Teacher Details DTO

    public static class TeacherDetails {

        @NotBlank(message = "Employee number is required")
        @Size(max = 50, message = "Employee number cannot exceed 50 characters")
        private String employeeNumber;

        @NotBlank(message = "Qualification is required")
        @Size(max = 100, message = "Qualification cannot exceed 100 characters")
        private String qualification;

        @NotBlank(message = "Specialization is required")
        @Size(max = 100, message = "Specialization cannot exceed 100 characters")
        private String specialization;

        @NotNull(message = "Joining date is required")
        private LocalDate joiningDate;

        public String getEmployeeNumber() {
            return employeeNumber;
        }

        public void setEmployeeNumber(String employeeNumber) {
            this.employeeNumber = employeeNumber;
        }

        public String getQualification() {
            return qualification;
        }

        public void setQualification(String qualification) {
            this.qualification = qualification;
        }

        public String getSpecialization() {
            return specialization;
        }

        public void setSpecialization(String specialization) {
            this.specialization = specialization;
        }

        public LocalDate getJoiningDate() {
            return joiningDate;
        }

        public void setJoiningDate(LocalDate joiningDate) {
            this.joiningDate = joiningDate;
        }
    }


    // Nested Parent Details DTO

    public static class ParentDetails {

        @Size(max = 100, message = "Occupation cannot exceed 100 characters")
        private String occupation;

        @Size(max = 20, message = "Alternate phone number cannot exceed 20 characters")
        private String alternatePhoneNumber;

        public String getOccupation() {
            return occupation;
        }

        public void setOccupation(String occupation) {
            this.occupation = occupation;
        }

        public String getAlternatePhoneNumber() {
            return alternatePhoneNumber;
        }

        public void setAlternatePhoneNumber(String alternatePhoneNumber) {
            this.alternatePhoneNumber = alternatePhoneNumber;
        }
    }
}
