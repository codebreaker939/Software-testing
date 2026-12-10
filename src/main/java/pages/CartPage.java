package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class CartPage extends BasePage {
    private final By cartItems = By.cssSelector(".cart-item");
    private final By cartTotal = By.cssSelector(".cart-total .value");
    private final By promoToggleLink = By.cssSelector(".promo-code-button a");
    private final By promoInput = By.cssSelector("input[name='discount_name']");
    private final By promoSubmitBtn = By.cssSelector("#promo-code button[type='submit']");
    private final By discountLineValue = By.cssSelector(".cart-summary-line.cart-discount .value");
    private final By proceedToCheckoutBtn = By.cssSelector(".checkout a.btn-primary");

    public int getCartItemCount() {
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(cartItems)).size();
    }

    public double getCartTotal() {
        String raw = getText(cartTotal).replaceAll("[^0-9.]", "");
        return Double.parseDouble(raw);
    }

    public CartPage applyPromoCode(String code) {
        if (!driver.findElements(promoToggleLink).isEmpty() && driver.findElement(promoToggleLink).isDisplayed()) {
            click(promoToggleLink);
        }
        type(promoInput, code);
        click(promoSubmitBtn);
        waitForVisible(discountLineValue);
        log.info("Applied promo code: {}", code);
        return this;
    }

    public boolean isDiscountApplied() {
        return !driver.findElements(discountLineValue).isEmpty();
    }

    public CheckoutPage proceedToCheckout() {
        click(proceedToCheckoutBtn);
        return new CheckoutPage();
    }
}