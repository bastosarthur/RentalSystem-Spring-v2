package org.example.DTOs;

import org.example.Entities.Car;

import java.util.List;

public class CarRegistrationRequest {

    private Car car;
    private List<Integer> featuresId;

    public CarRegistrationRequest() {}

    public Car getCar() {
        return car;
    }

    public List<Integer> getFeaturesId() {
        return featuresId;
    }

    public void setCar(Car car) {
        this.car = car;
    }

    public void setFeaturesId(List<Integer> featuresId) {
        this.featuresId = featuresId;
    }
}
