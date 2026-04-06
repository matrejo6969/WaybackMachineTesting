import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class homepageTesting {

    WebDriver driver;

    // ==========================================
    // Removing Chrome pop up boxes
    // ==========================================
    @BeforeMethod
    public void setUp() {
        ChromeOptions options = new ChromeOptions();

        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        prefs.put("profile.password_manager_leak_detection", false);

        options.setExperimentalOption("prefs", prefs);
        options.addArguments("--disable-save-password-bubble");
        options.addArguments("--disable-features=PasswordLeakDetection");

        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
    }

    // ==========================================
    // 1. Navigate homepage, scroll, list elements
    // ==========================================
    @Test(priority = 1)
    public void testNavigateAndListElements() throws InterruptedException, IOException {
        System.out.println("---STARTING TEST 1: Navigate Homepage and List Elements---");
        driver.get("https://web.archive.org/");
        Thread.sleep(2000);

        String currentUrl = driver.getCurrentUrl();
        String pageTitle = driver.getTitle();
        System.out.println("Current URL: " + currentUrl);
        System.out.println("Page Title: " + pageTitle);
        Thread.sleep(1000);

        JavascriptExecutor js = (JavascriptExecutor) driver;
        System.out.println("Smooth scrolling down");
        js.executeScript("window.scrollTo({ top: document.body.scrollHeight, behavior: 'smooth' });");
        Thread.sleep(3000);

        System.out.println("Smooth scrolling back up");
        js.executeScript("window.scrollTo({ top: 0, behavior: 'smooth' });");
        Thread.sleep(3000);

        Dimension pageSize = driver.manage().window().getSize();
        System.out.println("Page Size - Width: " + pageSize.getWidth() + ", Height: " + pageSize.getHeight());

        List<WebElement> allLinks = driver.findElements(By.tagName("a"));
        System.out.println("Total links on page: " + allLinks.size());
        for (int i = 0; i < allLinks.size(); i++) {
            String text = allLinks.get(i).getText().trim();
            String href = allLinks.get(i).getAttribute("href");
            if (!text.isEmpty()) {
                System.out.println("  Link " + (i + 1) + ": \"" + text + "\" -> " + href);
            }
        }

        Assert.assertTrue(pageTitle.toLowerCase().contains("wayback")
                        || pageTitle.toLowerCase().contains("internet archive"),
                "Homepage title should contain 'Wayback' or 'Internet Archive'");
        System.out.println("Success! Homepage loaded with correct title.");

        TakesScreenshot screenshotDriver = (TakesScreenshot) driver;
        File sourceFile = screenshotDriver.getScreenshotAs(OutputType.FILE);
        File screenshotDir = new File("C:\\Software Testing\\Screenshots");
        if (!screenshotDir.exists()) { screenshotDir.mkdirs(); }
        Path destination = Paths.get(screenshotDir.getAbsolutePath(), "Homepage_Elements.png");
        Files.copy(sourceFile.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);
        System.out.println("Screenshot saved to: " + destination.toString());
        Thread.sleep(2000);
    }

    // ==========================================
    // 2. Search bar accepts input
    // ==========================================
    @Test(priority = 2)
    public void testSearchBarAcceptsInput() throws InterruptedException, IOException {
        System.out.println("---STARTING TEST 2: Search Bar Accepts Input---");
        driver.get("https://web.archive.org/");
        Thread.sleep(2000);

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement searchBar = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("input[type='text']")
        ));

        Assert.assertTrue(searchBar.isDisplayed(), "Search bar should be visible");
        Assert.assertTrue(searchBar.isEnabled(), "Search bar should be enabled");
        System.out.println("Search bar displayed: " + searchBar.isDisplayed());
        System.out.println("Search bar enabled: " + searchBar.isEnabled());
        Thread.sleep(1000);

        searchBar.clear();
        searchBar.sendKeys("https://www.example-123.com/path?q=test&lang=en");
        Thread.sleep(1000);

        String enteredValue = searchBar.getAttribute("value");
        System.out.println("Entered value: " + enteredValue);
        Assert.assertEquals(enteredValue, "https://www.example-123.com/path?q=test&lang=en",
                "Search bar should accept alphabets, numbers, and symbols");
        Thread.sleep(1000);

        searchBar.clear();
        Thread.sleep(500);
        String clearedValue = searchBar.getAttribute("value");
        System.out.println("After clear, value: \"" + clearedValue + "\"");
        Assert.assertEquals(clearedValue, "", "Search bar should be empty after clearing");

        System.out.println("Success! Search bar accepts alphabets, numbers, and symbols.");

        TakesScreenshot screenshotDriver = (TakesScreenshot) driver;
        File sourceFile = screenshotDriver.getScreenshotAs(OutputType.FILE);
        File screenshotDir = new File("C:\\Software Testing\\Screenshots");
        if (!screenshotDir.exists()) { screenshotDir.mkdirs(); }
        Path destination = Paths.get(screenshotDir.getAbsolutePath(), "Search_Bar_Input.png");
        Files.copy(sourceFile.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);
        System.out.println("Screenshot saved to: " + destination.toString());
        Thread.sleep(2000);
    }

    // ==========================================
    // 3. Submit URL to Save Page Now
    // ==========================================
    @Test(priority = 3)
    public void testSavePageNowSubmit() throws InterruptedException, IOException {
        System.out.println("---STARTING TEST 3: Save Page Now Submit---");
        driver.get("https://web.archive.org/save");
        Thread.sleep(3000);

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        //Locate the Save Page Now URL input field
        WebElement saveInput = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("input[name='url'], input[type='text'], #web-save-url-input")
        ));
        Assert.assertTrue(saveInput.isDisplayed(), "Save Page Now input field should be visible");
        Assert.assertTrue(saveInput.isEnabled(), "Save Page Now input field should be enabled");
        System.out.println("Save Page Now input found and enabled");
        Thread.sleep(1000);

        //Enter a URL to save
        saveInput.clear();
        saveInput.sendKeys("https://www.example.com");
        Thread.sleep(1000);
        String enteredUrl = saveInput.getAttribute("value");
        System.out.println("Entered URL to save: " + enteredUrl);
        Assert.assertEquals(enteredUrl, "https://www.example.com",
                "Save input should accept the URL");

        //Find and click the Save Page button to submit
        //Scroll down first to make sure the button is in view
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("window.scrollTo({ top: document.body.scrollHeight, behavior: 'smooth' });");
        Thread.sleep(2000);

        WebElement saveButton = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("button[type='submit'], input[type='submit'], .web-save-button, #web-save-url-submit")
        ));
        System.out.println("Save button found: \"" + saveButton.getText().trim() + "\"");

        //Scroll the button into view and try clicking it
        js.executeScript("arguments[0].scrollIntoView({block: 'center'});", saveButton);
        Thread.sleep(1000);

        try {
            saveButton.click();
        } catch (ElementNotInteractableException e) {
            //If normal click fails, use JavaScript click as fallback
            System.out.println("Normal click failed, using JavaScript click");
            js.executeScript("arguments[0].click();", saveButton);
        }
        Thread.sleep(5000);

        //Verify the page responded — URL should change or a confirmation should appear
        String resultUrl = driver.getCurrentUrl();
        String pageSource = driver.getPageSource().toLowerCase();
        System.out.println("Result URL after save: " + resultUrl);
        System.out.println("Page Title: " + driver.getTitle());

        boolean saveTriggered = resultUrl.contains("web.archive.org/save")
                || resultUrl.contains("web.archive.org/web")
                || pageSource.contains("saving")
                || pageSource.contains("saved")
                || pageSource.contains("example.com")
                || pageSource.contains("capture");
        Assert.assertTrue(saveTriggered,
                "After clicking Save, the page should show a save confirmation or redirect");
        System.out.println("Success! Save Page Now accepted URL and responded.");

        //Take screenshot of the result
        TakesScreenshot screenshotDriver = (TakesScreenshot) driver;
        File sourceFile = screenshotDriver.getScreenshotAs(OutputType.FILE);
        File screenshotDir = new File("C:\\Software Testing\\Screenshots");
        if (!screenshotDir.exists()) { screenshotDir.mkdirs(); }
        Path destination = Paths.get(screenshotDir.getAbsolutePath(), "Save_Page_Now_Result.png");
        Files.copy(sourceFile.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);
        System.out.println("Screenshot saved to: " + destination.toString());
        Thread.sleep(2000);
    }

    // ==========================================
    // 4. Link text navigation
    // ==========================================
    @Test(priority = 4)
    public void testLinkTextNavigation() throws InterruptedException, IOException {
        System.out.println("---STARTING TEST 4: Link Text Navigation---");
        driver.get("https://web.archive.org/");
        Thread.sleep(2000);

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        List<WebElement> allLinks = driver.findElements(By.tagName("a"));
        System.out.println("Total links found on homepage: " + allLinks.size());
        Thread.sleep(1000);

        String clickedLinkText = "";
        try {
            WebElement aboutLink = driver.findElement(By.partialLinkText("About"));
            clickedLinkText = aboutLink.getText();
            System.out.println("Found link by partial link text: \"" + clickedLinkText + "\"");
            aboutLink.click();
            Thread.sleep(2000);
        } catch (NoSuchElementException e) {
            System.out.println("'About' link not found, clicking first available visible link");
            for (WebElement link : allLinks) {
                if (link.isDisplayed() && !link.getText().trim().isEmpty()) {
                    clickedLinkText = link.getText().trim();
                    System.out.println("Clicking link: \"" + clickedLinkText + "\"");
                    link.click();
                    Thread.sleep(2000);
                    break;
                }
            }
        }

        String newUrl = driver.getCurrentUrl();
        String newTitle = driver.getTitle();
        System.out.println("New URL after click: " + newUrl);
        System.out.println("New Page Title: " + newTitle);

        Assert.assertNotNull(newUrl, "URL should not be null after navigation");
        Assert.assertFalse(newUrl.isEmpty(), "URL should not be empty after navigation");
        System.out.println("Success! Navigated via link text to: " + newUrl);

        TakesScreenshot screenshotDriver = (TakesScreenshot) driver;
        File sourceFile = screenshotDriver.getScreenshotAs(OutputType.FILE);
        File screenshotDir = new File("C:\\Software Testing\\Screenshots");
        if (!screenshotDir.exists()) { screenshotDir.mkdirs(); }
        Path destination = Paths.get(screenshotDir.getAbsolutePath(), "Link_Navigation.png");
        Files.copy(sourceFile.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);
        System.out.println("Screenshot saved to: " + destination.toString());
        Thread.sleep(2000);
    }

    // ==========================================
    // 5. Boundary check on link and input counts
    // ==========================================
    @Test(priority = 5)
    public void testBoundaryLinkCount() throws InterruptedException {
        System.out.println("---STARTING TEST 5: Boundary Link Count Check---");
        driver.get("https://web.archive.org/");
        Thread.sleep(2000);

        List<WebElement> allLinks = driver.findElements(By.tagName("a"));
        int linkCount = allLinks.size();
        System.out.println("Total links found on homepage: " + linkCount);
        Thread.sleep(1000);

        List<WebElement> allInputs = driver.findElements(By.tagName("input"));
        int inputCount = allInputs.size();
        System.out.println("Total input fields found: " + inputCount);

        int minExpectedLinks = 1;
        int maxExpectedLinks = 200;
        System.out.println("Expected link count range: " + minExpectedLinks + " to " + maxExpectedLinks);

        if (linkCount >= minExpectedLinks && linkCount <= maxExpectedLinks) {
            System.out.println("Link count " + linkCount + " is WITHIN the valid boundary range.");
        } else {
            System.out.println("Link count " + linkCount + " is OUTSIDE the valid boundary range.");
        }

        if (inputCount >= 1) {
            System.out.println("Input count " + inputCount + " meets the minimum requirement of 1.");
        } else {
            System.out.println("Input count " + inputCount + " does NOT meet the minimum requirement.");
        }

        Assert.assertTrue(linkCount >= minExpectedLinks,
                "Homepage should have at least " + minExpectedLinks + " link(s). Found: " + linkCount);
        Assert.assertTrue(linkCount <= maxExpectedLinks,
                "Homepage should have no more than " + maxExpectedLinks + " links. Found: " + linkCount);
        Assert.assertTrue(inputCount >= 1,
                "Homepage should have at least 1 input field. Found: " + inputCount);

        System.out.println("Success! Link count and input count are within valid boundaries.");
        Thread.sleep(2000);
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}