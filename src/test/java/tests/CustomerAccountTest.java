package tests;

import net.datafaker.Faker;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.AccountPage;
import pages.HomePage;
import utils.ExtentManager;

public class CustomerAccountTest extends BaseTest {

    @Test(groups = {"Customer"}, description = "TC-SEL-03: Register dynamic customer account, save address, and verify persistence after re-login")
    public void verifyCustomerRegistrationAndAddressPersistence() {
        Faker faker = new Faker();
        String firstName = faker.name().firstName();
        String lastName = faker.name().lastName();
        String email = "qa_" + System.currentTimeMillis() + "@example.com";
        String password = "Qa@" + System.currentTimeMillis();

        HomePage home = new HomePage()
                .openStorefront()
                .goToSignIn()
                .registerNewCustomer(firstName, lastName, email, password);

        AccountPage account = home.goToMyAccount()
                .addAddress("120 Brickell Ave", "Miami", "Florida", "33101");

        home.signOut()
                .goToSignIn()
                .login(email, password);

        String savedAddress = home.goToMyAccount().getSavedAddressesText();
        ExtentManager.getTest().info("Verified persisted address for " + email + ": " + savedAddress);

        Assert.assertTrue(savedAddress.contains("120 Brickell Ave") && savedAddress.contains("Miami"),
                "Saved address did not persist across logout/login.");
    }
}