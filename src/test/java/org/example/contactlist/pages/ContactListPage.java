package org.example.contactlist.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class ContactListPage extends BasePage {

    private static final String PATH = "/contactList";
    private static final By TITLE = By.cssSelector("header h1");
    private static final By LOGOUT = By.id("logout");
    private static final By ADD_CONTACT = By.cssSelector("button#add-contact");
    private static final By TABLE = By.cssSelector("div.contacts table.contactTable");
    private static final By NAME_CELL = By.cssSelector("td:nth-of-type(2)");

    public ContactListPage(WebDriver driver) {
        super(driver);
    }

    public ContactListPage open(String baseUrl) {
        driver.get(baseUrl + PATH);
        return waitUntilLoaded();
    }

    public ContactListPage waitUntilLoaded() {
        waitForPath(PATH);
        visible(TABLE);
        return this;
    }

    public String heading() {
        return visible(TITLE).getText();
    }

    public boolean isLogoutDisplayed() {
        return visible(LOGOUT).isDisplayed();
    }

    public AddContactPage openAddContact() {
        click(ADD_CONTACT);
        return new AddContactPage(driver);
    }

    public String contactName(String email) {
        WebElement contactRow = visible(rowByEmail(email));
        return contactRow.findElement(NAME_CELL).getText();
    }

    public ContactDetailsPage openContact(String email) {
        click(rowByEmail(email));
        return new ContactDetailsPage(driver).waitUntilLoaded();
    }

    public boolean containsContact(String email) {
        waitUntilLoaded();
        return !driver.findElements(rowByEmail(email)).isEmpty();
    }

    private By rowByEmail(String email) {
        return By.xpath("//table[contains(@class, 'contactTable')]"
                + "//tr[@class='contactTableBodyRow'][td[4][normalize-space(.)='" + email + "']]");
    }
}
