package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;

import java.util.List;

public class BackOfficePage extends BasePage {
    private final By exploreBackOfficeBtn = By.xpath("//a[contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'back office')]");
    private final By exploreFrontOfficeBtn = By.xpath("//a[contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'front office')]");
    private final By adminLoginBtn = By.id("submit_login");
    private final By catalogMenu = By.id("subtab-AdminCatalog");
    private final By discountsSubMenu = By.id("subtab-AdminParentCartRules");
    private final By addCartRuleBtn = By.id("page-header-desc-cart_rule-new_cart_rule");
    private final By ruleNameInput = By.id("name_1");
    private final By ruleCodeInput = By.id("code");
    private final By actionsTab = By.id("cart_rule_link_actions");
    private final By percentDiscountRadio = By.id("apply_discount_percent");
    private final By reductionPercentInput = By.id("reduction_percent");
    private final By saveRuleBtn = By.id("desc-cart_rule-save");
    private final By successAlert = By.cssSelector(".alert-success");

    public BackOfficePage openBackOffice() {
        switchToTopWrapper();
        click(exploreBackOfficeBtn);
        switchToLiveFrame();
        List<WebElement> loginBtns = driver.findElements(adminLoginBtn);
        if (!loginBtns.isEmpty() && loginBtns.get(0).isDisplayed()) {
            loginBtns.get(0).click();
        }
        waitForVisible(catalogMenu);
        log.info("Authenticated into PrestaShop Back Office.");
        return this;
    }

    public BackOfficePage createPercentageVoucher(String ruleName, String promoCode, String percent) {
        click(catalogMenu);
        click(discountsSubMenu);
        click(addCartRuleBtn);
        type(ruleNameInput, ruleName);
        type(ruleCodeInput, promoCode);

        click(actionsTab);
        WebElement radio = waitForVisible(percentDiscountRadio);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", radio);
        type(reductionPercentInput, percent);

        click(saveRuleBtn);
        waitForVisible(successAlert);
        log.info("Created Back-Office promo code {} ({}% off)", promoCode, percent);
        return this;
    }

    public HomePage returnToFrontOffice() {
        switchToTopWrapper();
        click(exploreFrontOfficeBtn);
        return new HomePage().openStorefront();
    }
}