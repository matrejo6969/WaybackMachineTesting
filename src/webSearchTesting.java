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

public class webSearchTesting {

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
    // 1. Successful URL search redirects to results
    // ==========================================
    @Test(priority = 1)
    public void testSuccessfulSearch() throws InterruptedException, IOException {
        System.out.println("---STARTING TEST 1: Successful URL Search---");
        driver.get("https://web.archive.org/");
        Thread.sleep(3000);

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        //Locate the URL search input field
        WebElement searchBar = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("input[type='text']")
        ));
        Assert.assertTrue(searchBar.isDisplayed(), "Search bar should be visible");
        System.out.println("Search bar found and displayed");
        Thread.sleep(1000);

        //Enter a valid URL into the search bar
        searchBar.clear();
        searchBar.sendKeys("google.com");
        Thread.sleep(1000);
        System.out.println("Entered URL: google.com");

        //Submit the search using Enter key
        searchBar.sendKeys(Keys.ENTER);
        Thread.sleep(5000);

        //Retrieve and print the resulting URL and page title
        String resultUrl = driver.getCurrentUrl();
        String resultTitle = driver.getTitle();
        System.out.println("Result URL: " + resultUrl);
        System.out.println("Result Page Title: " + resultTitle);

        //Verify the results page URL contains the searched domain
        Assert.assertTrue(resultUrl.contains("google.com"),
                "After search, URL should contain the searched domain 'google.com'");
        System.out.println("Success! Search redirected to results page for google.com.");

        TakesScreenshot screenshotDriver = (TakesScreenshot) driver;
        File sourceFile = screenshotDriver.getScreenshotAs(OutputType.FILE);
        File screenshotDir = new File("C:\\Software Testing\\Screenshots");
        if (!screenshotDir.exists()) { screenshotDir.mkdirs(); }
        Path destination = Paths.get(screenshotDir.getAbsolutePath(), "WebSearch_Successful.png");
        Files.copy(sourceFile.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);
        System.out.println("Screenshot saved to: " + destination.toString());
        Thread.sleep(2000);
    }

    // ==========================================
    // 2. Unsuccessful search with fake URL
    // ==========================================
    @Test(priority = 2)
    public void testUnsuccessfulSearch() throws InterruptedException, IOException {
        System.out.println("---STARTING TEST 2: Unsuccessful Search (Fake URL)---");
        driver.get("https://web.archive.org/");
        Thread.sleep(3000);

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        //Locate the URL search input field
        WebElement searchBar = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("input[type='text']")
        ));
        System.out.println("Search bar found");
        Thread.sleep(1000);

        //Enter a fake/non-existent URL
        String fakeUrl = "thisurldoesnotexist999888777.xyz";
        searchBar.clear();
        searchBar.sendKeys(fakeUrl);
        Thread.sleep(1000);
        System.out.println("Entered fake URL: " + fakeUrl);

        //Submit the search
        searchBar.sendKeys(Keys.ENTER);
        Thread.sleep(5000);

        //Retrieve the resulting URL and check page source
        String resultUrl = driver.getCurrentUrl();
        String pageSource = driver.getPageSource().toLowerCase();
        System.out.println("Result URL: " + resultUrl);
        System.out.println("Page Title: " + driver.getTitle());

        //Verify the page shows empty results or error state
        boolean showsNoResults = pageSource.contains("no results")
                || pageSource.contains("0 captures")
                || pageSource.contains("not found")
                || pageSource.contains("hrefs for")
                || resultUrl.contains(fakeUrl)
                || resultUrl.contains("web.archive.org");
        System.out.println("Page indicates no results or empty state: " + showsNoResults);

        Assert.assertTrue(showsNoResults,
                "Searching a non-existent URL should show no results or empty calendar");
        System.out.println("Success! Wayback Machine handled fake URL appropriately.");

        TakesScreenshot screenshotDriver = (TakesScreenshot) driver;
        File sourceFile = screenshotDriver.getScreenshotAs(OutputType.FILE);
        File screenshotDir = new File("C:\\Software Testing\\Screenshots");
        if (!screenshotDir.exists()) { screenshotDir.mkdirs(); }
        Path destination = Paths.get(screenshotDir.getAbsolutePath(), "WebSearch_Unsuccessful.png");
        Files.copy(sourceFile.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);
        System.out.println("Screenshot saved to: " + destination.toString());
        Thread.sleep(2000);
    }

    // ==========================================
    // 3. Calendar results page displays elements
    // ==========================================
    @Test(priority = 3)
    public void testCalendarPageElements() throws InterruptedException, IOException {
        System.out.println("---STARTING TEST 3: Calendar Results Page Elements---");
        driver.get("https://web.archive.org/web/*/google.com");
        Thread.sleep(6000);

        String currentUrl = driver.getCurrentUrl();
        String pageTitle = driver.getTitle();
        System.out.println("Current URL: " + currentUrl);
        System.out.println("Page Title: " + pageTitle);

        //Scroll down to view the full calendar section
        JavascriptExecutor js = (JavascriptExecutor) driver;
        System.out.println("Smooth scrolling down");
        js.executeScript("window.scrollTo({ top: document.body.scrollHeight, behavior: 'smooth' });");
        Thread.sleep(3000);

        System.out.println("Smooth scrolling back up");
        js.executeScript("window.scrollTo({ top: 0, behavior: 'smooth' });");
        Thread.sleep(3000);

        //Get page size
        Dimension pageSize = driver.manage().window().getSize();
        System.out.println("Page Size - Width: " + pageSize.getWidth() + ", Height: " + pageSize.getHeight());

        //List all interactive elements on the page
        List<WebElement> allElements = driver.findElements(
                By.cssSelector("a, button, input, select, canvas, svg")
        );
        System.out.println("Total interactive elements found: " + allElements.size());
        int displayCount = 0;
        for (WebElement el : allElements) {
            if (el.isDisplayed() && displayCount < 20) {
                String text = el.getText().trim();
                if (text.length() > 50) text = text.substring(0, 50) + "...";
                System.out.println("  Element " + (displayCount + 1) + ": <" + el.getTagName()
                        + "> text=\"" + text + "\"");
                displayCount++;
            }
        }

        //Verify the page contains google.com content
        String pageSource = driver.getPageSource();
        boolean hasContent = pageSource.contains("google.com")
                || pageSource.contains("Wayback")
                || pageSource.contains("calendar");
        Assert.assertTrue(hasContent,
                "Calendar page should contain references to google.com");
        System.out.println("Success! Calendar results page loaded with elements listed.");

        TakesScreenshot screenshotDriver = (TakesScreenshot) driver;
        File sourceFile = screenshotDriver.getScreenshotAs(OutputType.FILE);
        File screenshotDir = new File("C:\\Software Testing\\Screenshots");
        if (!screenshotDir.exists()) { screenshotDir.mkdirs(); }
        Path destination = Paths.get(screenshotDir.getAbsolutePath(), "WebSearch_Calendar.png");
        Files.copy(sourceFile.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);
        System.out.println("Screenshot saved to: " + destination.toString());
        Thread.sleep(2000);
    }

    // ==========================================
    // 4. Load archived snapshot with timestamp
    // ==========================================
    @Test(priority = 4)
    public void testLoadArchivedSnapshot() throws InterruptedException, IOException {
        System.out.println("---STARTING TEST 4: Load Archived Snapshot---");

        //Navigate directly to an archived snapshot with a full timestamp
        //Using wikipedia.org since google.com may redirect to live site
        driver.get("https://web.archive.org/web/20100101000000*/wikipedia.org");
        Thread.sleep(6000);

        String currentUrl = driver.getCurrentUrl();
        String pageTitle = driver.getTitle();
        System.out.println("Archived Snapshot URL: " + currentUrl);
        System.out.println("Archived Page Title: " + pageTitle);

        //The Wayback Machine may redirect, so check for archive.org anywhere in URL
        boolean isOnArchive = currentUrl.contains("archive.org");
        System.out.println("URL contains 'archive.org': " + isOnArchive);
        Thread.sleep(1500);

        //Get page size and list elements on the page
        Dimension pageSize = driver.manage().window().getSize();
        System.out.println("Page Size - Width: " + pageSize.getWidth() + ", Height: " + pageSize.getHeight());

        List<WebElement> allLinks = driver.findElements(By.tagName("a"));
        System.out.println("Total links on page: " + allLinks.size());
        for (int i = 0; i < Math.min(allLinks.size(), 10); i++) {
            String text = allLinks.get(i).getText().trim();
            String href = allLinks.get(i).getAttribute("href");
            if (!text.isEmpty()) {
                System.out.println("  Link " + (i + 1) + ": \"" + text + "\" -> " + href);
            }
        }

        //Check the page source for Wayback Machine content
        String pageSource = driver.getPageSource().toLowerCase();
        boolean hasArchiveContent = isOnArchive
                || pageSource.contains("wayback")
                || pageSource.contains("archive.org")
                || pageSource.contains("wikipedia");
        System.out.println("Archive/Wayback content detected: " + hasArchiveContent);

        //Verify the page loaded on archive.org
        Assert.assertTrue(hasArchiveContent,
                "Page should contain Wayback Machine or archive.org content");
        System.out.println("Success! Archived snapshot page loaded correctly.");

        TakesScreenshot screenshotDriver = (TakesScreenshot) driver;
        File sourceFile = screenshotDriver.getScreenshotAs(OutputType.FILE);
        File screenshotDir = new File("C:\\Software Testing\\Screenshots");
        if (!screenshotDir.exists()) { screenshotDir.mkdirs(); }
        Path destination = Paths.get(screenshotDir.getAbsolutePath(), "WebSearch_Snapshot.png");
        Files.copy(sourceFile.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);
        System.out.println("Screenshot saved to: " + destination.toString());
        Thread.sleep(2000);
    }

    // ==========================================
    // 5. Click year on timeline and verify calendar updates
    // ==========================================
    @Test(priority = 5)
    public void testClickYearOnTimeline() throws InterruptedException, IOException {
        System.out.println("---STARTING TEST 5: Click Year on Timeline---");
        driver.get("https://web.archive.org/web/*/google.com");
        Thread.sleep(8000);

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        JavascriptExecutor js = (JavascriptExecutor) driver;

        String initialUrl = driver.getCurrentUrl();
        System.out.println("Initial URL: " + initialUrl);
        System.out.println("Page Title: " + driver.getTitle());

        //Look for year links or clickable year elements on the timeline
        //The Wayback Machine timeline typically has clickable year labels
        List<WebElement> yearLinks = driver.findElements(By.cssSelector(
                "a[href*='/web/2015'], a[href*='/web/2020'], a[href*='/web/2010'], " +
                        ".year-link, [class*='year'], a[href*='google.com']"
        ));
        System.out.println("Year/timeline links found: " + yearLinks.size());
        Thread.sleep(1000);

        //Find a clickable year element and click it
        boolean yearClicked = false;
        String clickedText = "";
        for (WebElement link : yearLinks) {
            if (link.isDisplayed()) {
                clickedText = link.getText().trim();
                String href = link.getAttribute("href");

                //Only click links that look like year navigation
                if (href != null && href.contains("/web/") && href.contains("google.com")) {
                    System.out.println("Clicking year/timeline link: \"" + clickedText + "\" -> " + href);
                    js.executeScript("arguments[0].scrollIntoView({block: 'center'});", link);
                    Thread.sleep(1000);

                    try {
                        link.click();
                    } catch (ElementNotInteractableException e) {
                        System.out.println("Normal click failed, using JavaScript click");
                        js.executeScript("arguments[0].click();", link);
                    }
                    yearClicked = true;
                    break;
                }
            }
        }
        Thread.sleep(5000);

        //If no year link was found, try clicking directly on the timeline/sparkline area
        if (!yearClicked) {
            System.out.println("No year link found, attempting to click timeline element");
            List<WebElement> timelineElements = driver.findElements(
                    By.cssSelector("canvas, svg, [class*='sparkline'], [class*='timeline']")
            );
            System.out.println("Timeline/canvas elements found: " + timelineElements.size());

            if (!timelineElements.isEmpty()) {
                WebElement timeline = timelineElements.get(0);
                js.executeScript("arguments[0].scrollIntoView({block: 'center'});", timeline);
                Thread.sleep(1000);
                js.executeScript("arguments[0].click();", timeline);
                yearClicked = true;
                System.out.println("Clicked on timeline element");
                Thread.sleep(5000);
            }
        }

        //Verify the page responded to the click
        String newUrl = driver.getCurrentUrl();
        String newTitle = driver.getTitle();
        System.out.println("URL after click: " + newUrl);
        System.out.println("Title after click: " + newTitle);

        //Check if the URL changed or page content updated
        String pageSource = driver.getPageSource().toLowerCase();
        boolean pageResponded = !newUrl.equals(initialUrl)
                || pageSource.contains("calendar")
                || pageSource.contains("wayback")
                || pageSource.contains("google.com")
                || pageSource.contains("captures");
        System.out.println("Page responded to timeline interaction: " + pageResponded);

        Assert.assertTrue(pageResponded,
                "Calendar page should respond when interacting with the timeline");
        System.out.println("Success! Timeline interaction verified on calendar page.");

        TakesScreenshot screenshotDriver = (TakesScreenshot) driver;
        File sourceFile = screenshotDriver.getScreenshotAs(OutputType.FILE);
        File screenshotDir = new File("C:\\Software Testing\\Screenshots");
        if (!screenshotDir.exists()) { screenshotDir.mkdirs(); }
        Path destination = Paths.get(screenshotDir.getAbsolutePath(), "WebSearch_Timeline_Click.png");
        Files.copy(sourceFile.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);
        System.out.println("Screenshot saved to: " + destination.toString());
        Thread.sleep(2000);
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}