package org.example.contactlist;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.example.contactlist.pages.ContactDetailsPage;
import org.example.contactlist.pages.ContactListPage;
import org.example.contactlist.pages.EditContactPage;
import org.example.contactlist.pages.LoginPage;
import org.example.contactlist.support.Contact;
import org.example.contactlist.support.TestLog;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.openqa.selenium.Alert;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ContactListTest {

    private static final String BASE_URL = System.getProperty(
            "application.url", "https://thinking-tester-contact-list.herokuapp.com")
            .replaceFirst("/+$", "");
    private static final String ACCOUNT_EMAIL = uniqueEmail("ui-test");
    private static final String ACCOUNT_PASSWORD = UUID.randomUUID().toString();

    @RegisterExtension
    static final TestLog LOG = new TestLog();

    private WebDriver driver;
    private LoginPage loginPage;
    private Contact testContact;

    @BeforeAll
    static void registerTestAccount() {
        LOG.step("SUITE START | " + BASE_URL);
        LOG.step("Creating a test account through Sign up");
        try {
            if (System.getProperty("webdriver.chrome.driver") == null) {
                WebDriverManager.chromedriver().setup();
            }

            WebDriver registrationDriver = startChrome();
            try {
                new LoginPage(registrationDriver).open(BASE_URL).openSignUp()
                        .register("Selenium", "Tester", ACCOUNT_EMAIL, ACCOUNT_PASSWORD);
                new ContactListPage(registrationDriver).waitUntilLoaded();
            } finally {
                registrationDriver.quit();
            }
            LOG.step("Test account created");
        } catch (RuntimeException error) {
            LOG.step("SETUP FAILED | " + error.getClass().getSimpleName() + " | " + error.getMessage());
            throw error;
        }
    }

    @BeforeEach
    void setUp(TestInfo info) {
        LOG.step("START " + info.getDisplayName());
        driver = startChrome();
        loginPage = new LoginPage(driver).open(BASE_URL);
    }

    @AfterEach
    void tearDown() {
        if (driver == null) {
            return;
        }
        try {
            if (testContact != null) {
                ContactListPage list = new ContactListPage(driver).open(BASE_URL);
                if (list.containsContact(testContact.email())) {
                    list.openContact(testContact.email()).requestDeletion().accept();
                    assertFalse(list.containsContact(testContact.email()),
                            "The test contact should be removed during cleanup");
                    LOG.step("Removed test contact " + testContact.fullName());
                }
            }
        } finally {
            driver.quit();
        }
    }

    @AfterAll
    static void saveLog() throws IOException {
        LOG.step("SUITE END");
        LOG.save(Path.of("target", "test-run.log"));
    }

    @Test
    @DisplayName("Login with valid credentials")
    void loginWithValidCredentials() {
        LOG.step("Submit the registered account credentials");
        ContactListPage list = logIn();
        assertAll(
                () -> assertEquals("Contact List", list.heading()),
                () -> assertTrue(list.isLogoutDisplayed(), "Logout button should be displayed")
        );
    }

    @Test
    @DisplayName("Login with invalid credentials")
    void loginWithInvalidCredentials() {
        LOG.step("Submit the registered email with an incorrect password");
        loginPage.submitCredentials(ACCOUNT_EMAIL, "IncorrectPassword123!");
        assertAll(
                () -> assertEquals("Incorrect username or password", loginPage.loginError()),
                () -> assertTrue(loginPage.isLoginFormDisplayed(), "Login form should still be displayed")
        );
    }

    @Test
    @DisplayName("Add a new contact")
    void addContact() {
        ContactListPage list = logIn();
        Contact contact = newContact("Jana", "Novakova", "Kosice");

        LOG.step("Add contact " + contact.fullName());
        list = list.openAddContact().add(contact);

        assertEquals(contact.fullName(), list.contactName(contact.email()));
    }

    @Test
    @DisplayName("Display contact details from the list")
    void displayContactDetails() {
        ContactListPage list = prepareContact("Peter", "Kovac", "Presov");

        LOG.step("Open the contact from the list and check the displayed fields");
        ContactDetailsPage details = list.openContact(testContact.email());

        assertAll(
                () -> assertEquals(testContact.firstName(), details.firstName()),
                () -> assertEquals(testContact.lastName(), details.lastName()),
                () -> assertEquals(testContact.email(), details.email()),
                () -> assertEquals(testContact.city(), details.city())
        );
    }

    @Test
    @DisplayName("Edit a contact")
    void editContact() {
        ContactListPage list = prepareContact("Lucia", "Horvathova", "Kosice");
        String newCity = "Bratislava";

        LOG.step("Change the city from " + testContact.city() + " to " + newCity);
        EditContactPage edit = list.openContact(testContact.email()).openEdit();
        edit.changeCity(newCity);
        edit.submit();
        ContactDetailsPage details = edit.savedDetails();

        assertAll(
                () -> assertEquals(newCity, details.city()),
                () -> assertEquals(testContact.email(), details.email())
        );
    }

    @Test
    @DisplayName("Reject a contact edit with a missing first name")
    void rejectEditWithMissingFirstName() {
        ContactListPage list = prepareContact("Marek", "Balaz", "Zilina");

        LOG.step("Clear the required first name and submit the edit");
        EditContactPage edit = list.openContact(testContact.email()).openEdit();
        edit.clearFirstName();
        edit.submit();
        String error = edit.validationError();
        LOG.step("Validation error: " + error);

        assertTrue(error.contains("firstName") && error.contains("required"), error);
        ContactDetailsPage details = edit.cancel();
        assertEquals(testContact.firstName(), details.firstName(), "Original first name should be preserved");
    }

    @Test
    @DisplayName("Delete a contact")
    void deleteContact() {
        ContactListPage list = prepareContact("Eva", "Polakova", "Nitra");

        LOG.step("Request contact deletion and confirm in the browser dialog");
        Alert confirmation = list.openContact(testContact.email()).requestDeletion();
        String confirmationText = confirmation.getText();
        confirmation.accept();

        assertAll(
                () -> assertEquals("Are you sure you want to delete this contact?", confirmationText),
                () -> assertFalse(list.containsContact(testContact.email()),
                        "Deleted contact should be absent from the loaded list")
        );
        testContact = null;
    }

    private ContactListPage logIn() {
        loginPage.submitCredentials(ACCOUNT_EMAIL, ACCOUNT_PASSWORD);
        return new ContactListPage(driver).waitUntilLoaded();
    }

    private ContactListPage prepareContact(String firstName, String lastName, String city) {
        ContactListPage list = logIn();
        Contact contact = newContact(firstName, lastName, city);
        LOG.step("Create prerequisite contact " + contact.fullName());
        return list.openAddContact().add(contact);
    }

    private Contact newContact(String firstName, String lastName, String city) {
        testContact = new Contact(firstName, lastName, uniqueEmail("contact"), city);
        return testContact;
    }

    private static String uniqueEmail(String prefix) {
        return prefix + "-" + UUID.randomUUID() + "@example.com";
    }

    private static WebDriver startChrome() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1440,1000");
        if (Boolean.parseBoolean(System.getProperty("headless", "true"))) {
            options.addArguments("--headless");
        }
        String binary = System.getProperty("chrome.binary");
        if (binary != null && !binary.isBlank()) {
            options.setBinary(binary);
        }

        WebDriver chrome = new ChromeDriver(options);
        chrome.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        return chrome;
    }
}
