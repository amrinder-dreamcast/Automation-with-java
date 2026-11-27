package AGDMtest;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class SHRM {

	private static final String EVENT_URL = "https://tktplz.events/gjdhk0-shrm-mena-2026";
	private static final int DEFAULT_START = 101;
	private static final int DEFAULT_END = 200;

	public static void main(String[] args) {
		int startIndex = DEFAULT_START;
		int endIndex = DEFAULT_END;

		if (args.length >= 1) {
			startIndex = Integer.parseInt(args[0]);
		}
		if (args.length >= 2) {
			endIndex = Integer.parseInt(args[1]);
		}

		ChromeOptions options = new ChromeOptions();
		options.addArguments("--start-maximized");
		options.addArguments("--remote-allow-origins=*");

		WebDriver driver = new ChromeDriver(options);
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(25));
		JavascriptExecutor js = (JavascriptExecutor) driver;

		int successCount = 0;
		int failCount = 0;

		try {
			for (int i = startIndex; i <= endIndex; i++) {
				boolean registered = false;
				for (int attempt = 1; attempt <= 2 && !registered; attempt++) {
					try {
						registerVisitor(driver, wait, js, i);
						registered = true;
						successCount++;
					} catch (Exception e) {
						System.err.println("[Attempt " + attempt + "] Failed for index " + i + ": " + e.getMessage());
						if (attempt == 2) {
							failCount++;
						}
					}
				}
			}
		} finally {
			System.out.println("==============================================");
			System.out.println("Finished SHRM Visitor Registration run.");
			System.out.println("Succeeded: " + successCount + ", Failed: " + failCount);
			System.out.println("==============================================");
			driver.quit();
		}
	}

	private static void registerVisitor(WebDriver driver, WebDriverWait wait, JavascriptExecutor js, int index)
			throws InterruptedException {
		String firstName = "Amrinder" + index;
		String lastName = "Singh";
		String email = "amrinder+" + index + "@dreamcast.co";
		String phone = "9876540" + String.format("%03d", index);
		String company = "Dreamcast";
		String designation = "QA";
		String address = "123 Tech Park, Jaipur";
		String zipCode = "302001";

		System.out.println("----------------------------------------------");
		System.out.println("Registering #" + index + ": " + firstName + " | " + email);

		// 1. Open event page
		driver.get(EVENT_URL);

		// 2. Select Visitor Registration radio option
		WebElement visitorRadio = wait.until(ExpectedConditions.presenceOfElementLocated(
				By.xpath("//*[normalize-space()='Visitor Registration']/ancestor::div[.//input[@type='radio']][1]//input[@type='radio']")));
		scrollToCenter(js, visitorRadio);
		if (!visitorRadio.isSelected()) {
			clickRobust(js, visitorRadio);
		}

		// 3. Click Register button
		WebElement registerBtn = wait.until(ExpectedConditions.elementToBeClickable(
				By.cssSelector("button.reg-button")));
		scrollToCenter(js, registerBtn);
		clickRobust(js, registerBtn);

		// 4. Wait for ticket quantity page (/gjeydu) and ensure quantity is 1
		WebElement continueBtn = wait.until(ExpectedConditions.elementToBeClickable(
				By.cssSelector("button.em-order-button")));
		ensureQuantityOne(driver, js);

		// 5. Click Continue to open the attendee registration form
		scrollToCenter(js, continueBtn);
		clickRobust(js, continueBtn);

		// 6. Fill all registration form fields
		WebElement firstNameInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("gjdn0r0")));
		fillInput(js, firstNameInput, firstName);
		fillInput(js, wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("gjdn0s0"))), lastName);
		fillInput(js, wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("gjdn0t0"))), email);
		fillInput(js, wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("gjdn0u0"))), phone);
		fillInput(js, wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("gjdn0v0"))), company);
		fillInput(js, wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("gjdn0w0"))), designation);

		selectDropdownOption(driver, wait, js, "gjdn0x0", "1_100");
		selectDropdownOption(driver, wait, js, "gjdn0y0", "agriculture");
		selectDropdownOption(driver, wait, js, "gjdn0z0", "administration");

		fillInput(js, wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("gjdn100"))), address);

		selectDropdownOption(driver, wait, js, "gjdn120", "India");
		selectDropdownOption(driver, wait, js, "gjdn1l0", "Rajasthan");
		selectDropdownOption(driver, wait, js, "gjdn110", "Jaipur");

		fillInput(js, wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("gjdn130"))), zipCode);

		// 7. Submit the form
		WebElement submitBtn = wait.until(ExpectedConditions.elementToBeClickable(By.id("save0")));
		scrollToCenter(js, submitBtn);
		clickRobust(js, submitBtn);

		// 8. Wait for thank-you confirmation page (auto-redirects for free approval-required ticket)
		wait.until(ExpectedConditions.urlContains("/thankyou"));
		wait.until(ExpectedConditions.visibilityOfElementLocated(
				By.xpath("//*[contains(text(), 'Requested successfully')]")));
		System.out.println("SUCCESS #" + index + ": " + firstName + " (" + email + ") registered.");
	}

	private static void ensureQuantityOne(WebDriver driver, JavascriptExecutor js) throws InterruptedException {
		WebElement plusBtn = driver.findElement(By.cssSelector("button.em-plus-btn"));
		WebElement minusBtn = driver.findElement(By.cssSelector("button.em-minus-btn"));
		WebElement qtyContainer = plusBtn.findElement(By.xpath("./parent::div"));

		int currentQty = parseQuantity(qtyContainer.getText());
		while (currentQty < 1) {
			scrollToCenter(js, plusBtn);
			clickRobust(js, plusBtn);
			Thread.sleep(300);
			currentQty = parseQuantity(qtyContainer.getText());
		}
		while (currentQty > 1) {
			scrollToCenter(js, minusBtn);
			clickRobust(js, minusBtn);
			Thread.sleep(300);
			currentQty = parseQuantity(qtyContainer.getText());
		}
	}

	private static int parseQuantity(String text) {
		String digits = text.replaceAll("[^0-9]", "");
		return digits.isEmpty() ? 0 : Integer.parseInt(digits);
	}

	private static void selectDropdownOption(WebDriver driver, WebDriverWait wait, JavascriptExecutor js,
			String triggerId, String optionText) throws InterruptedException {
		WebElement trigger = wait.until(ExpectedConditions.presenceOfElementLocated(By.id(triggerId)));
		scrollToCenter(js, trigger);
		Thread.sleep(150);
		clickRobust(js, trigger);

		By searchLocator = By.cssSelector("input[placeholder*='Search here']");
		WebElement searchInput = wait.until(ExpectedConditions.visibilityOfElementLocated(searchLocator));
		searchInput.clear();
		searchInput.sendKeys(optionText);
		Thread.sleep(150);

		WebElement popover = searchInput.findElement(By.xpath("./parent::div/parent::div"));
		List<WebElement> buttons = popover.findElements(By.tagName("button"));
		WebElement targetOption = null;
		for (WebElement btn : buttons) {
			if (btn.getText().trim().equalsIgnoreCase(optionText)) {
				targetOption = btn;
				break;
			}
		}
		if (targetOption == null && !buttons.isEmpty()) {
			targetOption = buttons.get(0);
		}
		if (targetOption == null) {
			throw new RuntimeException("Option '" + optionText + "' not found for dropdown #" + triggerId);
		}

		clickRobust(js, targetOption);
		wait.until(ExpectedConditions.invisibilityOfElementLocated(searchLocator));
		Thread.sleep(200);
	}

	private static void fillInput(JavascriptExecutor js, WebElement el, String value) {
		scrollToCenter(js, el);
		el.clear();
		el.sendKeys(value);
	}

	private static void scrollToCenter(JavascriptExecutor js, WebElement el) {
		js.executeScript("arguments[0].scrollIntoView({block:'center'});", el);
	}

	private static void clickRobust(JavascriptExecutor js, WebElement el) {
		try {
			el.click();
		} catch (Exception e) {
			js.executeScript("arguments[0].click();", el);
		}
	}
}
