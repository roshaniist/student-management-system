
package com.school.sms.dto.classroom;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class ClassTeacherAssignmentRequest {

    @NotNull(message = "Classroom ID is required")
    @Positive(message = "Classroom ID must be positive")
    private Long classRoomId;

    @NotNull(message = "Teacher ID is required")
    @Positive(message = "Teacher ID must be positive")
    private Long teacherId;

    public ClassTeacherAssignmentRequest() {
    }

    public Long getClassRoomId() {
        return classRoomId;
    }

    public void setClassRoomId(Long classRoomId) {
        this.classRoomId = classRoomId;
    }

    public Long getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(Long teacherId) {
        this.teacherId = teacherId;
    }
}
