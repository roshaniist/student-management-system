
package com.school.sms.service.impl;

import com.school.sms.dto.parent.ParentRequest;
import com.school.sms.dto.parent.ParentResponse;
import com.school.sms.entity.Parent;
import com.school.sms.entity.User;
import com.school.sms.enums.Role;
import com.school.sms.exception.BadRequestException;
import com.school.sms.exception.ResourceNotFoundException;
import com.school.sms.repository.ParentRepository;
import com.school.sms.repository.UserRepository;
import com.school.sms.service.ParentService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ParentServiceImpl implements ParentService {

    private final ParentRepository parentRepository;
    private final UserRepository userRepository;

    public ParentServiceImpl(
            ParentRepository parentRepository,
            UserRepository userRepository) {

        this.parentRepository = parentRepository;
        this.userRepository = userRepository;
    }

    // Create parent
    @Override
    public ParentResponse createParent(ParentRequest request) {

        User user = getParentUser(request.getUserId());

        if (parentRepository.existsByUserId(user.getId())) {
            throw new BadRequestException(
                    "Parent profile already exists for this user"
            );
        }

        Parent parent = new Parent();

        parent.setOccupation(request.getOccupation());
        parent.setAlternatePhoneNumber(
                request.getAlternatePhoneNumber()
        );
        parent.setUser(user);
        parent.setActive(true);

        Parent savedParent = parentRepository.save(parent);

        return mapToResponse(savedParent);
    }

    // Get all parents
    @Override
    @Transactional(readOnly = true)
    public List<ParentResponse> getAllParents() {

        return parentRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get parent by ID
    @Override
    @Transactional(readOnly = true)
    public ParentResponse getParentById(Long parentId) {

        Parent parent = getParent(parentId);

        return mapToResponse(parent);
    }

    // Update parent
    @Override
    public ParentResponse updateParent(
            Long parentId,
            ParentRequest request) {

        Parent parent = getParent(parentId);

        User user = getParentUser(request.getUserId());

        parentRepository.findByUserId(user.getId())
                .ifPresent(existingParent -> {
                    if (!existingParent.getId().equals(parentId)) {
                        throw new BadRequestException(
                                "Parent profile already exists for this user"
                        );
                    }
                });

        parent.setOccupation(request.getOccupation());
        parent.setAlternatePhoneNumber(
                request.getAlternatePhoneNumber()
        );
        parent.setUser(user);

        Parent updatedParent = parentRepository.save(parent);

        return mapToResponse(updatedParent);
    }

    // Activate parent and linked user account
    @Override
    public void activateParent(Long parentId) {

        Parent parent = getParent(parentId);

        parent.setActive(true);

        User user = parent.getUser();
        user.setActive(true);

        parentRepository.save(parent);
        userRepository.save(user);
    }

    // Deactivate parent and linked user account
    @Override
    public void deactivateParent(Long parentId) {

        Parent parent = getParent(parentId);

        parent.setActive(false);

        User user = parent.getUser();
        user.setActive(false);

        parentRepository.save(parent);
        userRepository.save(user);
    }

    // Get active parents
    @Override
    @Transactional(readOnly = true)
    public List<ParentResponse> getActiveParents() {

        return parentRepository.findByActiveTrue()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Find parent by ID
    private Parent getParent(Long parentId) {

        return parentRepository.findById(parentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Parent not found with ID: " + parentId
                        )
                );
    }

    // Validate parent user account
    private User getParentUser(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: " + userId
                        )
                );

        if (user.getRole() != Role.PARENT) {
            throw new BadRequestException(
                    "User must have PARENT role"
            );
        }

        if (!user.getActive()) {
            throw new BadRequestException(
                    "User account is inactive"
            );
        }

        return user;
    }

    // Convert Parent entity to ParentResponse
    private ParentResponse mapToResponse(Parent parent) {

        ParentResponse response = new ParentResponse();

        response.setId(parent.getId());
        response.setOccupation(parent.getOccupation());
        response.setAlternatePhoneNumber(
                parent.getAlternatePhoneNumber()
        );

        response.setUserId(parent.getUser().getId());
        response.setParentName(
                parent.getUser().getFullName()
        );
        response.setEmail(
                parent.getUser().getEmail()
        );

        response.setActive(parent.getActive());

        return response;
    }
}
