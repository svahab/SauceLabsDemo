package com.saucelabs.tests;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import com.saucelabs.pages.InventoryPage;
import com.saucelabs.pages.LoginPage;

import io.github.bonigarcia.wdm.WebDriverManager;
import utils.ConfigReader;

public class BaseTest {

    public static final String STANDARD_USER = "standard_user";
    public static final String LOCKED_OUT_USER = "locked_out_user";
    public static final String PASSWORD = "secret_sauce";

    protected WebDriver driver;

    /** GitHub Actions (and most CI systems) set CI=true; there's no display to run a headed browser against. */
    private static final boolean RUNNING_IN_CI = "true".equalsIgnoreCase(System.getenv("CI"));

    @BeforeMethod
    public void setUp() {
        String browser = ConfigReader.getBrowser();
        if ("firefox".equalsIgnoreCase(browser)) {
            WebDriverManager.firefoxdriver().setup();
            driver = new FirefoxDriver();
        } else {
            WebDriverManager.chromedriver().setup();
            driver = new ChromeDriver(buildChromeOptions());
        }

        if (RUNNING_IN_CI) {
            driver.manage().window().setSize(new org.openqa.selenium.Dimension(1920, 1080));
        } else {
            driver.manage().window().maximize();
        }
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(ConfigReader.getExplicitWaitSeconds()));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(ConfigReader.getPageLoadTimeoutSeconds()));
        driver.get(ConfigReader.getBaseUrl());
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    public WebDriver getDriver() {
        return driver;
    }

    /**
     * The test credentials (e.g. "secret_sauce") match Chrome's known-leaked-password
     * list, so Chrome's own Password Manager pops up a "Change your password" dialog
     * after every login and blocks subsequent element interaction. These prefs/flags
     * disable that UI so the suite can run unattended.
     */
    private ChromeOptions buildChromeOptions() {
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        prefs.put("profile.password_manager_leak_detection", false);

        ChromeOptions options = new ChromeOptions();
        options.setExperimentalOption("prefs", prefs);
        options.addArguments("--disable-features=PasswordLeakDetection,PasswordManagerOnboarding,AutofillServerCommunication");
        options.addArguments("--disable-save-password-bubble");

        if (RUNNING_IN_CI) {
            options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage", "--disable-gpu");
        }
        return options;
    }

    protected InventoryPage loginAsStandardUser() {
        LoginPage loginPage = new LoginPage(driver);
        return loginPage.login(STANDARD_USER, PASSWORD);
    }
}
