
package com.school.sms.exception;

public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}

//This exception is used when a user sends an invalid request or provides incorrect data.
//
//For example:
//        - Email is already registered.
//        - Leave end date is before start date.
//- Obtained marks are greater than total marks.
//- Attendance is already marked for that date.