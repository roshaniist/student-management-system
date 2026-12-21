
package com.school.sms.exception;

public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}

//This exception is used when a user tries to access something without the required authentication or permission.
//
//        Examples:
//        - User is not logged in.
//- User tries to access another student's private information.
//        - User does not have permission to perform an operation.