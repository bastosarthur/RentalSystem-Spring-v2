package org.example.DTOs;

public class CustomerRequest {

    private String cpf;

    protected CustomerRequest() {}

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String newCpf) {
        this.cpf = newCpf;
    }
}
