import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.io.FileHandler;
import org.openqa.selenium.support.ui.Select;
import org.testng.annotations.*;

import java.io.File;
import java.io.IOException;

public class helpSearchTesting
{
    WebDriver Driver1;

    @BeforeClass
    void Tab_Setup()
    {
        //Opens new tab
        Driver1 = new ChromeDriver();
        Driver1.manage().window().maximize();
    }

    @BeforeMethod
    void Home_Page()
    {
        //Navigates back to main home page
        Driver1.get("https://web.archive.org");
    }

    @AfterClass
    void Close_Tab()
    {
        Driver1.close();
    }

    @Test(priority = 1)
    void Search_Test() throws InterruptedException, IOException
    {
        //Allow home page to be displayed
        Thread.sleep(2000);

        //Find the help button and click on it to navigate to the new page
        Driver1.findElement(By.linkText("HELP")).click();
        Thread.sleep(2000);

        //Click on search bar and enter field being searched
        //Then click on search button to initiate search
        Driver1.findElement(By.name("s")).sendKeys("General Information");
        Thread.sleep(2000);
        Driver1.findElement(By.xpath("//*[@id=\"searchform\"]/div/div[2]/input")).click();
        Thread.sleep(2000);

        //Take screenshot of results to verify they are relevant
        TakesScreenshot screenshot = (TakesScreenshot)Driver1;
        File src = screenshot.getScreenshotAs(OutputType.FILE);
        // File des = new File("C:\\Users\\Tristan\\Desktop\\FGCU Classes\\Software Testing\\Project Screenshots\\Search_Results.png");
        File des = new File("C:\\Software Testing\\Screenshots\\Search_Results.png");
        FileHandler.copy(src,des);

    }

    @Test(priority = 2)
    void Link_Test() throws InterruptedException, IOException
    {
        //Allow home page to be displayed
        Thread.sleep(2000);

        //Find the help button and click on it to navigate to the new page
        Driver1.findElement(By.linkText("HELP")).click();
        Thread.sleep(2000);

        //Find link to resource category and click on it
        Driver1.findElement(By.linkText("Accounts")).click();
        Thread.sleep(2000);

        //Find link to resource and click on it
        Driver1.findElement(By.linkText("Accounts – Tips & Troubleshooting")).click();
        Thread.sleep(2000);

        //Take screenshot of page to verify it displays resource
        TakesScreenshot screenshot = (TakesScreenshot)Driver1;
        File src = screenshot.getScreenshotAs(OutputType.FILE);
        // File des = new File("C:\\Users\\Tristan\\Desktop\\FGCU Classes\\Software Testing\\Project Screenshots\\Link_Verification.png");
        File des = new File("C:\\Software Testing\\Screenshots\\Link_Verification.png");
        FileHandler.copy(src,des);
    }

    @Test(priority = 3)
    void Sort_By_Dropdown() throws InterruptedException, IOException
    {
        //Allow home page to be displayed
        Thread.sleep(2000);

        //Find the help button and click on it to navigate to the new page
        Driver1.findElement(By.linkText("HELP")).click();
        Thread.sleep(2000);

        //Find link to resource category and click on it
        Driver1.findElement(By.linkText("Archive.org General Information")).click();
        Thread.sleep(2000);

        //Find dropdown menu, click on it, and switch sort option
        WebElement DropDown = Driver1.findElement(By.xpath("//*[@id=\"order\"]/div[1]/div/div/div/select"));
        Select dd = new Select(DropDown);
        dd.selectByVisibleText("by title");
        Thread.sleep(2000);

        //Take screenshot of page to verify sorting option worked
        TakesScreenshot screenshot = (TakesScreenshot)Driver1;
        File src = screenshot.getScreenshotAs(OutputType.FILE);
        // File des = new File("C:\\Users\\Tristan\\Desktop\\FGCU Classes\\Software Testing\\Project Screenshots\\Sorting_Verification.png");
        File des = new File("C:\\Software Testing\\Screenshots\\Sorting_Verification.png");
        FileHandler.copy(src,des);
    }

    @Test(priority = 4)
    void Sort_Links() throws InterruptedException, IOException
    {
        //Allow home page to be displayed
        Thread.sleep(2000);

        //Find the help button and click on it to navigate to the new page
        Driver1.findElement(By.linkText("HELP")).click();
        Thread.sleep(2000);

        //Find "New" link for sorting and click on it
        Driver1.findElement(By.linkText("New")).click();
        Thread.sleep(2000);

        //Take screenshot of page to verify new link worked
        TakesScreenshot screenshot = (TakesScreenshot)Driver1;
        File src = screenshot.getScreenshotAs(OutputType.FILE);
        // File des = new File("C:\\Users\\Tristan\\Desktop\\FGCU Classes\\Software Testing\\Project Screenshots\\New_Sort_Verification.png");
        File des = new File("C:\\Software Testing\\Screenshots\\New_Sort_Verification.png");
        FileHandler.copy(src,des);
        Thread.sleep(2000);

        //Find "Popular" link for sorting and click on it
        Driver1.findElement(By.linkText("Popular")).click();
        Thread.sleep(2000);

        //Take screenshot of page to verify popular link works
        TakesScreenshot screenshot2 = (TakesScreenshot)Driver1;
        File src2 = screenshot2.getScreenshotAs(OutputType.FILE);
        // File des2 = new File("C:\\Users\\Tristan\\Desktop\\FGCU Classes\\Software Testing\\Project Screenshots\\Popular_Sort_Verification.png");
        File des2 = new File("C:\\Software Testing\\Screenshots\\Popular_Sort_Verification.png");
        FileHandler.copy(src2,des2);
    }

    @Test(priority = 5)
    void Main_Page_Link() throws InterruptedException, IOException
    {
        //Allow home page to be displayed
        Thread.sleep(2000);

        //Find the help button and click on it to navigate to the new page
        Driver1.findElement(By.linkText("HELP")).click();
        Thread.sleep(2000);

        //Find link to main page and click on it
        Driver1.findElement(By.linkText("Go to the Internet Archive")).click();
        Thread.sleep(2000);

        //Take screenshot of page to verify it displays main page
        TakesScreenshot screenshot = (TakesScreenshot)Driver1;
        File src = screenshot.getScreenshotAs(OutputType.FILE);
        // File des = new File("C:\\Users\\Tristan\\Desktop\\FGCU Classes\\Software Testing\\Project Screenshots\\Main_Page_Displayed_Verification.png");
        File des = new File("C:\\Software Testing\\Screenshots\\Main_Page_Displayed_Verification.png");
        FileHandler.copy(src,des);
    }


}