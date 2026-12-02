package org.example.contactlist.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class SignUpPage extends BasePage {

    private static final By FIRST_NAME = By.id("firstName");
    private static final By LAST_NAME = By.id("lastName");
    private static final By EMAIL = By.id("email");
    private static final By PASSWORD = By.id("password");
    private static final By SUBMIT = By.id("submit");

    public SignUpPage(WebDriver driver) {
        super(driver);
    }

    public void register(String firstName, String lastName, String email, String password) {
        waitForPath("/addUser");
        type(FIRST_NAME, firstName);
        type(LAST_NAME, lastName);
        type(EMAIL, email);
        type(PASSWORD, password);
        click(SUBMIT);
    }
}
