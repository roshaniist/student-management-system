
package com.school.sms.service;

import com.school.sms.dto.parent.ParentRequest;
import com.school.sms.dto.parent.ParentResponse;

import java.util.List;

public interface ParentService {

    // Create new parent
    ParentResponse createParent(ParentRequest request);

    // Get all parents
    List<ParentResponse> getAllParents();

    // Get parent by ID
    ParentResponse getParentById(Long parentId);

    // Update parent details
    ParentResponse updateParent(
            Long parentId,
            ParentRequest request
    );

    // Activate parent
    void activateParent(Long parentId);

    // Deactivate parent
    void deactivateParent(Long parentId);

    // Get active parents
    List<ParentResponse> getActiveParents();
}
