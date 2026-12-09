package com.shopcentral.monolith.catalog.domain;

public class Customer {

    private final long id;
    private final String name;
    private String email;
    private boolean active;

    public Customer(long id, String name, String email){
        if(name==null || name.isBlank()){
            throw new IllegalArgumentException("Name is required");
        }
        validateEmail(email);

        this.id=id;
        this.name=name;
        this.email=email;
        this.active=true;
    }

    public void changeEmail(String email){
        validateEmail(email);
        this.email = email;
    }

    public void deActivate(){
        this.active=false;
    }

    public void activate(){
        this.active=true;
    }

    private void validateEmail(String email){
        if(email==null || !email.contains("@")){
            throw new IllegalArgumentException("Invalid email");
        }
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public boolean isActive() {
        return active;
    }
}
