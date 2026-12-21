

package com.school.sms.service.impl;

import com.school.sms.dto.classroom.ClassRoomAssignmentRequest;
import com.school.sms.dto.classroom.ClassTeacherAssignmentRequest;
import com.school.sms.entity.ClassRoom;
import com.school.sms.entity.Teacher;
import com.school.sms.exception.BadRequestException;
import com.school.sms.exception.ResourceNotFoundException;
import com.school.sms.repository.ClassRoomRepository;
import com.school.sms.repository.TeacherRepository;
import com.school.sms.service.ClassRoomAssignmentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ClassRoomAssignmentServiceImpl implements ClassRoomAssignmentService {

    private final ClassRoomRepository classRoomRepository;
    private final TeacherRepository teacherRepository;

    public ClassRoomAssignmentServiceImpl(
            ClassRoomRepository classRoomRepository,
            TeacherRepository teacherRepository) {
        this.classRoomRepository = classRoomRepository;
        this.teacherRepository = teacherRepository;
    }

    // Assign a teacher to a classroom
    @Override
    public void assignTeacherToClassRoom(ClassRoomAssignmentRequest request) {

        ClassRoom classRoom = getActiveClassRoom(request.getClassRoomId());

        Teacher teacher = getActiveTeacher(request.getTeacherId());

        if (classRoom.getTeachers().contains(teacher)) {
            throw new BadRequestException(
                    "Teacher is already assigned to this classroom");
        }

        classRoom.getTeachers().add(teacher);

        classRoomRepository.save(classRoom);
    }

    // Remove a teacher from a classroom
    @Override
    public void removeTeacherFromClassRoom(ClassRoomAssignmentRequest request) {

        ClassRoom classRoom = getActiveClassRoom(request.getClassRoomId());

        Teacher teacher = getActiveTeacher(request.getTeacherId());

        if (!classRoom.getTeachers().contains(teacher)) {
            throw new BadRequestException(
                    "Teacher is not assigned to this classroom");
        }

        if (classRoom.getClassTeacher() != null
                && classRoom.getClassTeacher().getId().equals(teacher.getId())) {
            throw new BadRequestException(
                    "Cannot remove the designated class teacher. "
                            + "Assign another class teacher first");
        }

        classRoom.getTeachers().remove(teacher);

        classRoomRepository.save(classRoom);
    }

    // Designate an already assigned teacher as class teacher
    @Override
    public void assignClassTeacher(ClassTeacherAssignmentRequest request) {

        ClassRoom classRoom = getActiveClassRoom(request.getClassRoomId());

        Teacher teacher = getActiveTeacher(request.getTeacherId());

        if (!classRoom.getTeachers().contains(teacher)) {
            throw new BadRequestException(
                    "Teacher must be assigned to the classroom before "
                            + "being designated as class teacher");
        }

        classRoom.setClassTeacher(teacher);

        classRoomRepository.save(classRoom);
    }

    // Find active classroom
    private ClassRoom getActiveClassRoom(Long classRoomId) {

        return classRoomRepository.findByIdAndActiveTrue(classRoomId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Active classroom not found with ID: " + classRoomId));
    }

    // Find active teacher
    private Teacher getActiveTeacher(Long teacherId) {

        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Teacher not found with ID: " + teacherId));

        if (!Boolean.TRUE.equals(teacher.getActive())) {
            throw new BadRequestException(
                    "Cannot assign an inactive teacher");
        }

        return teacher;
    }
}
