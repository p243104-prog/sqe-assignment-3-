const { Builder, By, until } = require('selenium-webdriver');
const assert = require('assert');
const fs = require('fs');

const BASE_URL = 'http://localhost:8080/app';

async function saveScreenshot(driver, filename) {
    const image = await driver.takeScreenshot();
    fs.writeFileSync(filename, image, 'base64');
    console.log(`   [Screenshot saved]: ${filename}`);
}

async function runAllTests() {
    let driver = await new Builder().forBrowser('chrome').build();
    let passed = 0;
    let failed = 0;

    try {
        // =========================================================================
        // TEST 1 (Negative): TC-10 - Invalid Login Credentials
        // =========================================================================
        console.log('\nRunning TC-10: Negative Login Test...');
        try {
            await driver.get(`${BASE_URL}/login`);
            const emailInput = await driver.wait(until.elementLocated(By.id('l-email')), 5000);
            await emailInput.sendKeys('demo@voyara.travel');
            await driver.findElement(By.id('l-pass')).sendKeys('WrongPassword123');
            await driver.findElement(By.css('form[action="/login"] button[type="submit"]')).click();

            const errorAlert = await driver.wait(until.elementLocated(By.css('.alert.alert-error')), 5000);
            const alertText = await errorAlert.getText();
            assert.ok(alertText.includes('Wrong email or password'), `Unexpected error message: ${alertText}`);

            await saveScreenshot(driver, 'TC10_negative_login.png');
            console.log('   [PASS] TC-10: Error alert displayed for invalid credentials.');
            passed++;
        } catch (err) {
            console.error('   [FAIL] TC-10:', err.message);
            await saveScreenshot(driver, 'TC10_FAILED.png');
            failed++;
        }

        // =========================================================================
        // TEST 2 (Positive): TC-08 - Valid Customer Login
        // =========================================================================
        console.log('\nRunning TC-08: Positive Customer Login Test...');
        try {
            await driver.get(`${BASE_URL}/login`);
            const emailInput = await driver.wait(until.elementLocated(By.id('l-email')), 5000);
            await emailInput.clear();
            await emailInput.sendKeys('demo@voyara.travel');
            await driver.findElement(By.id('l-pass')).sendKeys('Voyara#Demo2025');
            await driver.findElement(By.css('form[action="/login"] button[type="submit"]')).click();

            await driver.wait(until.urlContains('/account'), 5000);
            const currentUrl = await driver.getCurrentUrl();
            assert.ok(currentUrl.includes('/account'), `Expected redirect to /account, got ${currentUrl}`);

            await saveScreenshot(driver, 'TC08_positive_login.png');
            console.log('   [PASS] TC-08: Redirected to /account successfully.');
            passed++;
        } catch (err) {
            console.error('   [FAIL] TC-08:', err.message);
            await saveScreenshot(driver, 'TC08_FAILED.png');
            failed++;
        }

        // =========================================================================
        // TEST 3 (Positive + Search Interaction): TC-13 / TC-14 - Package Search
        // =========================================================================
        console.log('\nRunning TC-13: Package Search & Filter Test...');
        try {
            await driver.get(`${BASE_URL}/packages`);
            const searchBox = await driver.wait(until.elementLocated(By.id('f-q')), 5000);
            await searchBox.sendKeys('Kyoto');
            await driver.findElement(By.css('form.filter-bar button[type="submit"]')).click();

            const resultCount = await driver.wait(until.elementLocated(By.css('.result-count')), 5000);
            const text = await resultCount.getText();
            assert.ok(text.includes('journeys found'), `Unexpected result count text: ${text}`);

            await saveScreenshot(driver, 'TC13_package_search.png');
            console.log(`   [PASS] TC-13: Package search completed (${text}).`);
            passed++;
        } catch (err) {
            console.error('   [FAIL] TC-13:', err.message);
            await saveScreenshot(driver, 'TC13_FAILED.png');
            failed++;
        }

        // =========================================================================
        // TEST 4 (Negative): TC-02 - Duplicate Email Registration
        // =========================================================================
        console.log('\nRunning TC-02: Duplicate Email Registration Test...');
        try {
            await driver.get(`${BASE_URL}/register`);
            const nameInput = await driver.wait(until.elementLocated(By.id('r-name')), 5000);
            await nameInput.sendKeys('Alex Demo');
            await driver.findElement(By.id('r-email')).sendKeys('demo@voyara.travel');
            await driver.findElement(By.id('r-pass')).sendKeys('Password#123');
            await driver.findElement(By.id('r-pass2')).sendKeys('Password#123');
            await driver.findElement(By.css('form[action="/register"] button[type="submit"]')).click();

            const errorAlert = await driver.wait(until.elementLocated(By.css('.alert.alert-error')), 5000);
            const errText = await errorAlert.getText();
            assert.ok(errText.includes('already exists'), `Unexpected error text: ${errText}`);

            await saveScreenshot(driver, 'TC02_duplicate_register.png');
            console.log('   [PASS] TC-02: Duplicate email properly blocked.');
            passed++;
        } catch (err) {
            console.error('   [FAIL] TC-02:', err.message);
            await saveScreenshot(driver, 'TC02_FAILED.png');
            failed++;
        }

    } finally {
        await driver.quit();
        console.log(`\n========================================`);
        console.log(`SUMMARY: ${passed} Passed | ${failed} Failed`);
        console.log(`========================================`);
    }
}

runAllTests();
