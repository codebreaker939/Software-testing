package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;

public class HomePage extends BasePage {
    private final By searchInput = By.cssSelector("input[name='s']");
    private final By signInLink = By.cssSelector("#_desktop_user_info a");
    private final By accountLink = By.cssSelector("#_desktop_user_info a.account");
    private final By signOutLink = By.cssSelector("#_desktop_user_info a.logout");
    private final By cartLink = By.cssSelector("#_desktop_cart a");

    public HomePage openStorefront() {
        switchToLiveFrame();
        waitForVisible(searchInput);
        return this;
    }

    public CataloguePage searchProduct(String keyword) {
        log.info("Searching product: {}", keyword);
        WebElement input = waitForVisible(searchInput);
        input.clear();
        input.sendKeys(keyword, Keys.ENTER);
        return new CataloguePage();
    }

    public AccountPage goToSignIn() {
        click(signInLink);
        return new AccountPage();
    }

    public AccountPage goToMyAccount() {
        click(accountLink);
        return new AccountPage();
    }

    public HomePage signOut() {
        click(signOutLink);
        waitForVisible(signInLink);
        return this;
    }

    public CartPage openCart() {
        click(cartLink);
        return new CartPage();
    }
}