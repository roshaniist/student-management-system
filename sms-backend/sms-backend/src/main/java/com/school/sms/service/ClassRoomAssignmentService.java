
package com.school.sms.service;

import com.school.sms.dto.classroom.ClassRoomAssignmentRequest;
import com.school.sms.dto.classroom.ClassTeacherAssignmentRequest;

public interface ClassRoomAssignmentService {

    void assignTeacherToClassRoom(ClassRoomAssignmentRequest request);

    void removeTeacherFromClassRoom(ClassRoomAssignmentRequest request);

    void assignClassTeacher(ClassTeacherAssignmentRequest request);
}
