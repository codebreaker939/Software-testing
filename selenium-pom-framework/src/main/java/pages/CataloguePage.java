package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.ArrayList;
import java.util.List;

public class CataloguePage extends BasePage {
    private final By productCards = By.cssSelector("article.product-miniature");
    private final By productLinks = By.cssSelector("article.product-miniature a[href*='.html']");
    private final By productPrices = By.cssSelector(".product-miniature__price");
    private final By sortDropdownBtn = By.cssSelector("button#sort_dropdown_button");
    private final By sortOptions = By.cssSelector("button#sort_dropdown_button + .dropdown-menu a");
    private final By firstFacetCheckbox = By.cssSelector("#search_filters input[type='checkbox']");
    private final By ajaxOverlay = By.cssSelector(".faceted-overlay, .js-page-loader:not(.d-none)");

    public CataloguePage applyFirstAvailableFacet() {
        wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(productCards));
        List<WebElement> facets = driver.findElements(firstFacetCheckbox);
        if (!facets.isEmpty()) {
            WebElement firstCard = driver.findElements(productCards).get(0);
            WebElement checkbox = facets.get(0);
            List<WebElement> labels = checkbox.findElements(By.xpath("./ancestor::label"));
            if (!labels.isEmpty()) {
                click(labels.get(0));
            } else {
                jsClick(checkbox);
            }
            waitForAjaxRefresh(firstCard);
            log.info("Applied catalogue facet filter.");
        }
        return this;
    }

    public CataloguePage sortBy(String optionText) {
        wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(productCards));
        WebElement previousCard = driver.findElements(productCards).get(0);
        click(sortDropdownBtn);
        for (WebElement option : wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(sortOptions))) {
            if (option.getText().trim().equalsIgnoreCase(optionText)) {
                click(option);
                waitForAjaxRefresh(previousCard);
                wait.until(d -> d.findElement(sortDropdownBtn).getText().trim().equalsIgnoreCase(optionText));
                log.info("Sorted catalogue by: {}", optionText);
                break;
            }
        }
        return this;
    }

    public List<Double> getDisplayedProductPrices() {
        wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(productCards));
        List<Double> prices = new ArrayList<>();
        for (WebElement el : driver.findElements(productPrices)) {
            try {
                String raw = el.getText().trim();
                if (!raw.isEmpty()) {
                    prices.add(parsePrice(raw));
                }
            } catch (StaleElementReferenceException ignored) {
                return getDisplayedProductPrices();
            }
        }
        return prices;
    }

    public ProductPage selectFirstProduct() {
        click(wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(productLinks)).get(0));
        return new ProductPage();
    }

    public ProductPage selectProductContaining(String nameFragment) {
        for (WebElement card : wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(productCards))) {
            if (card.getText().toLowerCase().contains(nameFragment.toLowerCase())) {
                click(card.findElement(By.cssSelector("a[href*='.html']")));
                return new ProductPage();
            }
        }
        return selectFirstProduct();
    }

    private void waitForAjaxRefresh(WebElement previousCard) {
        try {
            wait.until(ExpectedConditions.stalenessOf(previousCard));
        } catch (Exception ignored) {
        }
        try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(ajaxOverlay));
        } catch (Exception ignored) {
        }
        wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(productCards));
    }
}
