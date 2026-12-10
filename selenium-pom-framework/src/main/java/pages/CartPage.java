package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class CartPage extends BasePage {
    private final By cartItems = By.cssSelector(".cart__item, .js-cart-item, .cart-summary__product");
    private final By cartTotal = By.cssSelector(".cart-summary__total .cart-summary__value");
    private final By promoToggleBtn = By.cssSelector("button[data-bs-target='#promo-code']");
    private final By promoExpanded = By.cssSelector("#promo-code.show");
    private final By promoInput = By.cssSelector("#promo-code input[name='discount_name']");
    private final By promoSubmitBtn = By.cssSelector("#promo-code button[type='submit']");
    private final By discountLineValue = By.cssSelector(".cart-voucher__value, #cart-subtotal-discount .cart-summary__value");
    private final By proceedToCheckoutBtn = By.cssSelector(".cart-summary__actions a[href*='order']");

    public int getCartItemCount() {
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(cartItems)).size();
    }

    public double getCartTotal() {
        return parsePrice(getText(cartTotal));
    }

    public CartPage applyPromoCode(String code) {
        WebElement previousTotal = waitForVisible(cartTotal);
        if (driver.findElements(promoExpanded).isEmpty()) {
            click(promoToggleBtn);
            waitForVisible(promoExpanded);
        }
        type(promoInput, code);
        click(promoSubmitBtn);
        try {
            wait.until(ExpectedConditions.stalenessOf(previousTotal));
        } catch (Exception ignored) {
        }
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
