package com.wipro.user.controller;

import com.wipro.user.dto.UserDto;
import com.wipro.user.entity.UserProfile;
import com.wipro.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Users", description = "User profile management")
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "Create or upsert user profile")
    @PostMapping("/{userId}")
    public ResponseEntity<UserProfile> upsert(@PathVariable Long userId, @Valid @RequestBody UserDto dto) {
        return ResponseEntity.ok(userService.save(userId, dto));
    }

    @Operation(summary = "Get user profile by userId")
    @GetMapping("/{userId}")
    public ResponseEntity<UserProfile> get(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.findById(userId));
    }

    @Operation(summary = "List all user profiles")
    @GetMapping
    public ResponseEntity<List<UserProfile>> listAll() {
        return ResponseEntity.ok(userService.findAll());
    }

    @Operation(summary = "Update user profile")
    @PutMapping("/{userId}")
    public ResponseEntity<UserProfile> update(@PathVariable Long userId, @Valid @RequestBody UserDto dto) {
        return ResponseEntity.ok(userService.update(userId, dto));
    }
}
