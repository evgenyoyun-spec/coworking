package ru.edu.coworking.common.dto;

import java.io.Serializable;

public class TariffDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private int discountPercent;
    private String description;

    public TariffDto() {
    }

    public TariffDto(Long id, String name, int discountPercent, String description) {
        this.id = id;
        this.name = name;
        this.discountPercent = discountPercent;
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(int discountPercent) {
        this.discountPercent = discountPercent;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return name;
    }
}
