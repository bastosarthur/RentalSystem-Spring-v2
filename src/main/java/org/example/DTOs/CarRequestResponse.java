package org.example.DTOs;

import java.math.BigDecimal;

public class CarRequestResponse {

    private String plate;
    private String brand;
    private String model;
    private BigDecimal dailyRate;
    private Integer activeRental;

    public CarRequestResponse() {}

    public CarRequestResponse(String plate, String brand, String model, BigDecimal dailyRate, Integer activeRental) {
        this.plate = plate;
        this.brand = brand.toUpperCase();
        this.model = model.toUpperCase();
        this.dailyRate = dailyRate;
        this.activeRental = activeRental;
    }



    public String getPlate() {
        return plate;
    }

    public String getBrand() {
        return brand;
    }

    public String getModel() {
        return model;
    }

    public BigDecimal getDailyRate() {
        return dailyRate;
    }

    public Integer getActiveRental() {
        return activeRental;
    }

    public void setPlate(String plate) {
        this.plate = plate;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public void setDailyRate(BigDecimal dailyRate) {
        this.dailyRate = dailyRate;
    }

    public void setActiveRental(Integer activeRental) {
        this.activeRental = activeRental;
    }
}
