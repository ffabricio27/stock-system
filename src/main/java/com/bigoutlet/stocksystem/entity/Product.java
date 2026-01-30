
package com.bigoutlet.stocksystem.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;

@Entity
public class Product {

    @Id
    @NotBlank(message = "El SKU es obligatorio")
    private String sku;

    @JsonProperty("descripcion")
    private String description;

    @JsonProperty("categoria")
    private String category;

    @JsonProperty("subCategoria")
    private String subCategory;

    @NotNull(message = "La cantidad no puede ser nula")
    @Min(value = 0, message = "El stock no puede ser negativo")
    @JsonProperty("cantidad")
    private Integer quantity;

    @Positive(message = "El precio de referencia debe ser mayor a cero")
    @JsonProperty("pvpReferencia")
    private Double referencePrice;

    @JsonProperty("pvpPropio")
    private Double ownPrice;

    public Product() {
    }

    public Product(String sku, String description, String category, String subCategory,
                   Integer quantity, Double referencePrice, Double ownPrice) {
        this.sku = sku;
        this.description = description;
        this.category = category;
        this.subCategory = subCategory;
        this.quantity = quantity;
        this.referencePrice = referencePrice;
        this.ownPrice = ownPrice;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getSubCategory() {
        return subCategory;
    }

    public void setSubCategory(String subCategory) {
        this.subCategory = subCategory;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Double getReferencePrice() {
        return referencePrice;
    }

    public void setReferencePrice(Double referencePrice) {
        this.referencePrice = referencePrice;
    }

    public Double getOwnPrice() {
        return ownPrice;
    }

    public void setOwnPrice(Double ownPrice) {
        this.ownPrice = ownPrice;
    }
}
