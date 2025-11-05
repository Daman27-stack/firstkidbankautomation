package banklogintest;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.By;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import io.github.bonigarcia.wdm.WebDriverManager;
import java.time.Duration;

public class SimpleLoginAutomation {
    private static WebDriver driver;
    private static WebDriverWait wait;
    private static JavascriptExecutor js;
    
    public static void main(String[] args) {
        setupDriver();
        try {
            loginAndAutomateFirstKidBank();
            System.out.println("✅ FirstKidBank automation completed!");
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        } finally {
            driver.quit();
        }
    }
    
    private static void setupDriver() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-blink-features=AutomationControlled");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        js = (JavascriptExecutor) driver;
        driver.manage().window().maximize();
    }
    
    private static void loginAndAutomateFirstKidBank() throws Exception {
        System.out.println("🏦 Navigating to FirstKidBank...");
        driver.get("http://firstkidbank.com/");
        Thread.sleep(3000);
        
        System.out.println("📄 Page: " + driver.getTitle());
        
        // Try JavaScript-based login
        try {
            // Find username field using multiple strategies
            WebElement usernameField = null;
            String[] selectors = {
                "input[type='text']",
                "input[name='username']", 
                "input[name='user']",
                "input[name='email']",
                "#username",
                "#user"
            };
            
            for (String selector : selectors) {
                try {
                    usernameField = driver.findElement(By.cssSelector(selector));
                    if (usernameField.isDisplayed()) {
                        System.out.println("✅ Found username field: " + selector);
                        break;
                    }
                } catch (Exception ignored) {}
            }
            
            if (usernameField != null) {
                // Scroll to element and make it visible
                js.executeScript("arguments[0].scrollIntoView(true);", usernameField);
                Thread.sleep(500);
                
                // Use JavaScript to set value if normal click doesn't work
                try {
                    usernameField.click();
                    usernameField.clear();
                    usernameField.sendKeys("shriya55");
                } catch (Exception e) {
                    js.executeScript("arguments[0].value = 'shriya55';", usernameField);
                }
                System.out.println("✅ Username entered");
                
                // Find password field
                WebElement passwordField = driver.findElement(By.cssSelector("input[type='password']"));
                js.executeScript("arguments[0].scrollIntoView(true);", passwordField);
                Thread.sleep(500);
                
                try {
                    passwordField.click();
                    passwordField.clear();
                    passwordField.sendKeys("damanaditya1212");
                } catch (Exception e) {
                    js.executeScript("arguments[0].value = 'damanaditya1212';", passwordField);
                }
                System.out.println("✅ Password entered");
                
                // Submit form
                try {
                    WebElement submitBtn = driver.findElement(By.cssSelector("button[type='submit'], input[type='submit']"));
                    submitBtn.click();
                } catch (Exception e) {
                    // Try pressing Enter
                    passwordField.sendKeys(Keys.ENTER);
                }
                
                System.out.println("✅ Login submitted");
                Thread.sleep(5000);
                
                // Check if login was successful
                if (!driver.getCurrentUrl().contains("session/new")) {
                    System.out.println("✅ Login successful! Current URL: " + driver.getCurrentUrl());
                    
                    // Now try to create child accounts and transfer money
                    createChildAccountsAndTransfer();
                } else {
                    System.out.println("⚠️ Still on login page - check credentials");
                }
            }
        } catch (Exception e) {
            System.out.println("❌ Login failed: " + e.getMessage());
        }
    }
    
    private static void createChildAccountsAndTransfer() throws Exception {
        System.out.println("👶 Looking for child account creation...");
        Thread.sleep(2000);
        
        // Look for common child account creation elements
        String[] childSelectors = {
            "a[href*='child']", "button[class*='child']", 
            "a[href*='add']", "button[class*='add']",
            "*[class*='new-child']", "*[class*='add-child']"
        };
        
        for (String selector : childSelectors) {
            try {
                WebElement element = driver.findElement(By.cssSelector(selector));
                if (element.isDisplayed()) {
                    System.out.println("✅ Found potential child creation element: " + selector);
                    element.click();
                    Thread.sleep(2000);
                    break;
                }
            } catch (Exception ignored) {}
        }
        
        System.out.println("💰 Looking for money transfer options...");
        
        // Look for transfer/money movement options
        String[] transferSelectors = {
            "a[href*='transfer']", "button[class*='transfer']",
            "a[href*='send']", "button[class*='send']",
            "*[class*='money']", "*[class*='payment']"
        };
        
        for (String selector : transferSelectors) {
            try {
                WebElement element = driver.findElement(By.cssSelector(selector));
                if (element.isDisplayed()) {
                    System.out.println("✅ Found potential transfer element: " + selector);
                    element.click();
                    Thread.sleep(2000);
                    break;
                }
            } catch (Exception ignored) {}
        }
        
        System.out.println("✅ Automation exploration completed");
    }
}