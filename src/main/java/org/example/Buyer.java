package org.example;

public class Buyer {
    private int id;
    private String phone;
    private String contactPerson;

    public Buyer(int id, String phone, String contactPerson) {
        this.id = id;
        this.phone = phone;
        this.contactPerson = contactPerson;
    }

    public int getId() { return id; }
    public String getPhone() { return phone; }
    public String getContactPerson() { return contactPerson; }
}