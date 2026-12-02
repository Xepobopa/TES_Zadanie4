package org.example.contactlist.support;

public record Contact(String firstName, String lastName, String email, String city) {

    public String fullName() {
        return firstName + " " + lastName;
    }
}
