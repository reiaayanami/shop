package org.example;

public class Product {
    private int id;
    private String name;
    private double wholesalePrice;
    private double retailPrice;

    public Product(int id, String name, double wholesalePrice, double retailPrice) {
        this.id = id;
        this.name = name;
        this.wholesalePrice = wholesalePrice;
        this.retailPrice = retailPrice;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public double getWholesalePrice() { return wholesalePrice; }
    public double getRetailPrice() { return retailPrice; }
}