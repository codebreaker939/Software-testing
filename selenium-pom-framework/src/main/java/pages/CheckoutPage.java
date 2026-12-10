package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;

public class CheckoutPage extends BasePage {
    private final By genderMrRadio = By.cssSelector("#customer-form input[name='id_gender'][value='1']");
    private final By firstNameInput = By.cssSelector("#customer-form input[name='firstname']");
    private final By lastNameInput = By.cssSelector("#customer-form input[name='lastname']");
    private final By emailInput = By.cssSelector("#customer-form input[name='email']");
    private final By requiredPrivacyCheckboxes = By.cssSelector("#customer-form input[name='psgdpr'], #customer-form input[name='customer_privacy']");
    private final By personalInfoContinueBtn = By.cssSelector("#customer-form button[name='continue']");

    private final By address1Input = By.cssSelector("#checkout-addresses-step input[name='address1']");
    private final By cityInput = By.cssSelector("#checkout-addresses-step input[name='city']");
    private final By stateSelect = By.cssSelector("#checkout-addresses-step select[name='id_state']");
    private final By postcodeInput = By.cssSelector("#checkout-addresses-step input[name='postcode']");
    private final By confirmAddressBtn = By.cssSelector("button[name='confirm-addresses']");

    private final By confirmDeliveryBtn = By.cssSelector("button[name='confirmDeliveryOption']");

    private final By paymentOptions = By.cssSelector("#checkout-payment-step input[name='payment-option']");
    private final By termsCheckbox = By.id("conditions_to_approve[terms-and-conditions]");
    private final By placeOrderBtn = By.cssSelector("#payment-confirmation button[type='submit']");

    private final By orderConfirmationHeader = By.cssSelector("h1.page-title-section");
    private final By orderReferenceText = By.cssSelector(".order-confirmation__details-list li:first-child");

    public CheckoutPage fillGuestPersonalInformation(String firstName, String lastName, String email) {
        jsClick(genderMrRadio);
        type(firstNameInput, firstName);
        type(lastNameInput, lastName);
        type(emailInput, email);
        for (WebElement cb : driver.findElements(requiredPrivacyCheckboxes)) {
            if (!cb.isSelected()) {
                jsClick(cb);
            }
        }
        click(personalInfoContinueBtn);
        log.info("Completed guest personal information step for {}", email);
        return this;
    }

    public CheckoutPage fillShippingAddress(String street, String city, String state, String zip) {
        waitForVisible(confirmAddressBtn);
        List<WebElement> addrFields = driver.findElements(address1Input);
        if (!addrFields.isEmpty() && addrFields.get(0).isDisplayed()) {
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
        waitForVisible(termsCheckbox);
        List<WebElement> options = driver.findElements(paymentOptions);
        if (!options.isEmpty()) {
            jsClick(options.get(0));
        }
        jsClick(termsCheckbox);
        click(placeOrderBtn);
        waitForVisible(orderReferenceText);
        log.info("Order submitted successfully.");
        return this;
    }

    public String getOrderConfirmationTitle() {
        return getText(orderConfirmationHeader);
    }

    public String getOrderReference() {
        return getText(orderReferenceText).replace("Order reference:", "").trim();
    }
}
