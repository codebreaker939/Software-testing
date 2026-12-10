package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;

import java.util.List;

public class CheckoutPage extends BasePage {
    private final By genderMrRadio = By.cssSelector("#customer-form input[name='id_gender'][value='1']");
    private final By firstNameInput = By.cssSelector("#customer-form input[name='firstname']");
    private final By lastNameInput = By.cssSelector("#customer-form input[name='lastname']");
    private final By emailInput = By.cssSelector("#customer-form input[name='email']");
    private final By privacyCheckboxes = By.cssSelector("#customer-form input[type='checkbox']");
    private final By personalInfoContinueBtn = By.cssSelector("#customer-form button[name='continue']");

    private final By address1Input = By.cssSelector("input[name='address1']");
    private final By cityInput = By.cssSelector("input[name='city']");
    private final By stateSelect = By.cssSelector("select[name='id_state']");
    private final By postcodeInput = By.cssSelector("input[name='postcode']");
    private final By confirmAddressBtn = By.cssSelector("button[name='confirm-addresses']");

    private final By confirmDeliveryBtn = By.cssSelector("button[name='confirmDeliveryOption']");

    private final By paymentOptions = By.cssSelector("input[name='payment-option']");
    private final By termsCheckbox = By.id("conditions_to_approve[terms-and-conditions]");
    private final By placeOrderBtn = By.cssSelector("#payment-confirmation button[type='submit']");

    private final By orderConfirmationHeader = By.cssSelector("#content-hook_order_confirmation h3.card-title");
    private final By orderReferenceText = By.id("order-reference-value");

    public CheckoutPage fillGuestPersonalInformation(String firstName, String lastName, String email) {
        jsClick(genderMrRadio);
        type(firstNameInput, firstName);
        type(lastNameInput, lastName);
        type(emailInput, email);
        for (WebElement cb : driver.findElements(privacyCheckboxes)) {
            if (!cb.isSelected()) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", cb);
            }
        }
        click(personalInfoContinueBtn);
        log.info("Completed guest personal information step for {}", email);
        return this;
    }

    public CheckoutPage fillShippingAddress(String street, String city, String state, String zip) {
        if (!driver.findElements(address1Input).isEmpty() && driver.findElement(address1Input).isDisplayed()) {
            type(address1Input, street);
            type(cityInput, city);
            List<WebElement> states = driver.findElements(stateSelect);
            if (!states.isEmpty() && states.get(0).isDisplayed()) {
                selectByVisibleText(stateSelect, state);
            }
            type(postcodeInput, zip);
        }
        click(confirmAddressBtn);
        log.info("Confirmed shipping address.");
        return this;
    }

    public CheckoutPage confirmShippingMethod() {
        click(confirmDeliveryBtn);
        log.info("Confirmed shipping carrier.");
        return this;
    }

    public CheckoutPage completePaymentAndPlaceOrder() {
        List<WebElement> options = driver.findElements(paymentOptions);
        if (!options.isEmpty()) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", options.get(0));
        }
        jsClick(termsCheckbox);
        click(placeOrderBtn);
        waitForVisible(orderConfirmationHeader);
        log.info("Order submitted successfully.");
        return this;
    }

    public String getOrderConfirmationTitle() {
        return getText(orderConfirmationHeader);
    }

    public String getOrderReference() {
        String raw = getText(orderReferenceText);
        return raw.replace("Order reference:", "").trim();
    }

    private void jsClick(By locator) {
        WebElement el = driver.findElement(locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
    }
}