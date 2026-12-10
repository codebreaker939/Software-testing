package tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import pages.BackOfficePage;
import pages.CartPage;
import pages.HomePage;
import utils.ExtentManager;

public class BackOfficePromoTest extends BaseTest {

    @Test(groups = {"Admin", "Order"}, description = "TC-SEL-06: Create 10% Cart Rule in Back Office and redeem voucher in Front Office cart")
    public void verifyBackOfficeVoucherCreationAndRedemption() {
        String promoCode = "QA10_" + (System.currentTimeMillis() % 10000);

        HomePage home = new HomePage().openStorefront();
        home = new BackOfficePage()
                .openBackOffice()
                .createPercentageVoucher("QA 10 Percent Off", promoCode, "10")
                .returnToFrontOffice();

        CartPage cart = home.searchProduct("Hummingbird")
                .selectFirstProduct()
                .addToCart()
                .proceedToCartFromModal();

        double totalBefore = cart.getCartTotal();
        cart.applyPromoCode(promoCode);
        double totalAfter = cart.getCartTotal();

        ExtentManager.getTest().info(String.format("Voucher %s | Before: %.2f | After: %.2f", promoCode, totalBefore, totalAfter));
        Assert.assertTrue(cart.isDiscountApplied(), "Expected discount line item in cart summary.");
        Assert.assertTrue(totalAfter < totalBefore, "Expected cart total to decrease after applying voucher.");
    }
}