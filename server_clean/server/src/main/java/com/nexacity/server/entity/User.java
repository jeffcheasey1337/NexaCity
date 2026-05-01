package com.nexacity.server.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    private String name;
    private String phone;
    private String avatarUrl;
    private String bio;

    @Enumerated(EnumType.STRING)
    private Role role = Role.USER;

    private boolean verified = false;
    private boolean banned   = false;

    private int nexaCoins  = 0;
    private int xpPoints   = 0;
    private int level      = 1;

    private int ordersCount      = 0;
    private int completedCourses = 0;
    private int reviewsCount     = 0;

    @Column(updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public enum Role { USER, SELLER, DRIVER, COURIER, ADMIN }
}
