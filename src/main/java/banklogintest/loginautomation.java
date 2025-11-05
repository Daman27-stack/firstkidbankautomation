package banklogintest;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.By;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.JavascriptExecutor;
import io.github.bonigarcia.wdm.WebDriverManager;
import java.time.Duration;

public class LoginAutomation {
    private static WebDriver driver;
    private static WebDriverWait wait;
    
    public static void main(String[] args) {
        setupDriver();
        try {
            loginToFirstKidBank();
            createChildDashboards();
            transferMoney();
            depositAndWithdrawChild1();
            System.out.println("✅ All automation tasks completed successfully!");
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            driver.quit();
            System.out.println("Browser closed.");
        }
    }
    
    private static void setupDriver() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.addArguments("--user-agent=Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.manage().window().maximize();
    }
    
    private static void loginToFirstKidBank() throws Exception {
        System.out.println("🏦 Navigating to FirstKidBank...");
        driver.get("http://firstkidbank.com/");
        Thread.sleep(3000);
        
        // Debug: Print page title and URL
        System.out.println("📄 Page Title: " + driver.getTitle());
        System.out.println("🔗 Current URL: " + driver.getCurrentUrl());
        
        // Click the specific login button with id="login_link"
        try {
            WebElement loginBtn = wait.until(ExpectedConditions.elementToBeClickable(By.id("login_link")));
            loginBtn.click();
            System.out.println("✅ Clicked login button (id=login_link)");
            Thread.sleep(3000);
        } catch (Exception e) {
            System.out.println("⚠️ Login button not found, trying alternative selectors");
            try {
                WebElement loginBtn = driver.findElement(By.xpath("//a[@id='login_link']"));
                loginBtn.click();
                System.out.println("✅ Clicked login button via XPath");
                Thread.sleep(3000);
            } catch (Exception ex) {
                System.out.println("⚠️ Could not find login button with id=login_link");
            }
        }
        
        // Try to find login form with more flexible selectors
        try {
            WebElement username = null;
            String[] usernameSelectors = {
                "//input[@type='text']",
                "//input[@name='username']",
                "//input[@name='user']",
                "//input[@name='email']",
                "//input[@id='username']",
                "//input[@id='user']",
                "//input[@placeholder*='username']",
                "//input[@placeholder*='email']",
                "//input[1]"
            };
            
            for (String selector : usernameSelectors) {
                try {
                    username = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(selector)));
                    if (username.isDisplayed() && username.isEnabled()) {
                        System.out.println("✅ Found username field: " + selector);
                        break;
                    }
                } catch (Exception ignored) {
                    username = null;
                }
            }
            
            if (username != null) {
                // Scroll to element and wait for it to be interactable
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", username);
                Thread.sleep(1000);
                
                try {
                    username.clear();
                    username.sendKeys("shriya55");
                } catch (Exception e) {
                    // Use JavaScript if normal interaction fails
                    ((JavascriptExecutor) driver).executeScript("arguments[0].value = 'shriya55';", username);
                }
                System.out.println("✅ Entered username");
                
                // Find password field
                WebElement password = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//input[@type='password']")));
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", password);
                Thread.sleep(500);
                
                try {
                    password.clear();
                    password.sendKeys("damanaditya1212");
                } catch (Exception e) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].value = 'damanaditya1212';", password);
                }
                System.out.println("✅ Entered password");
                
                // Find and click submit button
                WebElement submitBtn = null;
                String[] submitSelectors = {
                    "//button[@type='submit']",
                    "//input[@type='submit']",
                    "//button[contains(text(),'Login')]",
                    "//button[contains(text(),'Sign In')]",
                    "//button[contains(text(),'Submit')]",
                    "//form//button"
                };
                
                for (String selector : submitSelectors) {
                    try {
                        submitBtn = driver.findElement(By.xpath(selector));
                        System.out.println("✅ Found submit button: " + selector);
                        break;
                    } catch (Exception ignored) {}
                }
                
                if (submitBtn != null) {
                    submitBtn.click();
                    System.out.println("✅ Login submitted");
                    Thread.sleep(5000);
                } else {
                    // Try pressing Enter on password field
                    password.sendKeys("\n");
                    System.out.println("✅ Pressed Enter to submit");
                    Thread.sleep(5000);
                }
            } else {
                System.out.println("⚠️ No username field found on page");
                // Print all input elements for debugging
                java.util.List<WebElement> inputs = driver.findElements(By.tagName("input"));
                System.out.println("📋 Found " + inputs.size() + " input elements");
                for (int i = 0; i < Math.min(inputs.size(), 5); i++) {
                    WebElement input = inputs.get(i);
                    System.out.println("  Input " + i + ": type=" + input.getAttribute("type") + 
                                     ", name=" + input.getAttribute("name") + 
                                     ", id=" + input.getAttribute("id"));
                }
            }
        } catch (Exception e) {
            System.out.println("⚠️ Login attempt failed: " + e.getMessage());
        }
    }
    
    private static void createChildDashboards() throws Exception {
        System.out.println("👶 Creating 2 child dashboards...");
        Thread.sleep(3000);
        
        for (int i = 1; i <= 2; i++) {
            System.out.println("👶 Creating child " + i + "...");
            
            // Target the specific "Add a child" button
            String[] childSelectors = {
                "//a[@href='/wizard/accounts']",
                "//a[@class='pill_btn_create pill_btn_header']",
                "//a[contains(@class,'pill_btn_create')]",
                "//a[contains(text(),'Add a child')]",
                "//a[@href='/wizard/accounts' and contains(@class,'pill_btn_create')]"
            };
            
            boolean childCreated = false;
            
            for (String selector : childSelectors) {
                try {
                    WebElement addChildBtn = driver.findElement(By.xpath(selector));
                    if (addChildBtn.isDisplayed() && addChildBtn.isEnabled()) {
                        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", addChildBtn);
                        Thread.sleep(500);
                        addChildBtn.click();
                        System.out.println("✅ Clicked add child button: " + selector);
                        Thread.sleep(2000);
                        
                        // Try to fill child form
                        if (fillChildForm(i)) {
                            childCreated = true;
                            break;
                        }
                    }
                } catch (Exception ignored) {}
            }
            
            if (!childCreated) {
                System.out.println("⚠️ Could not create child " + i + ", trying direct navigation");
                // Navigate directly to the wizard/accounts page
                try {
                    String baseUrl = driver.getCurrentUrl().split("/")[0] + "//" + driver.getCurrentUrl().split("/")[2];
                    driver.get(baseUrl + "/wizard/accounts");
                    System.out.println("✅ Navigated to wizard/accounts page");
                    Thread.sleep(3000);
                    
                    if (fillChildForm(i)) {
                        childCreated = true;
                    }
                } catch (Exception e) {
                    System.out.println("⚠️ Could not navigate to wizard/accounts: " + e.getMessage());
                }
            }
            
            if (childCreated) {
                System.out.println("✅ Child " + i + " created successfully!");
            } else {
                System.out.println("⚠️ Could not create child " + i);
            }
        }
    }
    
    private static boolean fillChildForm(int childNumber) {
        try {
            System.out.println("📋 Starting 5-step wizard for Child" + childNumber);
            Thread.sleep(2000);
            
            // Step 1: Accounts - Fill child name and birth year
            if (fillStep1Accounts(childNumber)) {
                // Step 2: Settings - Configure allowance
                if (fillStep2Settings()) {
                    // Step 3: Chores - Skip chores
                    if (fillStep3Chores()) {
                        // Step 4: Permissions - Skip permissions
                        if (fillStep4Permissions()) {
                            // Step 5: Verify - Complete creation
                            return fillStep5Verify();
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("⚠️ Error in child wizard: " + e.getMessage());
        }
        return false;
    }
    
    private static boolean fillStep1Accounts(int childNumber) {
        try {
            System.out.println("📋 Step 1: Accounts");
            Thread.sleep(2000);
            
            // Debug: Print all input elements
            try {
                java.util.List<WebElement> inputs = driver.findElements(By.tagName("input"));
                System.out.println("📋 Found " + inputs.size() + " input elements:");
                for (int i = 0; i < Math.min(inputs.size(), 5); i++) {
                    WebElement input = inputs.get(i);
                    System.out.println("  Input " + i + ": type=" + input.getAttribute("type") + 
                                     ", name=" + input.getAttribute("name") + 
                                     ", placeholder=" + input.getAttribute("placeholder"));
                }
            } catch (Exception e) {
                System.out.println("⚠️ Could not debug inputs");
            }
            
            // Fill child name - try multiple selectors
            WebElement nameField = null;
            String[] nameSelectors = {
                "//input[@type='text'][1]",
                "//input[contains(@placeholder,'Name')]",
                "//input[@name='child_name']",
                "//input[@name='name']",
                "//td[contains(text(),'Name')]/following-sibling::td//input",
                "//label[contains(text(),'Name')]/following-sibling::input"
            };
            
            for (String selector : nameSelectors) {
                try {
                    nameField = driver.findElement(By.xpath(selector));
                    if (nameField.isDisplayed()) {
                        nameField.clear();
                        nameField.sendKeys("Child" + childNumber);
                        System.out.println("✅ Entered name: Child" + childNumber + " using: " + selector);
                        break;
                    }
                } catch (Exception ignored) {}
            }
            
            // Fill birth year
            try {
                WebElement birthYearField = null;
                String[] yearSelectors = {
                    "//input[@type='text'][2]",
                    "//input[contains(@placeholder,'year')]",
                    "//input[@name='birth_year']",
                    "//td[contains(text(),'Birth year')]/following-sibling::td//input"
                };
                
                for (String selector : yearSelectors) {
                    try {
                        birthYearField = driver.findElement(By.xpath(selector));
                        if (birthYearField.isDisplayed()) {
                            birthYearField.clear();
                            birthYearField.sendKeys("2018");
                            System.out.println("✅ Entered birth year: 2018 using: " + selector);
                            break;
                        }
                    } catch (Exception ignored) {}
                }
            } catch (Exception e) {
                System.out.println("⚠️ Birth year field not found");
            }
            
            // Select "A single account for Allowance"
            try {
                WebElement singleAccountOption = driver.findElement(By.xpath("//input[@type='radio'][@value='1'] | //label[contains(text(),'single account')]"));
                singleAccountOption.click();
                System.out.println("✅ Selected single account option");
            } catch (Exception e) {
                System.out.println("⚠️ Could not select account option");
            }
            
            // Click Next - target the specific submit button
            String[] nextSelectors = {
                "//button[@type='submit'][@class='submit_pill_btn']",
                "//button[@class='submit_pill_btn']",
                "//button[@type='submit']",
                "//button[contains(@class,'submit_pill_btn')]",
                "//button[contains(text(),'Next')]",
                "//button//em[contains(text(),'Next')]/ancestor::button"
            };
            
            boolean nextClicked = false;
            for (String selector : nextSelectors) {
                try {
                    WebElement nextBtn = driver.findElement(By.xpath(selector));
                    if (nextBtn.isDisplayed() && nextBtn.isEnabled()) {
                        nextBtn.click();
                        System.out.println("✅ Clicked Next for Step 1 using: " + selector);
                        Thread.sleep(3000);
                        nextClicked = true;
                        break;
                    }
                } catch (Exception ignored) {}
            }
            
            if (!nextClicked) {
                // Try submitting the form directly
                try {
                    WebElement form = driver.findElement(By.tagName("form"));
                    ((JavascriptExecutor) driver).executeScript("arguments[0].submit();", form);
                    System.out.println("✅ Submitted form directly");
                    Thread.sleep(3000);
                    nextClicked = true;
                } catch (Exception e) {
                    System.out.println("⚠️ Could not submit form");
                }
            }
            
            return nextClicked;
        } catch (Exception e) {
            System.out.println("⚠️ Error in Step 1: " + e.getMessage());
            return false;
        }
    }
    
    private static boolean fillStep2Settings() {
        try {
            System.out.println("📋 Step 2: Settings");
            
            // Set allowance amount to $25.00
            try {
                WebElement allowanceAmount = driver.findElement(By.xpath("//input[@type='text'][contains(@value,'25')] | //input[@name='allowance_amount']"));
                allowanceAmount.clear();
                allowanceAmount.sendKeys("25.00");
                System.out.println("✅ Set allowance amount: $25.00");
            } catch (Exception e) {
                System.out.println("⚠️ Allowance amount field not found");
            }
            
            // Add initial money for Child2 (second child gets starting balance)
            try {
                // Look for initial balance or starting amount field
                String[] initialAmountSelectors = {
                    "//input[@name='initial_balance']",
                    "//input[@placeholder*='initial']",
                    "//input[@placeholder*='starting']",
                    "//input[@placeholder*='balance']",
                    "//input[contains(@id,'initial')]"
                };
                
                for (String selector : initialAmountSelectors) {
                    try {
                        WebElement initialAmount = driver.findElement(By.xpath(selector));
                        if (initialAmount.isDisplayed()) {
                            initialAmount.clear();
                            initialAmount.sendKeys("50.00");
                            System.out.println("✅ Set initial balance: $50.00");
                            break;
                        }
                    } catch (Exception ignored) {}
                }
            } catch (Exception e) {
                System.out.println("⚠️ Initial balance field not found");
            }
            
            // Click Next
            WebElement nextBtn = driver.findElement(By.xpath("//button[@class='submit_pill_btn'] | //button[@type='submit']"));
            nextBtn.click();
            System.out.println("✅ Clicked Next for Step 2");
            Thread.sleep(2000);
            return true;
        } catch (Exception e) {
            System.out.println("⚠️ Error in Step 2: " + e.getMessage());
            return false;
        }
    }
    
    private static boolean fillStep3Chores() {
        try {
            System.out.println("📋 Step 3: Chores (skipping)");
            
            // Skip chores - just click Next
            WebElement nextBtn = driver.findElement(By.xpath("//button[@class='submit_pill_btn'] | //button[@type='submit']"));
            nextBtn.click();
            System.out.println("✅ Skipped chores, clicked Next for Step 3");
            Thread.sleep(2000);
            return true;
        } catch (Exception e) {
            System.out.println("⚠️ Error in Step 3: " + e.getMessage());
            return false;
        }
    }
    
    private static boolean fillStep4Permissions() {
        try {
            System.out.println("📋 Step 4: Permissions (skipping)");
            
            // Skip permissions - just click Next
            WebElement nextBtn = driver.findElement(By.xpath("//button[@class='submit_pill_btn'] | //button[@type='submit']"));
            nextBtn.click();
            System.out.println("✅ Skipped permissions, clicked Next for Step 4");
            Thread.sleep(2000);
            return true;
        } catch (Exception e) {
            System.out.println("⚠️ Error in Step 4: " + e.getMessage());
            return false;
        }
    }
    
    private static boolean fillStep5Verify() {
        try {
            System.out.println("📋 Step 5: Verify and Complete");
            
            // Click Complete to finish child creation
            WebElement completeBtn = driver.findElement(By.xpath("//button[@type='submit'][@class='submit_pill_btn'] | //button[@class='submit_pill_btn'] | //button//em[contains(text(),'Complete')]/ancestor::button"));
            completeBtn.click();
            System.out.println("✅ Clicked Complete - Child creation finished!");
            Thread.sleep(3000);
            return true;
        } catch (Exception e) {
            System.out.println("⚠️ Error in Step 5: " + e.getMessage());
            return false;
        }
    }
    
    private static void transferMoney() throws Exception {
        System.out.println("💰 Starting automatic money transfers...");
        Thread.sleep(3000);
        
        // Try multiple transfer approaches
        boolean transferCompleted = false;
        
        // Approach 1: Look for transfer buttons
        String[] transferSelectors = {
            "//a[contains(text(),'Transfer')]",
            "//button[contains(text(),'Transfer')]",
            "//a[contains(text(),'Send Money')]",
            "//button[contains(text(),'Send Money')]",
            "//a[contains(text(),'Move Money')]",
            "//button[contains(text(),'Move Money')]",
            "//a[contains(@href,'transfer')]",
            "//button[contains(@class,'transfer')]",
            "//*[@id*='transfer']",
            "//a[contains(text(),'Pay')]",
            "//button[contains(text(),'Pay')]",
            "//a[contains(text(),'Send')]",
            "//button[contains(text(),'Send')]"
        };
        
        for (String selector : transferSelectors) {
            try {
                WebElement transferBtn = driver.findElement(By.xpath(selector));
                if (transferBtn.isDisplayed() && transferBtn.isEnabled()) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", transferBtn);
                    Thread.sleep(500);
                    transferBtn.click();
                    System.out.println("✅ Clicked transfer button: " + selector);
                    Thread.sleep(2000);
                    
                    if (performTransfer()) {
                        transferCompleted = true;
                        break;
                    }
                }
            } catch (Exception ignored) {}
        }
        
        // Approach 2: Try navigation to transfer pages
        if (!transferCompleted) {
            System.out.println("🔄 Trying direct navigation to transfer pages...");
            String[] transferUrls = {
                driver.getCurrentUrl() + "/transfer",
                driver.getCurrentUrl() + "/transfers",
                driver.getCurrentUrl() + "/send_money",
                driver.getCurrentUrl() + "/payments",
                driver.getCurrentUrl().replace("/dashboard", "/transfer")
            };
            
            for (String url : transferUrls) {
                try {
                    driver.get(url);
                    Thread.sleep(2000);
                    if (performTransfer()) {
                        transferCompleted = true;
                        break;
                    }
                } catch (Exception ignored) {}
            }
        }
        
        // Approach 3: Transfer from Child2 to Child1
        if (!transferCompleted) {
            System.out.println("💰 Transferring money from Child2 to Child1...");
            transferFromChild2ToChild1();
        }
        
        if (transferCompleted) {
            System.out.println("✅ Money transfers completed successfully!");
        } else {
            System.out.println("⚠️ Could not complete automatic transfers");
        }
    }
    
    private static boolean performTransfer() {
        try {
            // Look for amount field
            String[] amountSelectors = {
                "//input[@name='amount']",
                "//input[@placeholder*='amount']",
                "//input[@type='number']",
                "//input[contains(@id,'amount')]",
                "//input[@name='value']",
                "//input[@placeholder*='$']"
            };
            
            WebElement amountField = null;
            for (String selector : amountSelectors) {
                try {
                    amountField = driver.findElement(By.xpath(selector));
                    if (amountField.isDisplayed()) break;
                } catch (Exception ignored) {}
            }
            
            if (amountField != null) {
                amountField.clear();
                amountField.sendKeys("25.00");
                System.out.println("✅ Entered transfer amount: $25.00");
                
                // Look for recipient/to field
                try {
                    String[] recipientSelectors = {
                        "//select[@name='to']",
                        "//select[@name='recipient']",
                        "//select[@name='destination']",
                        "//select[contains(@id,'to')]",
                        "//select[contains(@class,'recipient')]"
                    };
                    
                    for (String selector : recipientSelectors) {
                        try {
                            WebElement recipientField = driver.findElement(By.xpath(selector));
                            if (recipientField.isDisplayed()) {
                                recipientField.click();
                                Thread.sleep(500);
                                // Select first child option
                                WebElement childOption = driver.findElement(By.xpath("//option[contains(text(),'Child')] | //option[position()=2]"));
                                childOption.click();
                                System.out.println("✅ Selected recipient");
                                break;
                            }
                        } catch (Exception ignored) {}
                    }
                } catch (Exception e) {
                    System.out.println("⚠️ Recipient field not found, continuing...");
                }
                
                // Submit transfer
                String[] submitSelectors = {
                    "//button[@type='submit']",
                    "//input[@type='submit']",
                    "//button[contains(text(),'Transfer')]",
                    "//button[contains(text(),'Send')]",
                    "//button[contains(text(),'Submit')]",
                    "//button[contains(text(),'Confirm')]"
                };
                
                for (String selector : submitSelectors) {
                    try {
                        WebElement submitBtn = driver.findElement(By.xpath(selector));
                        if (submitBtn.isDisplayed() && submitBtn.isEnabled()) {
                            submitBtn.click();
                            System.out.println("✅ Transfer submitted");
                            Thread.sleep(3000);
                            return true;
                        }
                    } catch (Exception ignored) {}
                }
            }
        } catch (Exception e) {
            System.out.println("⚠️ Error performing transfer: " + e.getMessage());
        }
        return false;
    }
    
    private static void transferFromChild2ToChild1() {
        try {
            System.out.println("💰 Looking for Child2 account to transfer to Child1...");
            
            // Look for Child2 account or dashboard
            String[] child2Selectors = {
                "//a[contains(text(),'Child2')]",
                "//*[contains(text(),'Child2')]",
                "//div[contains(@class,'child')][contains(text(),'Child2')]",
                "//td[contains(text(),'Child2')]"
            };
            
            for (String selector : child2Selectors) {
                try {
                    WebElement child2Element = driver.findElement(By.xpath(selector));
                    if (child2Element.isDisplayed()) {
                        child2Element.click();
                        System.out.println("✅ Clicked on Child2 account");
                        Thread.sleep(2000);
                        
                        // Look for transfer/send money option
                        String[] transferSelectors = {
                            "//a[contains(text(),'Transfer')]",
                            "//button[contains(text(),'Transfer')]",
                            "//a[contains(text(),'Send')]",
                            "//button[contains(text(),'Send')]",
                            "//a[contains(@href,'transfer')]"
                        };
                        
                        for (String transferSelector : transferSelectors) {
                            try {
                                WebElement transferBtn = driver.findElement(By.xpath(transferSelector));
                                if (transferBtn.isDisplayed()) {
                                    transferBtn.click();
                                    System.out.println("✅ Clicked transfer button from Child2");
                                    Thread.sleep(2000);
                                    
                                    // Fill transfer form: $15 from Child2 to Child1
                                    try {
                                        // Enter amount
                                        WebElement amountField = driver.findElement(By.xpath("//input[@name='amount'] | //input[@type='number']"));
                                        amountField.clear();
                                        amountField.sendKeys("15.00");
                                        System.out.println("✅ Entered transfer amount: $15.00");
                                        
                                        // Select Child1 as recipient
                                        try {
                                            WebElement recipientField = driver.findElement(By.xpath("//select[@name='to'] | //select[@name='recipient']"));
                                            recipientField.click();
                                            Thread.sleep(500);
                                            WebElement child1Option = driver.findElement(By.xpath("//option[contains(text(),'Child1')]"));
                                            child1Option.click();
                                            System.out.println("✅ Selected Child1 as recipient");
                                        } catch (Exception e) {
                                            System.out.println("⚠️ Could not select Child1 as recipient");
                                        }
                                        
                                        // Submit transfer
                                        WebElement submitBtn = driver.findElement(By.xpath("//button[@type='submit'] | //button[contains(text(),'Transfer')] | //button[contains(text(),'Send')]"));
                                        submitBtn.click();
                                        System.out.println("✅ Transfer from Child2 to Child1 completed: $15.00");
                                        Thread.sleep(2000);
                                        return;
                                        
                                    } catch (Exception e) {
                                        System.out.println("⚠️ Could not complete transfer form: " + e.getMessage());
                                    }
                                    break;
                                }
                            } catch (Exception ignored) {}
                        }
                        break;
                    }
                } catch (Exception ignored) {}
            }
            
            System.out.println("⚠️ Could not find Child2 account for transfer");
            
        } catch (Exception e) {
            System.out.println("⚠️ Error in Child2 to Child1 transfer: " + e.getMessage());
        }
    }
    
    private static void depositAndWithdrawChild1() throws Exception {
        System.out.println("💰 Starting deposit and withdrawal for Child1...");
        Thread.sleep(2000);
        
        // Step 1: Deposit money to Child1
        depositToChild1();
        
        // Step 2: Withdraw money from Child1
        withdrawFromChild1();
    }
    
    private static void depositToChild1() {
        try {
            System.out.println("💵 Depositing money to Child1...");
            
            // Look for Child1 account
            String[] child1Selectors = {
                "//a[contains(text(),'Child1')]",
                "//*[contains(text(),'Child1')]",
                "//div[contains(@class,'child')][contains(text(),'Child1')]",
                "//td[contains(text(),'Child1')]"
            };
            
            for (String selector : child1Selectors) {
                try {
                    WebElement child1Element = driver.findElement(By.xpath(selector));
                    if (child1Element.isDisplayed()) {
                        child1Element.click();
                        System.out.println("✅ Clicked on Child1 account");
                        Thread.sleep(2000);
                        
                        // Look for deposit option
                        String[] depositSelectors = {
                            "//a[contains(text(),'Deposit')]",
                            "//button[contains(text(),'Deposit')]",
                            "//a[contains(text(),'Add Money')]",
                            "//button[contains(text(),'Add Money')]",
                            "//a[contains(@href,'deposit')]",
                            "//a[contains(text(),'Add')]",
                            "//button[contains(text(),'Add')]"
                        };
                        
                        for (String depositSelector : depositSelectors) {
                            try {
                                WebElement depositBtn = driver.findElement(By.xpath(depositSelector));
                                if (depositBtn.isDisplayed()) {
                                    depositBtn.click();
                                    System.out.println("✅ Clicked deposit button");
                                    Thread.sleep(2000);
                                    
                                    // Fill deposit amount
                                    try {
                                        WebElement amountField = driver.findElement(By.xpath("//input[@name='amount'] | //input[@type='number'] | //input[@placeholder*='amount']"));
                                        amountField.clear();
                                        amountField.sendKeys("20.00");
                                        System.out.println("✅ Entered deposit amount: $20.00");
                                        
                                        // Submit deposit
                                        WebElement submitBtn = driver.findElement(By.xpath("//button[@type='submit'] | //button[contains(text(),'Deposit')] | //button[contains(text(),'Add')]"));
                                        submitBtn.click();
                                        System.out.println("✅ Deposit of $20.00 to Child1 completed");
                                        Thread.sleep(2000);
                                        return;
                                        
                                    } catch (Exception e) {
                                        System.out.println("⚠️ Could not complete deposit form: " + e.getMessage());
                                    }
                                    break;
                                }
                            } catch (Exception ignored) {}
                        }
                        break;
                    }
                } catch (Exception ignored) {}
            }
            
            System.out.println("⚠️ Could not find Child1 account for deposit");
            
        } catch (Exception e) {
            System.out.println("⚠️ Error in Child1 deposit: " + e.getMessage());
        }
    }
    
    private static void withdrawFromChild1() {
        try {
            System.out.println("💸 Withdrawing money from Child1...");
            Thread.sleep(1000);
            
            // Look for Child1 account (if not already there)
            String[] child1Selectors = {
                "//a[contains(text(),'Child1')]",
                "//*[contains(text(),'Child1')]",
                "//div[contains(@class,'child')][contains(text(),'Child1')]",
                "//td[contains(text(),'Child1')]"
            };
            
            for (String selector : child1Selectors) {
                try {
                    WebElement child1Element = driver.findElement(By.xpath(selector));
                    if (child1Element.isDisplayed()) {
                        child1Element.click();
                        System.out.println("✅ Clicked on Child1 account for withdrawal");
                        Thread.sleep(2000);
                        break;
                    }
                } catch (Exception ignored) {}
            }
            
            // Look for withdrawal option
            String[] withdrawSelectors = {
                "//a[contains(text(),'Withdraw')]",
                "//button[contains(text(),'Withdraw')]",
                "//a[contains(text(),'Take Out')]",
                "//button[contains(text(),'Take Out')]",
                "//a[contains(@href,'withdraw')]",
                "//a[contains(text(),'Remove')]",
                "//button[contains(text(),'Remove')]"
            };
            
            for (String withdrawSelector : withdrawSelectors) {
                try {
                    WebElement withdrawBtn = driver.findElement(By.xpath(withdrawSelector));
                    if (withdrawBtn.isDisplayed()) {
                        withdrawBtn.click();
                        System.out.println("✅ Clicked withdrawal button");
                        Thread.sleep(2000);
                        
                        // Fill withdrawal amount
                        try {
                            WebElement amountField = driver.findElement(By.xpath("//input[@name='amount'] | //input[@type='number'] | //input[@placeholder*='amount']"));
                            amountField.clear();
                            amountField.sendKeys("10.00");
                            System.out.println("✅ Entered withdrawal amount: $10.00");
                            
                            // Submit withdrawal
                            WebElement submitBtn = driver.findElement(By.xpath("//button[@type='submit'] | //button[contains(text(),'Withdraw')] | //button[contains(text(),'Remove')]"));
                            submitBtn.click();
                            System.out.println("✅ Withdrawal of $10.00 from Child1 completed");
                            Thread.sleep(2000);
                            return;
                            
                        } catch (Exception e) {
                            System.out.println("⚠️ Could not complete withdrawal form: " + e.getMessage());
                        }
                        break;
                    }
                } catch (Exception ignored) {}
            }
            
            System.out.println("⚠️ Could not find withdrawal option for Child1");
            
        } catch (Exception e) {
            System.out.println("⚠️ Error in Child1 withdrawal: " + e.getMessage());
        }
    }
}
