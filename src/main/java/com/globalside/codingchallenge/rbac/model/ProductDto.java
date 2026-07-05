package com.globalside.codingchallenge.rbac.model;

import lombok.Data;
import lombok.ToString;

@Data
public class ProductDto {
    Integer id;
    String name;
    String description;
    Double price;
    String currency;
    String category;
    String brand;
    String color;

    /**
     * Default-Konstruktor.
     */
    public ProductDto() {
    }

    /**
     * Erstellt ein neues {@code ProductDto} mit allen relevanten Produktinformationen.
     *
     * @param name der Name des Produkts
     * @param description die Beschreibung des Produkts
     * @param price der Preis des Produkts
     * @param currency die Währung des Produktpreises (z. B. "EUR")
     * @param category die Kategorie des Produkts
     * @param brand die Marke des Produkts
     * @param color die Farbe des Produkts
     */
    public ProductDto(String name, String description, double price, String currency, String category, String brand, String color) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.currency= currency;
        this.category = category;
        this.brand = brand;
        this.color = color;
    }
}
