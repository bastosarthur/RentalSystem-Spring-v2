package org.example.DTOs;

import java.time.LocalDate;
import java.util.List;

public class RentalRegistRequest {

    private String cpf;
    private List<String> carPlateList;
    private LocalDate initialDate;
    private LocalDate returnDate;

    protected RentalRegistRequest() {}

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public List<String> getCarPlateList() {
        return carPlateList;
    }

    public void setCarPlateList(List<String> carPlateList) {
        this.carPlateList = carPlateList;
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
}
