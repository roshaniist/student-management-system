
package com.school.sms.service.impl;

import com.school.sms.dto.leave.LeaveRequestDto;
import com.school.sms.dto.leave.LeaveResponse;
import com.school.sms.entity.ClassRoom;
import com.school.sms.entity.LeaveRequest;
import com.school.sms.entity.Student;
import com.school.sms.entity.Teacher;
import com.school.sms.entity.User;
import com.school.sms.enums.LeaveStatus;
import com.school.sms.enums.Role;
import com.school.sms.exception.BadRequestException;
import com.school.sms.exception.ResourceNotFoundException;
import com.school.sms.repository.ClassRoomRepository;
import com.school.sms.repository.LeaveRequestRepository;
import com.school.sms.repository.StudentRepository;
import com.school.sms.repository.TeacherRepository;
import com.school.sms.repository.UserRepository;
import com.school.sms.service.LeaveService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class LeaveServiceImpl implements LeaveService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final TeacherRepository teacherRepository;
    private final ClassRoomRepository classRoomRepository;

    public LeaveServiceImpl(
            LeaveRequestRepository leaveRequestRepository,
            StudentRepository studentRepository,
            UserRepository userRepository,
            TeacherRepository teacherRepository,
            ClassRoomRepository classRoomRepository) {

        this.leaveRequestRepository = leaveRequestRepository;
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.teacherRepository = teacherRepository;
        this.classRoomRepository = classRoomRepository;
    }

    @Override
    public LeaveResponse createLeaveRequest(LeaveRequestDto request) {

        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Student not found"));

        if (!Boolean.TRUE.equals(student.getActive())) {
            throw new BadRequestException(
                    "Inactive students cannot submit leave requests");
        }

        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new BadRequestException(
                    "End date cannot be before start date");
        }

        LeaveRequest leaveRequest = new LeaveRequest();

        leaveRequest.setLeaveType(request.getLeaveType());
        leaveRequest.setReason(request.getReason());
        leaveRequest.setStartDate(request.getStartDate());
        leaveRequest.setEndDate(request.getEndDate());
        leaveRequest.setStudent(student);
        leaveRequest.setStatus(LeaveStatus.PENDING);

        leaveRequest.setApprovedBy(null);
        leaveRequest.setActionDate(null);
        leaveRequest.setRejectionReason(null);

        LeaveRequest savedRequest =
                leaveRequestRepository.save(leaveRequest);

        return mapToResponse(savedRequest);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LeaveResponse> getAllLeaveRequests() {

        return leaveRequestRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public LeaveResponse getLeaveRequestById(Long leaveRequestId) {

        LeaveRequest leaveRequest = getLeaveRequestEntity(leaveRequestId);

        return mapToResponse(leaveRequest);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LeaveResponse> getLeaveRequestsByStudent(Long studentId) {

        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student not found");
        }

        return leaveRequestRepository.findByStudentId(studentId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<LeaveResponse> getPendingLeaveRequests() {

        return leaveRequestRepository
                .findByStatusOrderByStartDateAsc(LeaveStatus.PENDING)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public LeaveResponse approveLeaveRequest(
            Long leaveRequestId,
            Long approverUserId) {

        LeaveRequest leaveRequest = getLeaveRequestEntity(leaveRequestId);

        validatePendingRequest(leaveRequest);

        User approver = getAuthorizedApprover(
                approverUserId,
                leaveRequest.getStudent()
        );

        leaveRequest.setStatus(LeaveStatus.APPROVED);
        leaveRequest.setApprovedBy(approver);
        leaveRequest.setActionDate(LocalDateTime.now());
        leaveRequest.setRejectionReason(null);

        LeaveRequest savedRequest =
                leaveRequestRepository.save(leaveRequest);

        return mapToResponse(savedRequest);
    }

    @Override
    public LeaveResponse rejectLeaveRequest(
            Long leaveRequestId,
            Long approverUserId,
            String rejectionReason) {

        if (rejectionReason == null || rejectionReason.isBlank()) {
            throw new BadRequestException(
                    "Rejection reason is required");
        }

        LeaveRequest leaveRequest = getLeaveRequestEntity(leaveRequestId);

        validatePendingRequest(leaveRequest);

        User approver = getAuthorizedApprover(
                approverUserId,
                leaveRequest.getStudent()
        );

        leaveRequest.setStatus(LeaveStatus.REJECTED);
        leaveRequest.setApprovedBy(approver);
        leaveRequest.setActionDate(LocalDateTime.now());
        leaveRequest.setRejectionReason(rejectionReason.trim());

        LeaveRequest savedRequest =
                leaveRequestRepository.save(leaveRequest);

        return mapToResponse(savedRequest);
    }

    // Find leave request by ID
    private LeaveRequest getLeaveRequestEntity(Long leaveRequestId) {

        return leaveRequestRepository.findById(leaveRequestId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Leave request not found"));
    }

    // Validate that request is still pending
    private void validatePendingRequest(LeaveRequest leaveRequest) {

        if (leaveRequest.getStatus() != LeaveStatus.PENDING) {
            throw new BadRequestException(
                    "This leave request has already been processed");
        }
    }

    // Validate approver account, role and classroom assignment
    private User getAuthorizedApprover(
            Long approverUserId,
            Student student) {

        User approver = userRepository.findById(approverUserId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Approver user not found"));

        if (!Boolean.TRUE.equals(approver.getActive())) {
            throw new BadRequestException(
                    "Inactive users cannot approve or reject leave");
        }

        // Admin can approve or reject any student's leave
        if (approver.getRole() == Role.ADMIN) {
            return approver;
        }

        // Only teachers and admins are authorized
        if (approver.getRole() != Role.TEACHER) {
            throw new BadRequestException(
                    "Only Admin or assigned Teacher "
                            + "can approve or reject leave");
        }

        // Find the teacher profile associated with this user
        Teacher teacher = teacherRepository.findByUserId(approver.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Teacher profile not found"));

        if (!Boolean.TRUE.equals(teacher.getActive())) {
            throw new BadRequestException(
                    "Inactive teachers cannot approve or reject leave");
        }

        // Get the student's classroom
        ClassRoom classRoom = student.getClassRoom();

        if (classRoom == null) {
            throw new BadRequestException(
                    "Student is not assigned to any classroom");
        }

        // Check whether this teacher is assigned to the student's classroom
        boolean isAssignedTeacher =
                classRoomRepository.findByTeachers_IdAndActiveTrue(teacher.getId())
                        .stream()
                        .anyMatch(assignedClassRoom ->
                                assignedClassRoom.getId().equals(classRoom.getId()));

        if (!isAssignedTeacher) {
            throw new BadRequestException(
                    "You are not assigned to this student's classroom");
        }

        return approver;
    }

    // Convert entity into response DTO
    private LeaveResponse mapToResponse(LeaveRequest leaveRequest) {

        LeaveResponse response = new LeaveResponse();

        response.setId(leaveRequest.getId());
        response.setLeaveType(leaveRequest.getLeaveType());
        response.setReason(leaveRequest.getReason());
        response.setStartDate(leaveRequest.getStartDate());
        response.setEndDate(leaveRequest.getEndDate());
        response.setStatus(leaveRequest.getStatus());
        response.setRejectionReason(leaveRequest.getRejectionReason());

        response.setStudentId(leaveRequest.getStudent().getId());
        response.setStudentName(
                leaveRequest.getStudent().getUser().getFullName());

        if (leaveRequest.getApprovedBy() != null) {
            response.setApprovedByName(
                    leaveRequest.getApprovedBy().getFullName());
        }

        response.setActionDate(leaveRequest.getActionDate());

        return response;
    }
}
