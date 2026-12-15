package com.pharmacy.pharmacy_sell_server.model;

import com.pharmacy.pharmacy_sell_server.model.enums.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Getter
@Setter

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String login;

    @Column(name = "password_hash")
    private String passwordHash;

    @Column(name = "full_name")
    private String fullName;

    @Column
    @Enumerated(value = EnumType.STRING)
    private Role role;

    @Column(name = "is_active")
    private boolean active;
}
