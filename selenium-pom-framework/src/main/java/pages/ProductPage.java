package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class ProductPage extends BasePage {
    private final By unitPrice = By.cssSelector(".product__price");
    private final By quantityInput = By.id("quantity_wanted");
    private final By customizationText = By.cssSelector("textarea.product-message");
    private final By saveCustomizationBtn = By.cssSelector("button[name='submitCustomizedData']");
    private final By savedCustomizationField = By.cssSelector(".product-customization__field");
    private final By addToCartBtn = By.cssSelector("button.product__add-to-cart-button[data-button-action='add-to-cart']");
    private final By cartModal = By.cssSelector(".modal.show");
    private final By modalSubtotal = By.cssSelector(".modal.show .subtotals.value");
    private final By modalProceedCheckoutBtn = By.cssSelector(".modal.show a[href*='cart']");

    public double getUnitPrice() {
        return parsePrice(getText(unitPrice));
    }

    public ProductPage addCustomizationIfPresent(String message) {
        List<WebElement> fields = driver.findElements(customizationText);
        if (!fields.isEmpty() && fields.get(0).isDisplayed()) {
            type(customizationText, message);
            click(saveCustomizationBtn);
            waitForVisible(savedCustomizationField);
            waitForClickable(addToCartBtn);
            log.info("Saved product customization: {}", message);
        }
        return this;
    }

    public ProductPage setQuantity(int qty) {
        setValue(quantityInput, String.valueOf(qty));
        return this;
    }

    public ProductPage addToCart() {
        wait.until(d -> "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
        click(addToCartBtn);
        try {
            new WebDriverWait(driver, Duration.ofSeconds(6))
                    .until(ExpectedConditions.visibilityOfElementLocated(cartModal));
        } catch (TimeoutException e) {
            log.warn("Cart modal did not open after initial click; retrying add-to-cart via JS click.");
            jsClick(addToCartBtn);
            waitForVisible(cartModal);
        }
        log.info("Product added to cart; confirmation modal displayed.");
        return this;
    }

    public double getModalSubtotal() {
        return parsePrice(getText(modalSubtotal));
    }

    public CartPage proceedToCartFromModal() {
        click(modalProceedCheckoutBtn);
        return new CartPage();
    }
}
