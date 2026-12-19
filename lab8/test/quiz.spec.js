/**
 * End-to-end functional test with Selenium + Chrome.
 *   Terminal 1:  npm start
 *   Terminal 2:  npm run stests
 * Set QUIZ_URL to test a different address (default http://localhost:3000).
 */
const assert = require('assert');
const { Builder, By, until } = require('selenium-webdriver');
const chrome = require('selenium-webdriver/chrome');

const BASE_URL = process.env.QUIZ_URL || 'http://localhost:3000';
const CORRECT = ['Hartford', '4', 'prime', 'Husky', 'useState'];
const radio = (name) =>
  By.xpath(`//label[normalize-space(.)='${name}']/input[@type='radio']`);

describe('Quiz (Selenium end-to-end)', function () {
  let driver;

  before(async function () {
    const options = new chrome.Options().addArguments('--headless=new', '--no-sandbox', '--window-size=1280,900');
    driver = await new Builder().forBrowser('chrome').setChromeOptions(options).build();
  });

  after(async function () {
    if (driver) await driver.quit();
  });

  async function startQuiz() {
    await driver.get(BASE_URL);
    await driver.findElement(By.linkText('Start quiz')).click();
    await driver.wait(until.elementLocated(By.xpath("//h1[text()='My Questions']")), 5000);
  }

  it('shows the home page', async function () {
    await driver.get(BASE_URL);
    const h1 = await driver.findElement(By.css('h1')).getText();
    assert.strictEqual(h1, 'Test your knowledge');
  });

  it('answering everything correctly gives a perfect score', async function () {
    await startQuiz();
    for (const name of CORRECT) await driver.findElement(radio(name)).click();
    await driver.findElement(By.xpath("//button[text()='Done']")).click();
    const score = await driver.wait(until.elementLocated(By.css('[data-testid="score"]')), 5000);
    assert.strictEqual(await score.getText(), `Total score: ${CORRECT.length}/${CORRECT.length}`);
  });

  it('a wrong answer lowers the score and Retake resets the quiz', async function () {
    await startQuiz();
    await driver.findElement(radio('Stamford')).click(); // wrong
    for (const name of CORRECT.slice(1)) await driver.findElement(radio(name)).click();
    await driver.findElement(By.xpath("//button[text()='Done']")).click();
    const score = await driver.wait(until.elementLocated(By.css('[data-testid="score"]')), 5000);
    assert.strictEqual(await score.getText(), `Total score: ${CORRECT.length - 1}/${CORRECT.length}`);

    await driver.findElement(By.xpath("//button[text()='Retake quiz']")).click();
    await driver.wait(until.elementLocated(By.xpath("//h1[text()='My Questions']")), 5000);
    const checked = await driver.findElements(By.css('input[type="radio"]:checked'));
    assert.strictEqual(checked.length, 0);
  });
});
