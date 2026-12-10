package tests;

import net.datafaker.Faker;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.CheckoutPage;
import pages.HomePage;
import utils.ExtentManager;

public class GuestCheckoutTest extends BaseTest {

    @Test(groups = {"Order"}, description = "TC-SEL-04: Complete end-to-end Guest Checkout and capture generated Order Reference ID")
    public void verifyGuestEndToEndCheckout() {
        Faker faker = new Faker();
        String email = "guest_" + System.currentTimeMillis() + "@example.com";

        CheckoutPage checkout = new HomePage()
                .openStorefront()
                .searchProduct("Notebook")
                .selectFirstProduct()
                .addToCart()
                .proceedToCartFromModal()
                .proceedToCheckout()
                .fillGuestPersonalInformation(faker.name().firstName(), faker.name().lastName(), email)
                .fillShippingAddress("500 Biscayne Blvd", "Miami", "Florida", "33132")
                .confirmShippingMethod()
                .completePaymentAndPlaceOrder();

        String confirmation = checkout.getOrderConfirmationTitle();
        String orderRef = checkout.getOrderReference();
        ExtentManager.getTest().info("Generated Order Reference: " + orderRef);

        Assert.assertTrue(confirmation.toUpperCase().contains("CONFIRMED"), "Expected order confirmation header.");
        Assert.assertFalse(orderRef.isEmpty(), "Expected non-empty Order Reference ID.");
    }
}