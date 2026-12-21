
package com.school.sms.exception;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}

//Suppose an admin requests student details using student ID 100, but that student does not exist in the database.
//
//Instead of returning an unclear error, we can throw a custom exception: