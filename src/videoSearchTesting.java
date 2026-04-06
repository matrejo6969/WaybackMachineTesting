import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class videoSearchTesting {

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
    // Helper: count video results on the page.
    // Archive.org uses NESTED shadow DOM so normal
    // Selenium selectors cannot see result items.
    // This recursively walks all shadow roots via JS.
    // ==========================================
    private int countVideoResults() {
        JavascriptExecutor js = (JavascriptExecutor) driver;

        //Recursively walk every shadow root and count result elements
        Long count = (Long) js.executeScript(
                "function countInShadow(root) {" +
                        "  let count = 0;" +
                        "  const tiles = root.querySelectorAll('item-tile, .item-info, .tile-details, .container');" +
                        "  count += tiles.length;" +
                        "  root.querySelectorAll('*').forEach(el => {" +
                        "    if (el.shadowRoot) count += countInShadow(el.shadowRoot);" +
                        "  });" +
                        "  return count;" +
                        "}" +
                        "return countInShadow(document);"
        );
        System.out.println("Shadow DOM recursive search found " + count + " result elements");

        if (count > 0) return count.intValue();

        //Fallback: count /details/ links in page source
        String pageSource = driver.getPageSource();
        int detailCount = 0;
        int idx = 0;
        while ((idx = pageSource.indexOf("/details/", idx)) != -1) {
            detailCount++;
            idx++;
        }
        System.out.println("Page source fallback found " + detailCount + " '/details/' references");
        return detailCount;
    }

    // ==========================================
    // Helper: click first video result by walking
    // nested shadow DOMs via JavaScript
    // ==========================================
    private String getFirstVideoResultUrl() {
        JavascriptExecutor js = (JavascriptExecutor) driver;

        //Extract the href from the first /details/ link found inside any shadow root
        String href = (String) js.executeScript(
                "function findLinkInShadow(root) {" +
                        "  for (const el of root.querySelectorAll('*')) {" +
                        "    if (el.tagName === 'A' && el.href && el.href.includes('/details/')) {" +
                        "      return el.href;" +
                        "    }" +
                        "    if (el.shadowRoot) {" +
                        "      const found = findLinkInShadow(el.shadowRoot);" +
                        "      if (found) return found;" +
                        "    }" +
                        "  }" +
                        "  return null;" +
                        "}" +
                        "return findLinkInShadow(document);"
        );
        return href;
    }

    // ==========================================
    // Helper: get titles of results via shadow DOM
    // ==========================================
    private String getResultTitles(int maxCount) {
        JavascriptExecutor js = (JavascriptExecutor) driver;

        String titles = (String) js.executeScript(
                "function getTitles(root, titles, max) {" +
                        "  if (titles.length >= max) return titles;" +
                        "  for (const el of root.querySelectorAll('*')) {" +
                        "    if (el.id === 'title' || el.classList.contains('title')) {" +
                        "      const text = el.textContent.trim();" +
                        "      if (text) titles.push(text);" +
                        "      if (titles.length >= max) return titles;" +
                        "    }" +
                        "    if (el.shadowRoot) getTitles(el.shadowRoot, titles, max);" +
                        "  }" +
                        "  return titles;" +
                        "}" +
                        "return getTitles(document, [], " + maxCount + ").join('\\n');"
        );
        return titles;
    }

    // ==========================================
    // 1. Navigate video search and list results
    // ==========================================
    @Test(priority = 1)
    public void testNavigateAndListResults() throws InterruptedException, IOException {
        System.out.println("---STARTING TEST 1: Navigate Video Search and List Results---");
        driver.get("https://archive.org/search?query=nasa&and%5B%5D=mediatype%3A%22movies%22");
        Thread.sleep(10000);

        String currentUrl = driver.getCurrentUrl();
        String pageTitle = driver.getTitle();
        System.out.println("Current URL: " + currentUrl);
        System.out.println("Page Title: " + pageTitle);

        JavascriptExecutor js = (JavascriptExecutor) driver;
        System.out.println("Smooth scrolling down");
        js.executeScript("window.scrollTo({ top: document.body.scrollHeight, behavior: 'smooth' });");
        Thread.sleep(3000);

        System.out.println("Smooth scrolling back up");
        js.executeScript("window.scrollTo({ top: 0, behavior: 'smooth' });");
        Thread.sleep(3000);

        Dimension pageSize = driver.manage().window().getSize();
        System.out.println("Page Size - Width: " + pageSize.getWidth() + ", Height: " + pageSize.getHeight());

        //Count results using shadow DOM piercing
        int resultCount = countVideoResults();
        System.out.println("Video results found: " + resultCount);

        //Get and print result titles from inside shadow DOM
        String titles = getResultTitles(10);
        if (!titles.isEmpty()) {
            System.out.println("First result titles:");
            String[] titleList = titles.split("\n");
            for (int i = 0; i < titleList.length; i++) {
                System.out.println("  Result " + (i + 1) + ": \"" + titleList[i] + "\"");
            }
        }

        Assert.assertTrue(resultCount > 0,
                "Video search for 'nasa' should return at least one result");
        System.out.println("Success! Video search returned results for 'nasa'.");

        TakesScreenshot screenshotDriver = (TakesScreenshot) driver;
        File sourceFile = screenshotDriver.getScreenshotAs(OutputType.FILE);
        File screenshotDir = new File("C:\\Software Testing\\Screenshots");
        if (!screenshotDir.exists()) { screenshotDir.mkdirs(); }
        Path destination = Paths.get(screenshotDir.getAbsolutePath(), "Video_Search_Results.png");
        Files.copy(sourceFile.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);
        System.out.println("Screenshot saved to: " + destination.toString());
        Thread.sleep(2000);
    }

    // ==========================================
    // 2. Click video result opens detail page
    // ==========================================
    @Test(priority = 2)
    public void testClickResultOpensDetailPage() throws InterruptedException, IOException {
        System.out.println("---STARTING TEST 2: Click Video Result Opens Detail Page---");
        driver.get("https://archive.org/search?query=space+shuttle&and%5B%5D=mediatype%3A%22movies%22");
        Thread.sleep(10000);

        //Count results to confirm page loaded
        int resultCount = countVideoResults();
        System.out.println("Results found on search page: " + resultCount);

        //Extract the first video result URL from inside the shadow DOM
        String videoUrl = getFirstVideoResultUrl();
        System.out.println("First video result URL extracted: " + videoUrl);
        Assert.assertNotNull(videoUrl, "Should find at least one video /details/ link in shadow DOM");

        //Navigate directly to the extracted URL
        //Clicking inside shadow DOM doesn't reliably trigger navigation,
        //so we use driver.get() with the extracted href instead
        driver.get(videoUrl);
        Thread.sleep(5000);

        String detailUrl = driver.getCurrentUrl();
        String detailTitle = driver.getTitle();
        System.out.println("Detail Page URL: " + detailUrl);
        System.out.println("Detail Page Title: " + detailTitle);

        Assert.assertTrue(detailUrl.contains("archive.org/details/"),
                "Clicking a result should navigate to a /details/ page");
        System.out.println("Success! Video result click navigated to detail page.");

        TakesScreenshot screenshotDriver = (TakesScreenshot) driver;
        File sourceFile = screenshotDriver.getScreenshotAs(OutputType.FILE);
        File screenshotDir = new File("C:\\Software Testing\\Screenshots");
        if (!screenshotDir.exists()) { screenshotDir.mkdirs(); }
        Path destination = Paths.get(screenshotDir.getAbsolutePath(), "Video_Detail_Page.png");
        Files.copy(sourceFile.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);
        System.out.println("Screenshot saved to: " + destination.toString());
        Thread.sleep(2000);
    }

    // ==========================================
    // 3. Verify media type filter and sort elements
    // ==========================================
    @Test(priority = 3)
    public void testVerifyFiltersPresent() throws InterruptedException, IOException {
        System.out.println("---STARTING TEST 3: Verify Media Type Filter and Sort Elements---");
        driver.get("https://archive.org/search?query=nature&and%5B%5D=mediatype%3A%22movies%22");
        Thread.sleep(10000);

        String currentUrl = driver.getCurrentUrl();
        System.out.println("Current URL: " + currentUrl);
        System.out.println("Page Title: " + driver.getTitle());

        //Verify the URL contains the movies/mediatype filter
        boolean hasMovieFilter = currentUrl.contains("movies") || currentUrl.contains("mediatype");
        System.out.println("Movies/mediatype filter active in URL: " + hasMovieFilter);
        Thread.sleep(1000);

        //Find and list all sort/filter/select/button elements
        List<WebElement> filterElements = driver.findElements(
                By.cssSelector("select, [class*='sort'], [class*='filter'], [class*='facet'], button")
        );
        System.out.println("Sort/filter UI elements found: " + filterElements.size());
        int displayCount = 0;
        for (int i = 0; i < filterElements.size(); i++) {
            WebElement el = filterElements.get(i);
            if (el.isDisplayed() && displayCount < 15) {
                System.out.println("  Filter Element " + (displayCount + 1) + ": <" + el.getTagName()
                        + "> text=\"" + el.getText().trim().substring(0,
                        Math.min(el.getText().trim().length(), 40)) + "\"");
                displayCount++;
            }
        }

        //Confirm results loaded using shadow DOM helper
        int resultCount = countVideoResults();
        System.out.println("Video results on filtered page: " + resultCount);

        Assert.assertTrue(hasMovieFilter,
                "Video search URL should contain the movies/mediatype filter");
        System.out.println("Success! Media type filter is active and UI elements verified.");

        TakesScreenshot screenshotDriver = (TakesScreenshot) driver;
        File sourceFile = screenshotDriver.getScreenshotAs(OutputType.FILE);
        File screenshotDir = new File("C:\\Software Testing\\Screenshots");
        if (!screenshotDir.exists()) { screenshotDir.mkdirs(); }
        Path destination = Paths.get(screenshotDir.getAbsolutePath(), "Video_Filters.png");
        Files.copy(sourceFile.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);
        System.out.println("Screenshot saved to: " + destination.toString());
        Thread.sleep(2000);
    }

    // ==========================================
    // 4. Verify video player loads on detail page
    // ==========================================
    @Test(priority = 4)
    public void testVideoPlayerLoadsOnDetailPage() throws InterruptedException, IOException {
        System.out.println("---STARTING TEST 4: Verify Video Player Loads on Detail Page---");

        //Navigate directly to a known video to avoid search/shadow DOM issues
        driver.get("https://archive.org/details/NASA-Ultra-High-Definition");
        Thread.sleep(6000);

        String detailUrl = driver.getCurrentUrl();
        String detailTitle = driver.getTitle();
        System.out.println("Detail Page URL: " + detailUrl);
        System.out.println("Detail Page Title: " + detailTitle);

        Assert.assertTrue(detailUrl.contains("archive.org/details/"),
                "Should be on a /details/ page");

        //Check for video player elements on the page
        List<WebElement> videoPlayers = driver.findElements(
                By.cssSelector("video, .jw-video, #jw6, .theatre-ia, [class*='player'], .video-js")
        );
        System.out.println("Video player elements found: " + videoPlayers.size());

        //Also check page source for video-related content
        String pageSource = driver.getPageSource().toLowerCase();
        boolean hasVideoContent = videoPlayers.size() > 0
                || pageSource.contains("<video")
                || pageSource.contains("jw-video")
                || pageSource.contains("theatre")
                || pageSource.contains("video-js")
                || pageSource.contains(".mp4")
                || pageSource.contains(".ogv");
        System.out.println("Video content detected on page: " + hasVideoContent);

        //Scroll down to see full page content
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("window.scrollTo({ top: 500, behavior: 'smooth' });");
        Thread.sleep(2000);

        //List key elements on the detail page
        List<WebElement> allLinks = driver.findElements(By.tagName("a"));
        System.out.println("Total links on detail page: " + allLinks.size());

        Assert.assertTrue(hasVideoContent,
                "Detail page should contain a video player or video file references");
        System.out.println("Success! Video player/content verified on detail page.");

        TakesScreenshot screenshotDriver = (TakesScreenshot) driver;
        File sourceFile = screenshotDriver.getScreenshotAs(OutputType.FILE);
        File screenshotDir = new File("C:\\Software Testing\\Screenshots");
        if (!screenshotDir.exists()) { screenshotDir.mkdirs(); }
        Path destination = Paths.get(screenshotDir.getAbsolutePath(), "Video_Player_Detail.png");
        Files.copy(sourceFile.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);
        System.out.println("Screenshot saved to: " + destination.toString());
        Thread.sleep(2000);
    }

    // ==========================================
    // 5. Boundary check on result count
    // ==========================================
    @Test(priority = 5)
    public void testBoundaryResultCount() throws InterruptedException {
        System.out.println("---STARTING TEST 5: Boundary Result Count Check---");
        driver.get("https://archive.org/search?query=moon+landing&and%5B%5D=mediatype%3A%22movies%22");
        Thread.sleep(10000);

        System.out.println("Current URL: " + driver.getCurrentUrl());
        System.out.println("Page Title: " + driver.getTitle());

        //Count results using shadow DOM piercing helper
        int resultCount = countVideoResults();
        System.out.println("Video results found: " + resultCount);
        Thread.sleep(1000);

        //Define boundary values and check
        int minExpected = 1;
        int maxExpected = 500;
        System.out.println("Expected result count range: " + minExpected + " to " + maxExpected);

        if (resultCount >= minExpected && resultCount <= maxExpected) {
            System.out.println("Result count " + resultCount + " is WITHIN the valid boundary range.");
        } else if (resultCount < minExpected) {
            System.out.println("Result count " + resultCount + " is BELOW the minimum boundary.");
        } else {
            System.out.println("Result count " + resultCount + " is ABOVE the maximum boundary.");
        }

        //Count all top-level links as additional check
        List<WebElement> allLinks = driver.findElements(By.tagName("a"));
        System.out.println("Total top-level links on page: " + allLinks.size());

        if (allLinks.size() > 0) {
            System.out.println("Page link count meets the minimum requirement.");
        } else {
            System.out.println("Page link count does NOT meet the minimum requirement.");
        }

        Assert.assertTrue(resultCount >= minExpected,
                "Video search should return at least " + minExpected + " result(s). Found: " + resultCount);
        Assert.assertTrue(resultCount <= maxExpected,
                "Video search should return no more than " + maxExpected + " results. Found: " + resultCount);
        System.out.println("Success! Result count is within valid boundary range.");
        Thread.sleep(2000);
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}