package de.thoelke.projektmanager.model;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;

    private boolean archived;

    @ManyToOne(optional = false)
    private Mandant mandant;

    /** Mitarbeitende, die dem Projekt zugeordnet sind (und es damit sehen dürfen). */
    @ManyToMany
    @JoinTable(name = "project_member",
            joinColumns = @JoinColumn(name = "project_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id"))
    private Set<AppUser> members = new HashSet<>();

    protected Project() {
    }

    public Project(String name, String description, Mandant mandant) {
        this.name = name;
        this.description = description;
        this.mandant = mandant;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public boolean isArchived() { return archived; }
    public void setArchived(boolean archived) { this.archived = archived; }
    public Mandant getMandant() { return mandant; }
    public Set<AppUser> getMembers() { return members; }
}
