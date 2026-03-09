package scenario;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.time.Duration;

public class Scenario5Test {

    WebDriver driver;
    WebDriverWait wait;
    String scenario = "scenario5";
    String excelPath = "testdata/data.xlsx";
    String email;
    String password;

    @BeforeClass
    public void setup() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        driver.manage().window().maximize();

        String[] creds = readCredentialsFromSheet(excelPath);
        email = creds[0];
        password = creds[1];
    }

    @Test
    public void changeAcademicCalendar() {
        try {
            driver.get("https://student.me.northeastern.edu/");
            ScreenshotUtil.takeScreenshot(driver, "screenshots/" + scenario + "/01_LandingPage.png");
            Thread.sleep(2000);

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("i0116"))).sendKeys(email);
            driver.findElement(By.id("idSIButton9")).click();
            Thread.sleep(2000);

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("i0118"))).sendKeys(password);
            driver.findElement(By.id("idSIButton9")).click();
            Thread.sleep(3000);

            ScreenshotUtil.takeScreenshot(driver, "screenshots/scenario1/02_AfterLogin.png");

            try {
                WebElement noTrustButton = wait.until(ExpectedConditions.elementToBeClickable(By.id("dont-trust-browser-button")));
                noTrustButton.click();
                System.out.println("✅ Clicked 'No, other people use this device'.");
                Thread.sleep(2000);
            } catch (Exception e) {
                System.out.println("ℹ️ 'No, other people use this device' prompt did not appear.");
            }

            try {
                WebElement staySignedInButton = wait.until(ExpectedConditions.elementToBeClickable(By.id("idSIButton9")));
                staySignedInButton.click();
                Thread.sleep(2000);
                ScreenshotUtil.takeScreenshot(driver, "screenshots/" + scenario + "/03_FinalPromptClicked.png");
                System.out.println("✅ Clicked final 'Yes' on Stay Signed In prompt.");
            } catch (Exception e) {
                System.out.println("ℹ️ Final 'Stay Signed In' prompt did not appear.");
            }

            try {
                WebElement resourcesLink = wait.until(ExpectedConditions.elementToBeClickable(
                        By.cssSelector("a[data-testid='link-resources']")));
                resourcesLink.click();
                Thread.sleep(2000);
                ScreenshotUtil.takeScreenshot(driver, "screenshots/" + scenario + "/04_ResourcesClicked.png");
                System.out.println("✅ Clicked on Resources link.");
            } catch (Exception e) {
                System.out.println("❌ Failed to click on Resources link: " + e.getMessage());
            }

            try {
                System.out.println("🔍 Waiting for 'Academics, Classes & Registration' tab...");
                WebElement academicsTab = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//span[contains(text(),'Academics, Classes')]")));
                academicsTab.click();
                ScreenshotUtil.takeScreenshot(driver, "screenshots/" + scenario + "/05_AcademicsTabClicked.png");
                System.out.println("✅ Clicked on 'Academics, Classes & Registration' tab.");
                Thread.sleep(2000);
            } catch (Exception e) {
                ScreenshotUtil.takeScreenshot(driver, "screenshots/" + scenario + "/XX_AcademicsTabError.png");
                System.out.println("❌ Failed to click on Academics tab: " + e.getMessage());
                Assert.fail("Could not proceed after Resources due to missing Academics tab.");
            }

            String mainTab = driver.getWindowHandle();
            System.out.println("🔍 Storing the main browser tab handle.");

            System.out.println("🖱️ Clicking on 'Academic Calendar' link (opens in new tab)...");
            wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Academic Calendar"))).click();
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            for (String handle : driver.getWindowHandles()) {
                if (!handle.equals(mainTab)) {
                    driver.switchTo().window(handle);
                    System.out.println("🧭 Switched to new tab.");
                    break;
                }
            }

            ScreenshotUtil.takeScreenshot(driver, "screenshots/" + scenario + "/05_CalendarTab.png");
            System.out.println("📸 Screenshot taken after switching to new tab.");

            try {
                WebElement firstRegistrarLink = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("(//a[contains(@href, '/article/academic-calendar')])[1]")));
                firstRegistrarLink.click();
                ScreenshotUtil.takeScreenshot(driver, "screenshots/" + scenario + "/06_RegistrarClicked.png");
                System.out.println("✅ Clicked on the Registrar Academic Calendar article link.");
            } catch (Exception e) {
                ScreenshotUtil.takeScreenshot(driver, "screenshots/" + scenario + "/06_RegistrarClickFailed.png");
                System.out.println("❌ Failed to click on Registrar link: " + e.getMessage());
            }

            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("window.scrollTo(0, document.body.scrollHeight * 0.2);");
            Thread.sleep(2000);
            ScreenshotUtil.takeScreenshot(driver, "screenshots/" + scenario + "/07_ScrolledTo20Percent.png");

            System.out.println("🔍 Attempting to scroll to 'Undergraduate (UG)' checkbox...");
            WebElement eelement = driver.findElement(By.id("trumba.spud.7.iframe")); 
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", eelement);
            System.out.println("✅ Scrolled to iframe containing the checkbox.");

            System.out.println("🔁 Waiting for iframe to be available and switching to it...");
            WebDriverWait wewait = new WebDriverWait(driver, Duration.ofSeconds(30));
            wewait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(By.id("trumba.spud.7.iframe")));
            System.out.println("✅ Switched to iframe.");

            System.out.println("🕵️ Looking for 'Undergraduate (UG)' checkbox...");
            int attempts2 = 0;
            boolean clicked2 = false;
            while (attempts2 < 3 && !clicked2) {
                try {
                    WebElement checkbox = wewait.until(ExpectedConditions.elementToBeClickable(By.xpath("//input[@id='mixItem0' and @class='twCalendarListCheckbox' and normalize-space(@aria-label)='Undergraduate (UG)']")));
                    System.out.println("✅ Checkbox found. Scrolling into view and attempting click...");
                    JavascriptExecutor ajs = (JavascriptExecutor) driver;
                    ajs.executeScript("arguments[0].scrollIntoView(true);", checkbox);
                    checkbox.click();
                    clicked2 = true;
                    System.out.println("✅ Checkbox clicked.");
                    assert !checkbox.isSelected() : "Checkbox was not unchecked successfully.";
                } catch (StaleElementReferenceException e) {
                    attempts2++;
                }
            }
            if (!clicked2) {
                System.out.println("❌ Failed to click checkbox after multiple attempts.");
            }

            Thread.sleep(5000);

            driver.switchTo().defaultContent();
            JavascriptExecutor jsExecutor = (JavascriptExecutor) driver;
            jsExecutor.executeScript("window.scrollTo(0, document.documentElement.scrollHeight);");
            try {
                wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(By.id("trumba.spud.2.iframe")));
                WebElement table = wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("twEaTable")));
                WebElement addToCalendarButton = table.findElement(By.xpath(".//button[contains(@id, 'buttonAtmc')]"));
                assert addToCalendarButton != null : "'Add to My Calendar' button is not found in the DOM.";
                assert addToCalendarButton.isDisplayed() : "'Add to My Calendar' button is not visible.";
                System.out.println("Button text: " + addToCalendarButton.getText());
                System.out.println("'Add to My Calendar' button is present and visible.");
            } catch (Exception e) {
                System.out.println("'Add to My Calendar' button was not found or not visible within the timeout period.");
            }
            Thread.sleep(25000);

        } catch (Exception e) {
            ScreenshotUtil.takeScreenshot(driver, "screenshots/" + scenario + "/09_ErrorOccurred.png");
            e.printStackTrace();
            Assert.fail("❌ Scenario failed: " + e.getMessage());
        }
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) driver.quit();
    }

    private String[] readCredentialsFromSheet(String filePath) {
        String[] creds = new String[2];
        try (FileInputStream file = new FileInputStream(new File(filePath));
             Workbook wb = new XSSFWorkbook(file)) {
            Row row = wb.getSheetAt(0).getRow(1);
            creds[0] = row.getCell(0).toString();
            creds[1] = row.getCell(1).toString();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return creds;
    }
}
