package org.example.impulseback.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name="users", uniqueConstraints={@UniqueConstraint(columnNames="phone"), @UniqueConstraint(columnNames="email")})
@Getter @Setter @NoArgsConstructor
public class User {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String firstName;
    @Column(nullable=false) private String lastName;
    @Column(nullable=false) private String phone;
    private String email;
    @Column(nullable=false) private String passwordHash;
    private String avatarUrl;
    @Column(length=2000) private String description;
}
