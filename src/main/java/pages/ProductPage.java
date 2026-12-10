package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;

import java.util.List;

public class ProductPage extends BasePage {
    private final By unitPriceMeta = By.cssSelector(".current-price-value");
    private final By quantityInput = By.id("quantity_wanted");
    private final By customizationText = By.cssSelector("textarea.product-message");
    private final By saveCustomizationBtn = By.cssSelector("button[name='submitCustomizedData']");
    private final By customizationAlert = By.cssSelector(".customization-message");
    private final By addToCartBtn = By.cssSelector("button.add-to-cart");
    private final By cartModal = By.id("blockcart-modal");
    private final By modalSubtotal = By.cssSelector("#blockcart-modal .subtotal.value");
    private final By modalProceedCheckoutBtn = By.cssSelector("#blockcart-modal a.btn-primary");

    public double getUnitPrice() {
        String content = waitForVisible(unitPriceMeta).getAttribute("content");
        return Double.parseDouble(content);
    }

    public ProductPage addCustomizationIfPresent(String message) {
        List<WebElement> fields = driver.findElements(customizationText);
        if (!fields.isEmpty() && fields.get(0).isDisplayed()) {
            fields.get(0).clear();
            fields.get(0).sendKeys(message);
            click(saveCustomizationBtn);
            waitForVisible(customizationAlert);
            log.info("Saved product customization: {}", message);
        }
        return this;
    }

    public ProductPage setQuantity(int qty) {
        WebElement input = waitForVisible(quantityInput);
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.chord(Keys.COMMAND, "a"), Keys.BACK_SPACE);
        input.sendKeys(String.valueOf(qty));
        return this;
    }

    public ProductPage addToCart() {
        click(addToCartBtn);
        waitForVisible(cartModal);
        log.info("Product added to cart; confirmation modal displayed.");
        return this;
    }

    public double getModalSubtotal() {
        String raw = getText(modalSubtotal).replaceAll("[^0-9.]", "");
        return Double.parseDouble(raw);
    }

    public CartPage proceedToCartFromModal() {
        click(modalProceedCheckoutBtn);
        return new CartPage();
    }
}