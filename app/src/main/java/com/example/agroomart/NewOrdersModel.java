package com.example.agroomart;

public class NewOrdersModel {
    private String id, name, price, quantity, detail, image;

    public NewOrdersModel() {
        // Required for Firebase
    }

    public NewOrdersModel(String id, String name, String price, String quantity, String detail, String image) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.detail = detail;
        this.image = image;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPrice() {
        return price;
    }

    public String getQuantity() {
        return quantity;
    }

    public String getDetail() {
        return detail;
    }

    public String getImage() {
        return image;
    }
}
