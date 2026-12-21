
package com.school.sms.dto.parent;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ParentRequest {

    @Size(max = 100, message = "Occupation cannot exceed 100 characters")
    private String occupation;

    @Size(max = 20, message = "Alternate phone number cannot exceed 20 characters")
    private String alternatePhoneNumber;

    @NotNull(message = "User ID is required")
    private Long userId;

    public ParentRequest() {
    }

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

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
