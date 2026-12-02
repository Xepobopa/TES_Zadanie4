package org.example.contactlist.pages;

import org.example.contactlist.support.Contact;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class AddContactPage extends BasePage {

    private static final By FIRST_NAME = By.id("firstName");
    private static final By LAST_NAME = By.id("lastName");
    private static final By EMAIL = By.id("email");
    private static final By CITY = By.id("city");
    private static final By SUBMIT = By.id("submit");

    public AddContactPage(WebDriver driver) {
        super(driver);
    }

    public ContactListPage add(Contact contact) {
        waitForPath("/addContact");
        type(FIRST_NAME, contact.firstName());
        type(LAST_NAME, contact.lastName());
        type(EMAIL, contact.email());
        type(CITY, contact.city());
        click(SUBMIT);
        return new ContactListPage(driver).waitUntilLoaded();
    }
}
