import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.io.FileHandler;
import org.testng.annotations.*;

import java.io.File;
import java.io.IOException;

public class signupTesting
{
    WebDriver Driver;

    private void takeScreenshot(String fileName) throws IOException
    {
        //Main logic for taking screenshot to be called in each test
        TakesScreenshot screenshot = (TakesScreenshot) Driver;
        File src = screenshot.getScreenshotAs(OutputType.FILE);
        // File des = new File("C:\\Users\\Tristan\\Desktop\\FGCU Classes\\Software Testing\\Project Screenshots\\" + fileName + ".png");
        File des = new File("C:\\Software Testing\\Screenshots\\" + fileName + ".png");
        FileHandler.copy(src, des);
    }

    /**
     * A "Master Key" helper that recursively pierces through any number of
     * nested Shadow DOMs to find a specific element.
     */
    public WebElement findShadowElement(String cssSelector) {
        JavascriptExecutor js = (JavascriptExecutor) Driver;

        // The recursive JavaScript 'Heat-Seeking' logic
        String script =
                "function findElement(selector, root = document) {" +
                        "  let el = root.querySelector(selector);" +
                        "  if (el) return el;" +
                        "  let elements = root.querySelectorAll('*');" +
                        "  for (let e of elements) {" +
                        "    if (e.shadowRoot) {" +
                        "      let found = findElement(selector, e.shadowRoot);" +
                        "      if (found) return found;" +
                        "    }" +
                        "  } " +
                        "  return null;" +
                        "}" +
                        "return findElement(arguments[0]);";

        return (WebElement) js.executeScript(script, cssSelector);
    }

    @BeforeClass
    void Tab_Setup()
    {
        //Opens new tab
        Driver = new ChromeDriver();
        Driver.manage().window().maximize();
    }

    @BeforeMethod
    void Home_Page()
    {
        //Navigates back to main home page
        Driver.get("https://web.archive.org");
    }

    @AfterClass
    void Close_Tab()
    {
        Driver.close();
    }

    @Test
    void Create_Account_Failure_Username() throws InterruptedException, IOException {
        //Find sign up button and click on it
        Driver.findElement(By.linkText("SIGN UP")).click();
        Thread.sleep(2000);

        //Enter in all information to sign up and click sign up
        Driver.findElement(By.xpath("//*[@id=\"maincontent\"]/div/div/div[2]/section[3]/form/label[1]/input"))
                .sendKeys("TristanBrisker13@gmail.com");
        Thread.sleep(2000);
        Driver.findElement(By.xpath("//*[@id=\"maincontent\"]/div/div/div[2]/section[3]/form/label[2]/input"))
                .sendKeys("Tristan"); // This will fail given the username is not unique
        Thread.sleep(2000);
        Driver.findElement(By.xpath("//*[@id=\"maincontent\"]/div/div/div[2]/section[3]/form/label[3]/div/input"))
                .sendKeys("Password1234#$!");
        Thread.sleep(2000);
        Driver.findElement(By.xpath("//*[@id=\"maincontent\"]/div/div/div[2]/section[3]/form/button")).click();
        Thread.sleep(6000);

        //Take screenshot of screen after attempting to make account
        takeScreenshot("Sign_Up_Failure_Username");
    }

    @Test
    void Create_Account_Failure_Email() throws InterruptedException, IOException {
        //Find sign up button and click on it
        Driver.findElement(By.linkText("SIGN UP")).click();
        Thread.sleep(2000);

        //Enter in all information to sign up and click sign up
        Driver.findElement(By.xpath("//*[@id=\"maincontent\"]/div/div/div[2]/section[3]/form/label[1]/input"))
                .sendKeys("Tstn@gil.cm");
        Thread.sleep(2000);
        Driver.findElement(By.xpath("//*[@id=\"maincontent\"]/div/div/div[2]/section[3]/form/label[2]/input"))
                .sendKeys("Tristan"); // This will fail given the username is not unique
        Thread.sleep(2000);
        Driver.findElement(By.xpath("//*[@id=\"maincontent\"]/div/div/div[2]/section[3]/form/label[3]/div/input"))
                .sendKeys("Password1234#$!");
        Thread.sleep(2000);
        Driver.findElement(By.xpath("//*[@id=\"maincontent\"]/div/div/div[2]/section[3]/form/button")).click();
        Thread.sleep(6000);

        //Take screenshot of screen after attempting to make account
        takeScreenshot("Sign_Up_Failure_Email");
    }

    @Test
    void Create_Account_Failure_Password() throws InterruptedException, IOException {
        //Find sign up button and click on it
        Driver.findElement(By.linkText("SIGN UP")).click();
        Thread.sleep(2000);

        //Enter in all information to sign up and click sign up
        Driver.findElement(By.xpath("//*[@id=\"maincontent\"]/div/div/div[2]/section[3]/form/label[1]/input"))
                .sendKeys("TristanBrisker13@gmail.com");
        Thread.sleep(2000);
        Driver.findElement(By.xpath("//*[@id=\"maincontent\"]/div/div/div[2]/section[3]/form/label[2]/input"))
                .sendKeys("Tristan"); // This will fail given the username is not unique
        Thread.sleep(2000);
        Driver.findElement(By.xpath("//*[@id=\"maincontent\"]/div/div/div[2]/section[3]/form/label[3]/div/input"))
                .sendKeys("P");
        Thread.sleep(2000);
        Driver.findElement(By.xpath("//*[@id=\"maincontent\"]/div/div/div[2]/section[3]/form/button")).click();
        Thread.sleep(6000);

        //Take screenshot of screen after attempting to make account
        takeScreenshot("Sign_Up_Failure_Password");
    }

    @Test
    void Create_Account_Success() throws InterruptedException, IOException {
        //Find sign up button and click on it
        Driver.findElement(By.linkText("SIGN UP")).click();
        Thread.sleep(2000);

        //Enter in all information to sign up and click sign up
        Driver.findElement(By.xpath("//*[@id=\"maincontent\"]/div/div/div[2]/section[3]/form/label[1]/input"))
                .sendKeys("TristanBrisker13@gmail.com");
        Thread.sleep(2000);
        Driver.findElement(By.xpath("//*[@id=\"maincontent\"]/div/div/div[2]/section[3]/form/label[2]/input"))
                .sendKeys("TristanB13");
        Thread.sleep(2000);
        Driver.findElement(By.xpath("//*[@id=\"maincontent\"]/div/div/div[2]/section[3]/form/label[3]/div/input"))
                .sendKeys("Password1234#$!");
        Thread.sleep(2000);
        Driver.findElement(By.xpath("//*[@id=\"maincontent\"]/div/div/div[2]/section[3]/form/button")).click();
        Thread.sleep(6000);

        //Take screenshot of screen after attempting to make account
        takeScreenshot("Sign_Up_Success");
    }

    @Test
    void Login_Failure() throws InterruptedException, IOException
    {
        //Find login button and click on it
        Driver.findElement(By.linkText("LOG IN")).click();
        Thread.sleep(2000);


        //Use the recursive script to navigate through the shadowroots and find email input
        findShadowElement("#email-input").sendKeys("TristanBrisker13@gmail.com");
        Thread.sleep(2000);

        //Use the recursive script to navigate through the shadowroots and find password input
        findShadowElement("#password-input").sendKeys("Password1234");
        Thread.sleep(2000);

        //Use the recursive script to navigate through the shadowroots and find login button
        findShadowElement(".submit-btn").click();
        Thread.sleep(2000);

        //Take screenshot of attempt to log-in
        takeScreenshot("Log-In_Failure");
    }

    @Test
    void Login_Success() throws InterruptedException, IOException
    {
        //Find login button and click on it
        Driver.findElement(By.linkText("LOG IN")).click();
        Thread.sleep(2000);

        //Use the recursive script to navigate through the shadowroots and find email input
        findShadowElement("#email-input").sendKeys("TristanBrisker13@gmail.com");
        Thread.sleep(2000);

        //Use the recursive script to navigate through the shadowroots and find password input
        findShadowElement("#password-input").sendKeys("Password1234#$!");
        Thread.sleep(2000);

        //Use the recursive script to navigate through the shadowroots and find login button
        findShadowElement(".submit-btn").click();
        Thread.sleep(2000);

        //Take screenshot of attempt to log-in
        takeScreenshot("Log-In_Success");
    }
}