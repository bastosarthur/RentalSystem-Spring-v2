package org.example.DAOs;

public class CustomerRequestResponse {

    private String cpf;
    private String name;
    private String email;
    private String phone;
    Integer rentalId;

    protected CustomerRequestResponse() {}

    public CustomerRequestResponse(String cpf, String name, String email, String phone, Integer rentalId) {
        this.cpf = cpf;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.rentalId = rentalId;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Integer getRentalId() {
        return rentalId;
    }

    public void setRentalId(Integer rentalId) {
        this.rentalId = rentalId;
    }
}
