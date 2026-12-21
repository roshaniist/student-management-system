
package com.school.sms.dto.user;

import com.school.sms.enums.Role;

public class CreateUserResponse {

    private Long userId;
    private String fullName;
    private String email;
    private Role role;
    private Boolean active;

    public CreateUserResponse() {
    }

    public CreateUserResponse(
            Long userId,
            String fullName,
            String email,
            Role role,
            Boolean active) {

        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.active = active;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
