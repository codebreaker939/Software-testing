describe('PrestaShop 9.2.1 Hummingbird - Cart XHR, Promo Error & Checkout Validation', () => {
  it('intercepts add-to-cart XHR, validates invalid promo code rejection, and checks empty checkout validation', () => {
    cy.visit('/#/en/front');

    // 1. Search "Hummingbird" inside #framelive and open the first product
    cy.getLiveFrameBody("input[name='s']")
      .find("input[name='s']")
      .should('be.visible')
      .clear()
      .type('Hummingbird{enter}');

    cy.get('iframe#framelive').should(($iframe) => {
      expect($iframe[0].contentWindow.location.href).to.include('search');
    });

    cy.getLiveFrameBody("article.product-miniature a[href*='.html']")
      .find("article.product-miniature a[href*='.html']")
      .should('have.length.greaterThan', 0)
      .first()
      .click({ force: true });

    // 2. Intercept POST **/*cart* and add product to cart
    cy.intercept('POST', '**/*cart*').as('addToCart');

    cy.getLiveFrameBody("button.product__add-to-cart-button[data-button-action='add-to-cart']")
      .find("button.product__add-to-cart-button[data-button-action='add-to-cart']")
      .should('be.visible')
      .and('not.be.disabled')
      .scrollIntoView()
      .click({ force: true });

    cy.wait('@addToCart').its('response.statusCode').should('eq', 200);

    // 3. Open cart from modal and validate invalid promo code rejection
    cy.getLiveFrameBody(".modal.show a[href*='cart']")
      .find(".modal.show a[href*='cart']")
      .should('be.visible')
      .click({ force: true });

    cy.getLiveFrameBody('.cart-summary__totals').then(($body) => {
      const hasPromoToggle = $body.find("button[data-bs-target='#promo-code']").length > 0;
      if (hasPromoToggle) {
        if (!$body.find('#promo-code.show').length) {
          cy.wrap($body).find("button[data-bs-target='#promo-code']").click({ force: true });
        }
        cy.getLiveFrameBody("#promo-code input[name='discount_name']")
          .find("#promo-code input[name='discount_name']")
          .should('be.visible')
          .clear()
          .type('INVALID_PROMO_2026');
        cy.getLiveFrameBody("#promo-code button[type='submit']")
          .find("#promo-code button[type='submit']")
          .click({ force: true });
        cy.getLiveFrameBody('.cart-voucher__error, .alert-danger')
          .find('.cart-voucher__error, .alert-danger')
          .should('be.visible');
      } else {
        // Fresh ephemeral PrestaShop demo has 0 active cart rules (vouchers block hidden);
        // verify server-side rejection against /cart and confirm no discount is applied
        cy.get('iframe#framelive').then(($iframe) => {
          const origin = $iframe[0].contentWindow.location.origin;
          const token = $iframe[0].contentWindow.prestashop?.static_token || '';
          cy.request({
            method: 'POST',
            url: `${origin}/cart`,
            form: true,
            headers: { 'X-Requested-With': 'XMLHttpRequest', Accept: 'application/json' },
            body: { ajax: 1, addDiscount: 1, discount_name: 'INVALID_PROMO_2026', token },
          }).then((resp) => {
            expect(resp.status).to.eq(200);
            expect(JSON.stringify(resp.body)).to.not.include('INVALID_PROMO_2026');
          });
        });
        cy.getLiveFrameBody('.cart-summary__totals')
          .find('.cart-voucher__value')
          .should('not.exist');
      }
    });

    // 4. Proceed to checkout, submit empty form, and assert HTML5 :invalid on firstname
    cy.getLiveFrameBody(".cart-summary__actions a[href*='order']")
      .find(".cart-summary__actions a[href*='order']")
      .should('be.visible')
      .click({ force: true });

    cy.getLiveFrameBody("#customer-form button[name='continue']")
      .find("#customer-form button[name='continue']")
      .should('be.visible')
      .scrollIntoView()
      .click({ force: true });

    cy.getLiveFrameBody("#customer-form input[name='firstname']")
      .find("#customer-form input[name='firstname']")
      .should('match', ':invalid');
  });
});
