package com.jobtracker.model;

public class Company {
    private int id;
    private String name;
    private String location;

    public Company(int id, String name, String location) {
        this.id = id;
        this.name = name;
        this.location = location;
    }

    public Company(String name, String location) {
        this(0, name, location);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public String getLocation() { return location; }

    @Override
    public String toString() {
        return String.format("%-4d %-20s %-15s", id, name, location == null ? "-" : location);
    }
}