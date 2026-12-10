package tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import pages.CataloguePage;
import pages.HomePage;
import utils.ExtentManager;

import java.util.List;

public class CatalogueWorkflowTest extends BaseTest {

    @Test(groups = {"Catalogue"}, description = "TC-SEL-01: Search, apply AJAX facet filter, sort by price low-to-high, and verify ascending order")
    public void verifyCatalogueSearchFilterAndSorting() {
        CataloguePage catalogue = new HomePage()
                .openStorefront()
                .searchProduct("Hummingbird")
                .applyFirstAvailableFacet()
                .sortBy("Price, low to high");

        List<Double> prices = catalogue.getDisplayedProductPrices();
        ExtentManager.getTest().info("Captured sorted prices: " + prices);

        Assert.assertFalse(prices.isEmpty(), "Expected at least one product in filtered search results.");
        for (int i = 0; i < prices.size() - 1; i++) {
            Assert.assertTrue(prices.get(i) <= prices.get(i + 1),
                    "Prices not sorted ascending at index " + i + ": " + prices);
        }
    }
}
