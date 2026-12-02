package org.example.contactlist.pages;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class ContactDetailsPage extends BasePage {

    private static final By FIRST_NAME = By.id("firstName");
    private static final By LAST_NAME = By.id("lastName");
    private static final By EMAIL = By.id("email");
    private static final By CITY = By.id("city");
    private static final By EDIT_CONTACT = By.id("edit-contact");
    private static final By DELETE_CONTACT = By.id("delete");

    public ContactDetailsPage(WebDriver driver) {
        super(driver);
    }

    public ContactDetailsPage waitUntilLoaded() {
        waitForPath("/contactDetails");
        wait.until(browser -> !browser.findElement(FIRST_NAME).getText().isBlank());
        return this;
    }

    public String firstName() {
        return visible(FIRST_NAME).getText();
    }

    public String lastName() {
        return visible(LAST_NAME).getText();
    }

    public String email() {
        return visible(EMAIL).getText();
    }

    public String city() {
        return visible(CITY).getText();
    }

    public EditContactPage openEdit() {
        click(EDIT_CONTACT);
        return new EditContactPage(driver).waitUntilLoaded();
    }

    public Alert requestDeletion() {
        click(DELETE_CONTACT);
        return wait.until(ExpectedConditions.alertIsPresent());
    }
}
