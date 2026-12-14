package com.example.healthcare.models;

import java.io.Serializable;

public class Doctor implements Serializable {
    private String id;
    private String name;
    private String specialty;
    private String hospital;
    private String location;
    private String patients;
    private String experience;
    private double rating;
    private String about;
    private double fee;
    private String imageUrl;

    public Doctor() {
    }

    public Doctor(String id, String name, String specialty, String hospital, String location,
                  String patients, String experience, double rating, String about,
                  double fee, String imageUrl) {
        this.id = id;
        this.name = name;
        this.specialty = specialty;
        this.hospital = hospital;
        this.location = location;
        this.patients = patients;
        this.experience = experience;
        this.rating = rating;
        this.about = about;
        this.fee = fee;
        this.imageUrl = imageUrl;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }

    public String getHospital() { return hospital; }
    public void setHospital(String hospital) { this.hospital = hospital; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getPatients() { return patients; }
    public void setPatients(String patients) { this.patients = patients; }

    public String getExperience() { return experience; }
    public void setExperience(String experience) { this.experience = experience; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public String getAbout() { return about; }
    public void setAbout(String about) { this.about = about; }

    public double getFee() { return fee; }
    public void setFee(double fee) { this.fee = fee; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}
