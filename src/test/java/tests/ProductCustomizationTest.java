package tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import pages.HomePage;
import pages.ProductPage;
import utils.ExtentManager;

public class ProductCustomizationTest extends BaseTest {

    @Test(groups = {"Product"}, description = "TC-SEL-02: Customize product text, update quantity, and validate cart modal subtotal calculation")
    public void verifyProductCustomizationAndSubtotalMath() {
        int qty = 2;
        ProductPage productPage = new HomePage()
                .openStorefront()
                .searchProduct("Mug")
                .selectProductContaining("Customizable");

        double unitPrice = productPage.getUnitPrice();
        productPage.addCustomizationIfPresent("QA Automation 2026")
                .setQuantity(qty)
                .addToCart();

        double expectedSubtotal = unitPrice * qty;
        double actualSubtotal = productPage.getModalSubtotal();
        ExtentManager.getTest().info(String.format("Unit: %.2f | Qty: %d | Modal Subtotal: %.2f", unitPrice, qty, actualSubtotal));

        Assert.assertEquals(actualSubtotal, expectedSubtotal, 0.01, "Cart modal subtotal mismatch.");
    }
}