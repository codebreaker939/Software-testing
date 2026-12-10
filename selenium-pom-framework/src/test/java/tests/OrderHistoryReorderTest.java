package tests;

import net.datafaker.Faker;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AccountPage;
import pages.CartPage;
import pages.CheckoutPage;
import pages.HomePage;
import utils.ExtentManager;

public class OrderHistoryReorderTest extends BaseTest {

    @Test(groups = {"Order", "Customer"}, description = "TC-SEL-05: Place order as registered user, verify in Order History, and execute Reorder")
    public void verifyOrderHistoryAndReorderWorkflow() {
        Faker faker = new Faker();
        String email = "buyer_" + System.currentTimeMillis() + "@example.com";
        String password = "Qa@" + System.currentTimeMillis();

        HomePage home = new HomePage()
                .openStorefront()
                .goToSignIn()
                .registerNewCustomer(faker.name().firstName(), faker.name().lastName(), email, password);

        CheckoutPage checkout = home.searchProduct("Hummingbird")
                .selectFirstProduct()
                .addToCart()
                .proceedToCartFromModal()
                .proceedToCheckout()
                .fillShippingAddress("701 Brickell Ave", "Miami", "Florida", "33131")
                .confirmShippingMethod()
                .completePaymentAndPlaceOrder();

        String orderRef = checkout.getOrderReference();
        AccountPage account = home.goToMyAccount().openOrderHistory();

        Assert.assertTrue(account.hasOrderReference(orderRef), "Order reference not found in Order History: " + orderRef);

        CartPage reorderedCart = account.reorderFirstOrder();
        ExtentManager.getTest().info("Reordered order " + orderRef + "; cart items: " + reorderedCart.getCartItemCount());
        Assert.assertTrue(reorderedCart.getCartItemCount() >= 1, "Expected cart to be repopulated on reorder.");
    }
}