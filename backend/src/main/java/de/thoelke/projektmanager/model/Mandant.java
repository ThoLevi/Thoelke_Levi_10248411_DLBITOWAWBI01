package de.thoelke.projektmanager.model;

import jakarta.persistence.*;

/** Mandant (Kunde/Organisation). Benutzer und Projekte gehören immer genau einem Mandanten. */
@Entity
public class Mandant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    protected Mandant() {
    }

    public Mandant(String name) {
        this.name = name;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
}
