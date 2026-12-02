package org.example.contactlist.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private static final By EMAIL = By.id("email");
    private static final By PASSWORD = By.id("password");
    private static final By SUBMIT = By.id("submit");
    private static final By SIGN_UP = By.id("signup");
 
    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open(String baseUrl) {
        driver.get(baseUrl + "/");
        return this;
    }

    public void submitCredentials(String email, String password) {
        type(EMAIL, email);
        type(PASSWORD, password);
        click(SUBMIT);
    }

    public SignUpPage openSignUp() {
        click(SIGN_UP);
        return new SignUpPage(driver);
    }

    public String loginError() {
        return errorText();
    }

    public boolean isLoginFormDisplayed() {
        return visible(EMAIL).isDisplayed() && visible(PASSWORD).isDisplayed();
    }
}
