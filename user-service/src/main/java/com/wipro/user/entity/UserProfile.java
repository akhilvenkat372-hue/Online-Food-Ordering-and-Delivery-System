package com.wipro.user.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "user_profiles")
@Data @Setter @Getter
public class UserProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long userId;

    @Column(nullable = false, unique = true)
    private String email;

    private String name;
    private String phone;
    private String address;
    private String city;
    private String country;
    private String postalCode;

    @Enumerated(EnumType.STRING)
    private Role role;

    private Instant createdAt;

    public enum Role {
        CUSTOMER, ADMIN, DELIVERY_PARTNER
    }
}
