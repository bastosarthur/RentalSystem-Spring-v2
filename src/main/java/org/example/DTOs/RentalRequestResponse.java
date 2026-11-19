package org.example.DTOs;

import org.example.Entities.Car;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class RentalRequestResponse {

    private int rentalId;
    private String customerCpf;
    private LocalDate initialDate;
    private LocalDate returnDate;
    private int totalDays;
    private BigDecimal totalPrice;
    private String status;
    private List<CarRequestResponse> carList;

    protected RentalRequestResponse() {}

    public RentalRequestResponse(
            int rentalId, String customerCpf, LocalDate initialDate, LocalDate returnDate, int totalDays,
            BigDecimal totalPrice, String status, List<CarRequestResponse> carList) {
        this.rentalId = rentalId;
        this.customerCpf = customerCpf;
        this.initialDate = initialDate;
        this.returnDate = returnDate;
        this.totalDays = totalDays;
        this.totalPrice = totalPrice;
        this.status = status;
        this.carList = carList;
    }


    public int getRentalId() {
        return rentalId;
    }

    public void setRentalId(int rentalId) {
        this.rentalId = rentalId;
    }

    public String getCustomerCpf() {
        return customerCpf;
    }

    public void setCustomerCpf(String customerCpf) {
        this.customerCpf = customerCpf;
    }

    public LocalDate getInitialDate() {
        return initialDate;
    }

    public void setInitialDate(LocalDate initialDate) {
        this.initialDate = initialDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public int getTotalDays() {
        return totalDays;
    }

    public void setTotalDays(int totalDays) {
        this.totalDays = totalDays;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<CarRequestResponse> getCarList() {
        return carList;
    }

    public void setCarList(List<CarRequestResponse> carList) {
        this.carList = carList;
    }


}
