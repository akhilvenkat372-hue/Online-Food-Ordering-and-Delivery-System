package com.wipro.user.service;

import com.wipro.common.exception.ResourceNotFoundException;
import com.wipro.user.dto.UserDto;
import com.wipro.user.entity.UserProfile;
import com.wipro.user.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserProfileRepository repository;

    @Transactional
    public UserProfile save(Long userId, UserDto dto) {
        UserProfile profile = repository.findByUserId(userId).orElseGet(UserProfile::new);
        profile.setUserId(userId);
        profile.setEmail(dto.email());
        profile.setName(dto.name());
        profile.setPhone(dto.phone());
        profile.setAddress(dto.address());
        profile.setCity(dto.city());
        profile.setCountry(dto.country());
        profile.setPostalCode(dto.postalCode());
        profile.setRole(UserProfile.Role.valueOf(
                dto.role() != null ? dto.role() : "CUSTOMER"));
        profile.setCreatedAt(Instant.now());
        return repository.save(profile);
    }

    @Transactional(readOnly = true)
    public UserProfile findById(Long userId) {
        return repository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User profile not found for userId " + userId));
    }

    @Transactional(readOnly = true)
    public List<UserProfile> findAll() {
        return repository.findAll();
    }

    @Transactional
    public UserProfile update(Long userId, UserDto dto) {
        UserProfile profile = findById(userId);
        profile.setEmail(dto.email());
        profile.setName(dto.name());
        profile.setPhone(dto.phone());
        profile.setAddress(dto.address());
        profile.setCity(dto.city());
        profile.setCountry(dto.country());
        profile.setPostalCode(dto.postalCode());
        return repository.save(profile);
    }
}
