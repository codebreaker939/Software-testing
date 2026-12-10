const { defineConfig } = require('cypress');

module.exports = defineConfig({
  e2e: {
    baseUrl: 'https://demo.prestashop.com',
    chromeWebSecurity: false,
    defaultCommandTimeout: 25000,
    pageLoadTimeout: 60000,
    viewportWidth: 1440,
    viewportHeight: 900,
    video: false,
    setupNodeEvents(on, config) {},
  },
});

