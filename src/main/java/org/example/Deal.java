package org.example;

import java.time.LocalDate;

public class Deal {
    private int id;
    private LocalDate date;
    private String product;
    private int quantity;
    private String buyer;
    private boolean wholesale;

    public Deal(int id, LocalDate date, String product, int quantity, String buyer,
                boolean wholesale) {
        this.id = id;
        this.date = date;
        this.product = product;
        this.quantity = quantity;
        this.buyer = buyer;
        this.wholesale = wholesale;
    }

    public int getId() { return id; }
    public LocalDate getDate() { return date; }
    public String getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public String getBuyer() { return buyer; }
    public boolean isWholesale() { return wholesale; }
}