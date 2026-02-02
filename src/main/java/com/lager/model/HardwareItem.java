package com.lager.model;

/**
 * Repräsentiert einen Artikel im Lager.
 * Dies ist ein einfaches POJO (Plain Old Java Object).
 */
public class HardwareItem {
    private int id;
    private String name;      // z.B. "Logitech Maus"
    private String category;  // z.B. "Peripherie"
    private int quantity;     // z.B. 15

    public HardwareItem(int id, String name, String category, int quantity) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
    }

    public HardwareItem(String name, String category, int quantity) {
        this.name = name;
        this.category = category;
        this.quantity = quantity;
    }

    @Override
    public String toString() {
        return String.format("ID: %d | Name: %-20s | Kat: %-15s | Menge: %d",
                             id, name, category, quantity);
    }

    // Getter Methoden
    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public int getQuantity() { return quantity; }
}
