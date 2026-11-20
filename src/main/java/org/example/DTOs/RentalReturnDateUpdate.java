package org.example.DTOs;

import java.time.LocalDate;

public class RentalReturnDateUpdate {

    int rentalId;

    LocalDate date;

    protected RentalReturnDateUpdate() {}

    public LocalDate getDate() {
        return date;
    }

    public int getRentalId() {
        return rentalId;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public void setRentalId(int rentalId) {
        this.rentalId = rentalId;
    }
}
