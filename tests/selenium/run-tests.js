const { Builder, By, until } = require('selenium-webdriver');
const fs = require('fs');
const path = require('path');

const BASE_URL = 'http://localhost:8080/app';
const SCREENSHOT_DIR = path.join(__dirname, 'screenshots');
if (!fs.existsSync(SCREENSHOT_DIR)) fs.mkdirSync(SCREENSHOT_DIR, { recursive: true });

async function saveScreenshot(driver, name) {
  const image = await driver.takeScreenshot();
  fs.writeFileSync(path.join(SCREENSHOT_DIR, `${name}.png`), image, 'base64');
}

(async function runVoyaraSuite() {
  const driver = await new Builder().forBrowser('chrome').build();
  let passed = 0;
  let failed = 0;

  try {
    console.log('=== Starting Voyara Travel Agency Selenium Suite ===');

    // TC-SEL-01 (Positive): Navigate & Filter Packages Catalog
    try {
      await driver.get(`${BASE_URL}/packages`);
      const searchBox = await driver.wait(until.elementLocated(By.id('f-q')), 5000);
      await searchBox.sendKeys('Bali');
      await driver.findElement(By.css('form.filter-bar button[type="submit"]')).click();
      await driver.wait(until.urlContains('q=Bali'), 5000);
      const countText = await driver.wait(until.elementLocated(By.css('.result-count')), 5000).getText();
      console.log('[PASS] TC-SEL-01 Package Search:', countText);
      await saveScreenshot(driver, 'TC-SEL-01-package-search');
      passed++;
    } catch (err) {
      console.error('[FAIL] TC-SEL-01:', err.message);
      failed++;
    }

    // TC-SEL-02 (Negative): Invalid Login Credentials
    try {
      await driver.get(`${BASE_URL}/login`);
      const emailField = await driver.wait(until.elementLocated(By.id('l-email')), 5000);
      await emailField.sendKeys('wrong.user@voyara.travel');
      await driver.findElement(By.id('l-pass')).sendKeys('WrongPass#999');
      await driver.findElement(By.css('form button[type="submit"]')).click();
      await driver.wait(until.urlContains('/login?error'), 5000);
      const alertText = await driver.wait(until.elementLocated(By.css('.alert-error')), 5000).getText();
      console.log('[PASS] TC-SEL-02 Negative Login Rejected:', alertText);
      await saveScreenshot(driver, 'TC-SEL-02-invalid-login');
      passed++;
    } catch (err) {
      console.error('[FAIL] TC-SEL-02:', err.message);
      failed++;
    }

    // TC-SEL-03 (Positive): Valid Customer Login & Dashboard Verification
    try {
      await driver.get(`${BASE_URL}/login`);
      const emailField = await driver.wait(until.elementLocated(By.id('l-email')), 5000);
      await emailField.clear();
      await emailField.sendKeys('demo@voyara.travel');
      await driver.findElement(By.id('l-pass')).sendKeys('Voyara#Demo2025');
      await driver.findElement(By.css('form button[type="submit"]')).click();
      await driver.wait(until.urlContains('/account'), 5000);
      console.log('[PASS] TC-SEL-03 Customer Login Dashboard:', await driver.getCurrentUrl());
      await saveScreenshot(driver, 'TC-SEL-03-customer-dashboard');
      passed++;
    } catch (err) {
      console.error('[FAIL] TC-SEL-03:', err.message);
      failed++;
    }

    // TC-SEL-04 (Positive): New User Registration Flow
    try {
      await driver.get(`${BASE_URL}/register`);
      const nameInput = await driver.wait(until.elementLocated(By.id('r-name')), 5000);
      const uniqueEmail = `sqe_${Date.now()}@voyara.travel`;
      await nameInput.sendKeys('SQE Automated Tester');
      await driver.findElement(By.id('r-email')).sendKeys(uniqueEmail);
      await driver.findElement(By.id('r-phone')).sendKeys('+923001234567');
      await driver.findElement(By.id('r-pass')).sendKeys('Voyara#Test2026');
      await driver.findElement(By.id('r-pass2')).sendKeys('Voyara#Test2026');
      await driver.findElement(By.css('form button[type="submit"]')).click();
      await driver.wait(until.urlContains('/login'), 5000);
      console.log('[PASS] TC-SEL-04 Registration Succeeded:', uniqueEmail);
      await saveScreenshot(driver, 'TC-SEL-04-register-success');
      passed++;
    } catch (err) {
      console.error('[FAIL] TC-SEL-04:', err.message);
      failed++;
    }
  } finally {
    console.log(`=== Execution Summary: ${passed} Passed, ${failed} Failed ===`);
    await driver.quit();
  }
})();
