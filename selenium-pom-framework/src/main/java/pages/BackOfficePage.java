package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class BackOfficePage extends BasePage {
    private final By liveIframe = By.id("framelive");
    private final By exploreBackOfficeBtn = By.cssSelector("a.btn-explore-bo");
    private final By adminLoginBtn = By.id("submit_login");
    private final By catalogMenu = By.cssSelector("#subtab-AdminCatalog > a");
    private final By discountsSubMenu = By.cssSelector("#subtab-AdminParentCartRules > a");
    private final By addCartRuleBtn = By.cssSelector("#page-header-desc-cart_rule-new_cart_rule, a[href*='addcart_rule']");
    private final By ruleCodeInput = By.id("code");
    private final By actionsTab = By.id("cart_rule_link_actions");
    private final By percentDiscountRadio = By.id("apply_discount_percent");
    private final By reductionPercentInput = By.id("reduction_percent");
    private final By saveRuleBtn = By.id("desc-cart_rule-save");
    private final By successAlert = By.cssSelector(".alert-success:not(.hide)");

    public BackOfficePage openBackOffice() {
        switchToTopWrapper();
        click(exploreBackOfficeBtn);
        wait.until(d -> {
            String src = d.findElement(liveIframe).getDomAttribute("src");
            return src != null && src.contains("admin");
        });
        switchToLiveFrame();
        wait.until(ExpectedConditions.or(
                ExpectedConditions.presenceOfElementLocated(adminLoginBtn),
                ExpectedConditions.presenceOfElementLocated(catalogMenu)));
        List<WebElement> loginBtns = driver.findElements(adminLoginBtn);
        if (!loginBtns.isEmpty() && loginBtns.get(0).isDisplayed()) {
            click(loginBtns.get(0));
        }
        wait.until(ExpectedConditions.presenceOfElementLocated(catalogMenu));
        log.info("Authenticated into PrestaShop Back Office.");
        return this;
    }

    public BackOfficePage createPercentageVoucher(String ruleName, String promoCode, String percent) {
        jsClick(catalogMenu);
        jsClick(discountsSubMenu);
        jsClick(addCartRuleBtn);

        waitForVisible(ruleCodeInput);
        ((JavascriptExecutor) driver).executeScript(
                "document.querySelectorAll('input[id^=\"name_\"]').forEach(i => i.value = arguments[0]);",
                ruleName);
        setValue(ruleCodeInput, promoCode);

        jsClick(actionsTab);
        waitForVisible(percentDiscountRadio);
        jsClick(percentDiscountRadio);
        setValue(reductionPercentInput, percent);

        jsClick(saveRuleBtn);
        waitForVisible(successAlert);
        log.info("Created Back-Office promo code {} ({}% off)", promoCode, percent);
        return this;
    }

    public HomePage returnToFrontOffice() {
        String shopOrigin = (String) ((JavascriptExecutor) driver).executeScript("return window.location.origin;");
        switchToTopWrapper();
        ((JavascriptExecutor) driver).executeScript(
                "document.getElementById('framelive').src = arguments[0] + '/';", shopOrigin);
        wait.until(d -> {
            String src = d.findElement(liveIframe).getDomAttribute("src");
            return src != null && !src.contains("admin");
        });
        switchToLiveFrame();
        waitForVisible(By.cssSelector("input[name='s']"));
        log.info("Returned to Front Office at {}", shopOrigin);
        return new HomePage();
    }
}
