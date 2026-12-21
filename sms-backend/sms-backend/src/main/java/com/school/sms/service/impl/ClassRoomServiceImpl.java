
package com.school.sms.service.impl;

import com.school.sms.dto.classroom.ClassRoomRequest;
import com.school.sms.dto.classroom.ClassRoomResponse;
import com.school.sms.entity.ClassRoom;
import com.school.sms.entity.Student;
import com.school.sms.exception.BadRequestException;
import com.school.sms.exception.ResourceNotFoundException;
import com.school.sms.repository.ClassRoomRepository;
import com.school.sms.repository.StudentRepository;
import com.school.sms.service.ClassRoomService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ClassRoomServiceImpl implements ClassRoomService {

    private final ClassRoomRepository classRoomRepository;
    private final StudentRepository studentRepository;

    public ClassRoomServiceImpl(
            ClassRoomRepository classRoomRepository,
            StudentRepository studentRepository) {

        this.classRoomRepository = classRoomRepository;
        this.studentRepository = studentRepository;
    }

    @Override
    public ClassRoomResponse createClassRoom(ClassRoomRequest request) {

        // Check duplicate classroom
        boolean alreadyExists = classRoomRepository.findAll()
                .stream()
                .anyMatch(classRoom ->
                        classRoom.getClassName().equalsIgnoreCase(request.getClassName())
                                && classRoom.getSection().equalsIgnoreCase(request.getSection())
                                && classRoom.getAcademicYear().equalsIgnoreCase(request.getAcademicYear())
                );

        if (alreadyExists) {
            throw new BadRequestException("Classroom already exists for this academic year");
        }

        ClassRoom classRoom = new ClassRoom();

        classRoom.setClassName(request.getClassName());
        classRoom.setSection(request.getSection());
        classRoom.setAcademicYear(request.getAcademicYear());
        classRoom.setCapacity(request.getCapacity());
        classRoom.setActive(true);

        ClassRoom savedClassRoom = classRoomRepository.save(classRoom);

        return mapToResponse(savedClassRoom);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClassRoomResponse> getAllClassRooms() {

        return classRoomRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ClassRoomResponse getClassRoomById(Long classRoomId) {

        ClassRoom classRoom = getClassRoomEntity(classRoomId);

        return mapToResponse(classRoom);
    }

    @Override
    public ClassRoomResponse updateClassRoom(
            Long classRoomId,
            ClassRoomRequest request) {

        ClassRoom classRoom = getClassRoomEntity(classRoomId);

        // Check duplicate classroom, excluding current classroom
        boolean alreadyExists = classRoomRepository.findAll()
                .stream()
                .anyMatch(existing ->
                        !existing.getId().equals(classRoomId)
                                && existing.getClassName().equalsIgnoreCase(request.getClassName())
                                && existing.getSection().equalsIgnoreCase(request.getSection())
                                && existing.getAcademicYear().equalsIgnoreCase(request.getAcademicYear())
                );

        if (alreadyExists) {
            throw new BadRequestException("Classroom already exists for this academic year");
        }

        // Count currently active students
        long currentStudents = studentRepository.findByClassRoomId(classRoomId)
                .stream()
                .filter(Student::getActive)
                .count();

        // Capacity cannot be less than current student count
        if (request.getCapacity() < currentStudents) {
            throw new BadRequestException(
                    "Capacity cannot be less than the current number of active students"
            );
        }

        classRoom.setClassName(request.getClassName());
        classRoom.setSection(request.getSection());
        classRoom.setAcademicYear(request.getAcademicYear());
        classRoom.setCapacity(request.getCapacity());

        ClassRoom updatedClassRoom = classRoomRepository.save(classRoom);

        return mapToResponse(updatedClassRoom);
    }

    @Override
    public void deactivateClassRoom(Long classRoomId) {

        ClassRoom classRoom = getClassRoomEntity(classRoomId);

        long activeStudents = studentRepository.findByClassRoomId(classRoomId)
                .stream()
                .filter(Student::getActive)
                .count();

        if (activeStudents > 0) {
            throw new BadRequestException(
                    "Cannot deactivate classroom because active students are assigned to it"
            );
        }

        classRoom.setActive(false);

        classRoomRepository.save(classRoom);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClassRoomResponse> getActiveClassRooms() {

        return classRoomRepository.findAll()
                .stream()
                .filter(ClassRoom::getActive)
                .map(this::mapToResponse)
                .toList();
    }

    // Get active classrooms assigned to a teacher
    @Override
    @Transactional(readOnly = true)
    public List<ClassRoomResponse> getClassRoomsByTeacher(Long teacherId) {

        return classRoomRepository.findByTeachers_IdAndActiveTrue(teacherId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Find classroom by ID
    private ClassRoom getClassRoomEntity(Long classRoomId) {

        return classRoomRepository.findById(classRoomId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Classroom not found"));
    }

    // Convert entity into response DTO
    private ClassRoomResponse mapToResponse(ClassRoom classRoom) {

        ClassRoomResponse response = new ClassRoomResponse();

        response.setId(classRoom.getId());
        response.setClassName(classRoom.getClassName());
        response.setSection(classRoom.getSection());
        response.setAcademicYear(classRoom.getAcademicYear());
        response.setCapacity(classRoom.getCapacity());
        response.setActive(classRoom.getActive());

        return response;
    }
}
