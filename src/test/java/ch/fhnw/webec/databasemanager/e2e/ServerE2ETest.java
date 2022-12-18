package ch.fhnw.webec.databasemanager.e2e;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.time.Duration;
import java.util.Date;

import org.junit.Before;
import org.junit.Test;
import org.junit.experimental.categories.Category;
import org.junit.jupiter.api.AfterEach;
import org.junit.runner.RunWith;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;

import ch.fhnw.webec.databasemanager.common.DateUtility;
import ch.fhnw.webec.databasemanager.dto.DatabaseServerSaveItem;
import ch.fhnw.webec.databasemanager.service.DatabaseServerService;
import ch.fhnw.webec.databasemanager.setup.TestDatabaseContextInitializer;
import io.github.bonigarcia.wdm.WebDriverManager;

@RunWith(SpringRunner.class)
@ContextConfiguration(initializers = TestDatabaseContextInitializer.class)
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
public class ServerE2ETest {

    @Autowired
    private DatabaseServerService databaseServerService;

    @LocalServerPort
    int port;

    WebDriver driver;

    @Before
    public void setupE2eBrowser() {
        // reset database, DirtiesContext is not working
        databaseServerService.getDataByAll()
                .forEach(databaseServer -> databaseServerService.deleteById(databaseServer.getId()));
        databaseServerService.create(new DatabaseServerSaveItem("server-1",
                "localhost",
                "postgres",
                5431,
                "b9369b30-fb43-4461-9075-09244da63cc2"));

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

    @Test
    @Category(E2ETest.class)
    public void addNewServer() throws InterruptedException {
        driver.findElement(By.id("button-add-server")).click();

        driver.findElement(By.id("displayName")).sendKeys("server-2");
        driver.findElement(By.id("hostname")).sendKeys("localhost");
        driver.findElement(By.id("driver")).sendKeys("postgres");
        driver.findElement(By.id("port")).sendKeys("5432");
        driver.findElement(By.id("bitwardenAuthUid")).sendKeys("guid");

        driver.findElement(By.id("button-dialog-save")).click();

        Thread.sleep(1000);

        var tableRows = driver.findElement(By.tagName("tbody")).findElements(By.tagName("tr"));
        assertEquals(2, tableRows.size());

        assertTrue(tableRows.stream()
                .map(tbr -> tbr.findElements(By.tagName("td")))
                .anyMatch(rwc -> rwc.get(0).getText().equals("server-2")
                        && rwc.get(1).getText().equals("postgres://localhost:5432")
                        && rwc.get(2).getText().equals("0")
                        && rwc.get(3).getText().startsWith(DateUtility.formatDateOnly(new Date()))));

        assertTrue(tableRows.stream()
                .map(tbr -> tbr.findElements(By.tagName("td")))
                .anyMatch(rwc -> rwc.get(0).getText().equals("server-2")
                        && rwc.get(1).getText().equals("postgres://localhost:5432")
                        && rwc.get(2).getText().equals("0")
                        && rwc.get(3).getText().startsWith(DateUtility.formatDateOnly(new Date()))));
    }

    @Test
    @Category(E2ETest.class)
    public void editExistingServer() throws InterruptedException {
        var tableRows = driver.findElement(By.tagName("tbody")).findElements(By.tagName("tr"));
        assertEquals(1, tableRows.size());

        var rowColumns = tableRows.get(0).findElements(By.tagName("td"));
        assertEquals("server-1", rowColumns.get(0).getText());
        assertEquals("postgres://localhost:5431", rowColumns.get(1).getText());
        assertEquals("0", rowColumns.get(2).getText());
        assertTrue(rowColumns.get(3).getText().startsWith(DateUtility.formatDateOnly(new Date())));

        rowColumns.get(5).findElement(By.cssSelector("button[title='edit server']")).click();

        var displayNameInput = driver.findElement(By.id("displayName"));
        assertEquals("server-1", displayNameInput.getAttribute("value"));
        displayNameInput.clear();
        displayNameInput.sendKeys("server-new");

        var hostnameInput = driver.findElement(By.id("hostname"));
        assertEquals("localhost", hostnameInput.getAttribute("value"));
        hostnameInput.clear();
        hostnameInput.sendKeys("127.0.0.2");

        var driverInput = driver.findElement(By.id("driver"));
        assertEquals("postgres", driverInput.getAttribute("value"));
        driverInput.clear();
        driverInput.sendKeys("mysql");

        var portInput = driver.findElement(By.id("port"));
        assertEquals("5431", portInput.getAttribute("value"));
        portInput.clear();
        portInput.sendKeys("1234");

        var bitwardenAuthUidInput = driver.findElement(By.id("bitwardenAuthUid"));
        assertEquals("b9369b30-fb43-4461-9075-09244da63cc2", bitwardenAuthUidInput.getAttribute("value"));

        driver.findElement(By.id("button-dialog-save")).click();

        Thread.sleep(1000);

        tableRows = driver.findElement(By.tagName("tbody")).findElements(By.tagName("tr"));
        assertEquals(1, tableRows.size());

        rowColumns = tableRows.get(0).findElements(By.tagName("td"));
        assertEquals("server-new", rowColumns.get(0).getText());
        assertEquals("mysql://127.0.0.2:1234", rowColumns.get(1).getText());
        assertEquals("0", rowColumns.get(2).getText());
        assertTrue(rowColumns.get(3).getText().startsWith(DateUtility.formatDateOnly(new Date())));
    }

    @Test
    @Category(E2ETest.class)
    public void deleteExistingServer() throws InterruptedException {
        var tableRows = driver.findElement(By.tagName("tbody")).findElements(By.tagName("tr"));
        assertEquals(1, tableRows.size());

        var rowColumns = tableRows.get(0).findElements(By.tagName("td"));
        assertEquals("server-1", rowColumns.get(0).getText());
        assertEquals("postgres://localhost:5431", rowColumns.get(1).getText());
        assertEquals("0", rowColumns.get(2).getText());
        assertTrue(rowColumns.get(3).getText().startsWith(DateUtility.formatDateOnly(new Date())));

        rowColumns.get(5).findElement(By.cssSelector("button[title='unlink server']")).click();

        Thread.sleep(1000);

        tableRows = driver.findElement(By.tagName("tbody")).findElements(By.tagName("tr"));
        assertEquals(0, tableRows.size());
    }

    @AfterEach
    public void closeConnection() {
        driver.close();
        driver.quit();
    }

}
