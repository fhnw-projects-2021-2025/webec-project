package ch.fhnw.webec.databasemanager.e2e;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.Before;
import org.junit.jupiter.api.AfterEach;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.time.Duration;


public class AbstractE2ETest {

    @LocalServerPort
    protected int port;

    protected WebDriver driver;

    @Before
    public void setupE2eBrowser() {
        WebDriverManager.chromedriver().version("108.0.5359.71").setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("start-maximized");
        options.addArguments("enable-automation");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-infobars");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-browser-side-navigation");
        options.addArguments("--disable-gpu");
        driver = new ChromeDriver(options);

        driver.navigate().to("http://localhost:%d".formatted(port));
        driver.get("http://localhost:%d".formatted(port));

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(30));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(30));
    }

    @AfterEach
    public void closeConnection() {
        driver.close();
        driver.quit();
    }
}
