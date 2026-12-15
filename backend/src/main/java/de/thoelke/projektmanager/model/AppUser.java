package de.thoelke.projektmanager.model;

import jakarta.persistence.*;

@Entity
@Table(name = "app_user")
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @ManyToOne(optional = false)
    private Mandant mandant;

    protected AppUser() {
    }

    public AppUser(String username, String passwordHash, Role role, Mandant mandant) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.mandant = mandant;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public Mandant getMandant() { return mandant; }
}
