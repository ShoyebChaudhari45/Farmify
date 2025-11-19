package com.example.agroomart;

public class Order {
    private String id, name, detail, image, price, quantity;

    public Order() {
        // Default constructor required for Firebase
    }

    public Order(String id, String name, String detail, String image, String price, String quantity) {
        this.id = id;
        this.name = name;
        this.detail = detail;
        this.image = image;
        this.price = price;
        this.quantity = quantity;
    }

    // Getters
    public String getId() { return id; }
    public String getName() { return name; }
    public String getDetail() { return detail; }
    public String getImage() { return image; }
    public String getPrice() { return price; }
    public String getQuantity() { return quantity; }
}

