Cypress.Commands.add('getLiveFrameBody', (expectedSelector) => {
  cy.get('body').then(($topBody) => {
    if ($topBody.find('#loadingMessage').length) {
      cy.get('#loadingMessage', { timeout: 30000 }).should('not.be.visible');
    }
  });

  return cy
    .get('iframe#framelive', { timeout: 30000 })
    .should(($iframe) => {
      const doc = $iframe[0].contentDocument;
      expect(doc, 'iframe document').to.exist;
      expect(doc.readyState, 'iframe readyState').to.eq('complete');
      expect(doc.body, 'iframe body').to.exist;
      expect(doc.body.children.length, 'iframe body populated').to.be.greaterThan(0);
      if (expectedSelector) {
        expect(doc.body.querySelector(expectedSelector), `selector ${expectedSelector}`).to.exist;
      }
    })
    .then(($iframe) => cy.wrap($iframe[0].contentDocument.body));
});


