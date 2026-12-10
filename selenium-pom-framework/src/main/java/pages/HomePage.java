package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class HomePage extends BasePage {
    private final By searchInput = By.cssSelector("input[name='s']");
    private final By signInLink = By.cssSelector("a[href*='/login']");
    private final By userMenuBtn = By.id("userMenuButton");
    private final By accountLink = By.cssSelector("a[href*='/my-account']");
    private final By signOutLink = By.cssSelector("a[href*='mylogout']");
    private final By cartLink = By.cssSelector("a[href*='/cart']");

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
        try {
            wait.until(ExpectedConditions.stalenessOf(input));
        } catch (Exception ignored) {
        }
        waitForVisible(searchInput);
        return new CataloguePage();
    }

    public AccountPage goToSignIn() {
        click(signInLink);
        return new AccountPage();
    }

    public AccountPage goToMyAccount() {
        clickUserMenuLink(accountLink);
        return new AccountPage();
    }

    public HomePage signOut() {
        clickUserMenuLink(signOutLink);
        waitForVisible(signInLink);
        return this;
    }

    public CartPage openCart() {
        click(cartLink);
        return new CartPage();
    }

    private void clickUserMenuLink(By linkLocator) {
        List<WebElement> menuBtns = driver.findElements(userMenuBtn);
        if (!menuBtns.isEmpty() && menuBtns.get(0).isDisplayed()) {
            click(menuBtns.get(0));
            for (WebElement link : driver.findElements(linkLocator)) {
                if (link.isDisplayed()) {
                    click(link);
                    return;
                }
            }
        }
        jsClick(linkLocator);
    }
}
