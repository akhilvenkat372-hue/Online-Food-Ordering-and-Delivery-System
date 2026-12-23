package com.wipro.user.service;

import com.wipro.common.exception.ResourceNotFoundException;
import com.wipro.user.dto.UserDto;
import com.wipro.user.entity.UserProfile;
import com.wipro.user.repository.UserProfileRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserProfileRepository repository;

    @InjectMocks
    private UserService userService;

    private UserDto sampleDto() {
        return new UserDto(1L, "Venka", "venka@example.com", "+91-9999999999",
                "42 Street", "Mumbai", "IN", "400001", "CUSTOMER");
    }

    @Test
    void save_new_user_profile() {
        when(repository.findByUserId(1L)).thenReturn(Optional.empty());
        when(repository.save(any(UserProfile.class))).thenAnswer(inv -> {
            UserProfile p = inv.getArgument(0);
            p.setId(1L);
            return p;
        });

        UserProfile saved = userService.save(1L, sampleDto());
        assertEquals(1L, saved.getUserId());
        assertEquals("venka@example.com", saved.getEmail());
        assertEquals("Venka", saved.getName());
        verify(repository).save(any(UserProfile.class));
    }

    @Test
    void findById_not_found_throws() {
        when(repository.findByUserId(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> userService.findById(99L));
    }

    @Test
    void update_success() {
        UserProfile existing = new UserProfile();
        existing.setId(1L);
        existing.setUserId(1L);
        existing.setEmail("old@example.com");
        existing.setName("Old Name");
        when(repository.findByUserId(1L)).thenReturn(Optional.of(existing));
        when(repository.save(any(UserProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        UserDto update = new UserDto(1L, "New Name", "new@example.com",
                null, null, null, null, null, "CUSTOMER");
        UserProfile updated = userService.update(1L, update);
        assertEquals("New Name", updated.getName());
        assertEquals("new@example.com", updated.getEmail());
    }
}
