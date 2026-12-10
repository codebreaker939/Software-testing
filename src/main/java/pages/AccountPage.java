package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;

import java.util.List;

public class AccountPage extends BasePage {
    private final By createAccountLink = By.cssSelector(".no-account a");
    private final By genderMrRadio = By.cssSelector("#customer-form input[name='id_gender'][value='1']");
    private final By firstNameInput = By.cssSelector("#customer-form input[name='firstname']");
    private final By lastNameInput = By.cssSelector("#customer-form input[name='lastname']");
    private final By emailInput = By.cssSelector("#customer-form input[name='email']");
    private final By passwordInput = By.cssSelector("#customer-form input[name='password']");
    private final By privacyCheckboxes = By.cssSelector("#customer-form input[type='checkbox']");
    private final By saveCustomerBtn = By.cssSelector("#customer-form button[data-link-action='save-customer']");

    private final By loginEmailInput = By.cssSelector("#login-form input[name='email']");
    private final By loginPasswordInput = By.cssSelector("#login-form input[name='password']");
    private final By submitLoginBtn = By.id("submit-login");

    private final By addressesTile = By.id("addresses-link");
    private final By addNewAddressLink = By.cssSelector("a[data-link-action='add-address']");
    private final By address1Input = By.cssSelector("input[name='address1']");
    private final By cityInput = By.cssSelector("input[name='city']");
    private final By stateSelect = By.cssSelector("select[name='id_state']");
    private final By postcodeInput = By.cssSelector("input[name='postcode']");
    private final By saveAddressBtn = By.cssSelector("button.form-control-submit");
    private final By savedAddressCards = By.cssSelector(".address-body");

    private final By orderHistoryTile = By.id("history-link");
    private final By orderRows = By.cssSelector("table.table tbody tr");
    private final By reorderFirstOrderLink = By.cssSelector("table.table tbody tr:first-child a[href*='submitReorder']");

    public HomePage registerNewCustomer(String firstName, String lastName, String email, String password) {
        click(createAccountLink);
        WebElement radio = driver.findElement(genderMrRadio);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", radio);
        type(firstNameInput, firstName);
        type(lastNameInput, lastName);
        type(emailInput, email);
        type(passwordInput, password);
        for (WebElement cb : driver.findElements(privacyCheckboxes)) {
            if (!cb.isSelected()) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", cb);
            }
        }
        click(saveCustomerBtn);
        log.info("Registered new customer: {}", email);
        return new HomePage();
    }

    public HomePage login(String email, String password) {
        type(loginEmailInput, email);
        type(loginPasswordInput, password);
        click(submitLoginBtn);
        log.info("Logged in as: {}", email);
        return new HomePage();
    }

    public AccountPage addAddress(String street, String city, String state, String zip) {
        click(addressesTile);
        if (!driver.findElements(addNewAddressLink).isEmpty()) {
            click(addNewAddressLink);
        }
        type(address1Input, street);
        type(cityInput, city);
        List<WebElement> states = driver.findElements(stateSelect);
        if (!states.isEmpty() && states.get(0).isDisplayed()) {
            selectByVisibleText(stateSelect, state);
        }
        type(postcodeInput, zip);
        click(saveAddressBtn);
        waitForVisible(savedAddressCards);
        log.info("Saved customer address in {}", city);
        return this;
    }

    public String getSavedAddressesText() {
        click(addressesTile);
        return getText(savedAddressCards);
    }

    public AccountPage openOrderHistory() {
        click(orderHistoryTile);
        waitForVisible(orderRows);
        return this;
    }

    public boolean hasOrderReference(String reference) {
        for (WebElement row : driver.findElements(orderRows)) {
            if (row.getText().contains(reference)) {
                return true;
            }
        }
        return false;
    }

    public CartPage reorderFirstOrder() {
        click(reorderFirstOrderLink);
        log.info("Triggered reorder from Order History.");
        return new CartPage();
    }
}