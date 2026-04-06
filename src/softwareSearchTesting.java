import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

// import io.github.bonigarcia.wdm.WebDriverManager;
// Uncomment the import above after adding the webdrivermanager dependency to pom.xml


public class softwareSearchTesting {

    WebDriver driver;
    WebDriverWait wait;


    //This method runs before each test, It sets up the Chrome browser and initializes WebDriver.

    @BeforeMethod
    public void setUp() {
        // WebDriverManager.chromedriver().setup();
        // To enable this, add the following dependency to your pom.xml:
        // <dependency>
        //     <groupId>io.github.bonigarcia</groupId>
        //     <artifactId>webdrivermanager</artifactId>
        //     <version>5.9.2</version>
        // </dependency>

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");

        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }


    //This method runs after each test It closes the browser.

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }


    // Opens the Software media page.

    public void openMediaPage(String mediaType) throws InterruptedException {
        driver.get("https://archive.org/details/" + mediaType);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
        Thread.sleep(2000); // Pause so page can be seen during demo
    }


    // Performs a search for software using a keyword.

    public void openMediaSearch(String mediaType, String keyword) throws InterruptedException {
        String queryText = keyword + " AND mediatype:" + mediaType;
        String encodedQuery = URLEncoder.encode(queryText, StandardCharsets.UTF_8);
        driver.get("https://archive.org/search.php?query=" + encodedQuery);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
        Thread.sleep(3000); // Wait for search results to load
    }


    // Checks if the page contains a specific keyword.

    public boolean pageContainsText(String text) {
        return driver.getPageSource().toLowerCase().contains(text.toLowerCase());
    }


    // Checks if the URL contains specific text.

    public boolean urlContainsText(String text) {
        return driver.getCurrentUrl().toLowerCase().contains(text.toLowerCase());
    }


    // Verifies that the search was executed successfully.

    public boolean searchExecuted(String keyword) {
        return pageContainsText(keyword) || urlContainsText(keyword);
    }


    // Checks if a "no results" message appears.

    public boolean noResultsMessageDisplayed() {
        String source = driver.getPageSource().toLowerCase();
        return source.contains("no results")
                || source.contains("did not match any items")
                || source.contains("0 results")
                || source.contains("0 items");
    }


    // Test 1: Verify Software page loads correctly.

    @Test(priority = 1)
    public void testSoftwareSearchPageLoads() throws InterruptedException {
        openMediaPage("software");
        Thread.sleep(2000);
        Assert.assertTrue(driver.getCurrentUrl().contains("software"));
        Thread.sleep(2000);
    }

    /*
     * Test 2: Verify valid software search returns results.
     */
    @Test(priority = 2)
    public void testSoftwareSearchValid() throws InterruptedException {
        openMediaSearch("software", "linux");
        Thread.sleep(2000);
        Assert.assertTrue(searchExecuted("linux") && !noResultsMessageDisplayed());
        Thread.sleep(2000);
    }

    // Test 3: Verify invalid software search is handled.

    @Test(priority = 3)
    public void testSoftwareSearchInvalid() throws InterruptedException {
        openMediaSearch("software", "fakeSoftwareXYZ123");
        Thread.sleep(2000);
        Assert.assertTrue(searchExecuted("fakeSoftwareXYZ123"));
        Thread.sleep(2000);
    }


    // Test 4: Verify URL updates after search.

    @Test(priority = 4)
    public void testSoftwareSearchURL() throws InterruptedException {
        openMediaSearch("software", "windows");
        Thread.sleep(2000);
        Assert.assertTrue(driver.getCurrentUrl().contains("software"));
        Thread.sleep(2000);
    }


    // Test 5: Verify search results exist for software search.

    @Test(priority = 5)
    public void testSoftwareResultsExist() throws InterruptedException {
        openMediaSearch("software", "windows");
        Thread.sleep(2000);
        Assert.assertTrue(searchExecuted("windows") && !noResultsMessageDisplayed());
        Thread.sleep(2000);
    }
}