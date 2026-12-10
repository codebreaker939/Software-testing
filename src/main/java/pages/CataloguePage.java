package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.ArrayList;
import java.util.List;

public class CataloguePage extends BasePage {
    private final By productCards = By.cssSelector(".js-product");
    private final By productTitles = By.cssSelector(".product-title a");
    private final By productPrices = By.cssSelector(".product-price-and-shipping .price");
    private final By sortDropdownBtn = By.cssSelector(".products-sort-order button.select-title");
    private final By sortOptions = By.cssSelector(".products-sort-order .dropdown-menu a");
    private final By firstFacetCheckbox = By.cssSelector("#search_filters section.facet li input[type='checkbox']");
    private final By ajaxOverlay = By.cssSelector(".faceted-overlay");

    public CataloguePage applyFirstAvailableFacet() {
        List<WebElement> facets = driver.findElements(firstFacetCheckbox);
        if (!facets.isEmpty()) {
            WebElement facetLabel = facets.get(0).findElement(By.xpath("./ancestor::label"));
            facetLabel.click();
            waitForAjaxRefresh();
            log.info("Applied catalogue facet filter.");
        }
        return this;
    }

    public CataloguePage sortBy(String optionText) {
        click(sortDropdownBtn);
        for (WebElement option : wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(sortOptions))) {
            if (option.getText().trim().equalsIgnoreCase(optionText)) {
                option.click();
                waitForAjaxRefresh();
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
            String raw = el.getText().replaceAll("[^0-9.]", "");
            if (!raw.isEmpty()) {
                prices.add(Double.parseDouble(raw));
            }
        }
        return prices;
    }

    public ProductPage selectFirstProduct() {
        wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(productTitles)).get(0).click();
        return new ProductPage();
    }

    public ProductPage selectProductContaining(String nameFragment) {
        for (WebElement title : wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(productTitles))) {
            if (title.getText().toLowerCase().contains(nameFragment.toLowerCase())) {
                title.click();
                return new ProductPage();
            }
        }
        return selectFirstProduct();
    }

    private void waitForAjaxRefresh() {
        try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(ajaxOverlay));
        } catch (Exception ignored) {
        }
        wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(productCards));
    }
}