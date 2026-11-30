package test.controller;

import autumn.mapping.MapFile;

public class Etudiant {
    private String nom;
    private int age;
    private String email;
    private MapFile photo;

    public MapFile getPhoto() { return photo; }

    public void setPhoto(MapFile photo) { this.photo = photo; }

    public Etudiant() {
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
