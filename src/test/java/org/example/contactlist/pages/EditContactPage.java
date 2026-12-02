package org.example.contactlist.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class EditContactPage extends BasePage {

    private static final By FIRST_NAME = By.id("firstName");
    private static final By CITY = By.id("city");
    private static final By SUBMIT = By.id("submit");
    private static final By CANCEL = By.id("cancel");

    public EditContactPage(WebDriver driver) {
        super(driver);
    }

    public EditContactPage waitUntilLoaded() {
        waitForPath("/editContact");
        wait.until(browser -> !browser.findElement(FIRST_NAME).getDomProperty("value").isBlank());
        return this;
    }

    public void changeCity(String city) {
        replace(CITY, city);
    }

    public void clearFirstName() {
        visible(FIRST_NAME).clear();
    }

    public void submit() {
        click(SUBMIT);
    }

    public ContactDetailsPage savedDetails() {
        return new ContactDetailsPage(driver).waitUntilLoaded();
    }

    public String validationError() {
        return errorText();
    }

    public ContactDetailsPage cancel() {
        click(CANCEL);
        return new ContactDetailsPage(driver).waitUntilLoaded();
    }
}
