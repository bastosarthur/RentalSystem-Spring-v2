package org.example.DTOs;

public class CustomerRequest {

    private String cpf;
    private String name;

    protected CustomerRequest() {}

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String newCpf) {
        this.cpf = newCpf;
    }

    public String getName() {
        return name;
    }

    public void setName(String newName) {
        this.name = newName;
    }
}
