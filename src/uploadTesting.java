import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.io.FileHandler;
import org.testng.annotations.*;

import java.io.File;
import java.io.IOException;


public class uploadTesting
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

    public void Login() throws InterruptedException {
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
    void Upload_Without_Login() throws InterruptedException, IOException
    {
        //Use function to find upload button
        findShadowElement("a.upload").click();
        Thread.sleep(2000);

        //Take screenshot after attempting to access upload page
        takeScreenshot("Upload_Page_Without_Login");
    }

    @Test
    void Upload_Image_File() throws InterruptedException, IOException
    {
        //Execute Login() function
        Login();

        //Use function to find upload button
        findShadowElement("a.upload").click();
        Thread.sleep(2000);

        //Upload image
        // String filepath = "C:\\Users\\Tristan\\Desktop\\FGCU Classes\\Software Testing\\Project Upload Files\\face.jfif";
        String filepath = "C:\\Software Testing\\Upload Files\\face.jfif";
        WebElement fileInput = findShadowElement("input[type='file']");
        fileInput.sendKeys(filepath);
        Thread.sleep(2000);

        //Enter in information required on red asterisk boxes
        Driver.findElement(By.id("description")).click();
        Thread.sleep(1000);

        //Find the description box, go inside the iframe, and enter in the description text
        WebElement descriptionIframe = findShadowElement("#description_editor-wysiwyg-iframe");
        Thread.sleep(1000);
        Driver.switchTo().frame(descriptionIframe);
        Thread.sleep(2000);
        WebElement editorBody = Driver.findElement(By.tagName("body"));
        editorBody.sendKeys("This is my image description");
        Thread.sleep(2000);

        //Navigate back to the main page
        Driver.switchTo().defaultContent();
        Thread.sleep(1000);

        //Find the tags box and enter in tags
        Driver.findElement(By.xpath("//*[@id=\"subjects\"]")).click();
        Thread.sleep(1000);
        Driver.findElement(By.xpath("//*[@id=\"subject_row\"]/input")).sendKeys("Image");
        Thread.sleep(2000);

        //Find submit button and click on it
        Driver.findElement(By.id("upload_button")).click();
        Thread.sleep(2000);

        //Take screenshot after attempting to access upload page and submitting file
        takeScreenshot("Upload_Image_File");
    }

    @Test
    void Upload_Video_File() throws InterruptedException, IOException
    {
        //Execute Login() function
        Login();

        //Use function to find upload button
        findShadowElement("a.upload").click();
        Thread.sleep(2000);

        //Upload video
        // String filepath = "C:\\Users\\Tristan\\Desktop\\FGCU Classes\\Software Testing\\Project Upload Files\\webpage.webm";
        String filepath = "C:\\Software Testing\\Upload Files\\webpage.webm";
        WebElement fileInput = findShadowElement("input[type='file']");
        fileInput.sendKeys(filepath);
        Thread.sleep(2000);

        //Enter in information required on red asterisk boxes
        Driver.findElement(By.id("description")).click();
        Thread.sleep(1000);

        //Find the description box, go inside the iframe, and enter in the description text
        WebElement descriptionIframe = findShadowElement("#description_editor-wysiwyg-iframe");
        Thread.sleep(1000);
        Driver.switchTo().frame(descriptionIframe);
        Thread.sleep(2000);
        WebElement editorBody = Driver.findElement(By.tagName("body"));
        editorBody.sendKeys("This is my video description");
        Thread.sleep(2000);

        //Navigate back to the main page
        Driver.switchTo().defaultContent();
        Thread.sleep(1000);

        //Find the tags box and enter in tags
        Driver.findElement(By.xpath("//*[@id=\"subjects\"]")).click();
        Thread.sleep(1000);
        Driver.findElement(By.xpath("//*[@id=\"subject_row\"]/input")).sendKeys("Video");
        Thread.sleep(2000);

        //Find submit button and click on it
        Driver.findElement(By.id("upload_button")).click();
        Thread.sleep(2000);

        //Take screenshot after attempting to access upload page and submitting file
        takeScreenshot("Upload_Video_File");
    }

    @Test
    void Upload_Text_File() throws InterruptedException, IOException
    {
        //Execute Login() function
        Login();

        //Use function to find upload button
        findShadowElement("a.upload").click();
        Thread.sleep(2000);

        //Upload text file
        // String filepath = "C:\\Users\\Tristan\\Desktop\\FGCU Classes\\Software Testing\\Project Upload Files\\Text File.txt";
        String filepath = "C:\\Software Testing\\Upload Files\\Text File.txt";
        WebElement fileInput = findShadowElement("input[type='file']");
        fileInput.sendKeys(filepath);
        Thread.sleep(2000);

        //Enter in information required on red asterisk boxes
        Driver.findElement(By.id("description")).click();
        Thread.sleep(1000);

        //Find the description box, go inside the iframe, and enter in the description text
        WebElement descriptionIframe = findShadowElement("#description_editor-wysiwyg-iframe");
        Thread.sleep(1000);
        Driver.switchTo().frame(descriptionIframe);
        Thread.sleep(2000);
        WebElement editorBody = Driver.findElement(By.tagName("body"));
        editorBody.sendKeys("This is my text description");
        Thread.sleep(2000);

        //Navigate back to the main page
        Driver.switchTo().defaultContent();
        Thread.sleep(1000);

        //Find the tags box and enter in tags
        Driver.findElement(By.xpath("//*[@id=\"subjects\"]")).click();
        Thread.sleep(1000);
        Driver.findElement(By.xpath("//*[@id=\"subject_row\"]/input")).sendKeys("Text");
        Thread.sleep(2000);

        //Find submit button and click on it
        Driver.findElement(By.id("upload_button")).click();
        Thread.sleep(2000);

        //Take screenshot after attempting to access upload page and submitting file
        takeScreenshot("Upload_Text_File");
    }

    @Test
    void Upload_Word_File() throws InterruptedException, IOException
    {
        //Execute Login() function
        Login();

        //Use function to find upload button
        findShadowElement("a.upload").click();
        Thread.sleep(2000);

        //Upload word document
        // String filepath = "C:\\Users\\Tristan\\Desktop\\FGCU Classes\\Software Testing\\Project Upload Files\\Word Document.docx";
        String filepath = "C:\\Software Testing\\Upload Files\\Word Document.docx";
        WebElement fileInput = findShadowElement("input[type='file']");
        fileInput.sendKeys(filepath);
        Thread.sleep(2000);

        //Enter in information required on red asterisk boxes
        Driver.findElement(By.id("description")).click();
        Thread.sleep(1000);

        //Find the description box, go inside the iframe, and enter in the description text
        WebElement descriptionIframe = findShadowElement("#description_editor-wysiwyg-iframe");
        Thread.sleep(1000);
        Driver.switchTo().frame(descriptionIframe);
        Thread.sleep(2000);
        WebElement editorBody = Driver.findElement(By.tagName("body"));
        editorBody.sendKeys("This is my word description");
        Thread.sleep(2000);

        //Navigate back to the main page
        Driver.switchTo().defaultContent();
        Thread.sleep(1000);

        //Find the tags box and enter in tags
        Driver.findElement(By.xpath("//*[@id=\"subjects\"]")).click();
        Thread.sleep(1000);
        Driver.findElement(By.xpath("//*[@id=\"subject_row\"]/input")).sendKeys("Word");
        Thread.sleep(2000);

        //Find submit button and click on it
        Driver.findElement(By.id("upload_button")).click();
        Thread.sleep(2000);

        //Take screenshot after attempting to access upload page and submitting file
        takeScreenshot("Upload_Word_File");
    }
}