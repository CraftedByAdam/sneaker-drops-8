package com.pluralsight.sneakerdrops.models;

import jakarta.persistence.*;

@Entity
public class Sneaker {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    private String model;
    private double price;
    private int releaseYear;

    @ManyToOne(optional = false)
    private Brand brand;

    public Sneaker() {
    }

    public Sneaker(String model, double price, int releaseYear, Brand brand) {
        this.model = model;
        this.price = price;
        this.releaseYear = releaseYear;
        this.brand = brand;
    }

    public Brand getBrand() {
        return brand;
    }

    public void setBrand(Brand brand) {
        this.brand = brand;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getReleaseYear() {
        return releaseYear;
    }

    public void setReleaseYear(int releaseYear) {
        this.releaseYear = releaseYear;
    }
}
