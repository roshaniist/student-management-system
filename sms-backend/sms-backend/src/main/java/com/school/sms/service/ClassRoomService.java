
package com.school.sms.service;

import com.school.sms.dto.classroom.ClassRoomRequest;
import com.school.sms.dto.classroom.ClassRoomResponse;

import java.util.List;

public interface ClassRoomService {

    // Create a new classroom
    ClassRoomResponse createClassRoom(ClassRoomRequest request);

    // Get all classrooms
    List<ClassRoomResponse> getAllClassRooms();

    // Get classroom by ID
    ClassRoomResponse getClassRoomById(Long classRoomId);

    // Update classroom details
    ClassRoomResponse updateClassRoom(Long classRoomId, ClassRoomRequest request);

    // Deactivate classroom
    void deactivateClassRoom(Long classRoomId);

    // Get only active classrooms
    List<ClassRoomResponse> getActiveClassRooms();

    // Get active classrooms assigned to a teacher
    List<ClassRoomResponse> getClassRoomsByTeacher(Long teacherId);
}
