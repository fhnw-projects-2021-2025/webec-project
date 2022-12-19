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
        var page = ServerPage.create(driver, port);
        page.getButtonAddServer().click();

        page.getDisplayNameInput().sendKeys("server-2");
        page.getHostnameInput().sendKeys("localhost");
        page.getDriverInput().sendKeys("postgres");
        page.getPortInput().sendKeys("5432");
        page.getBitwardenAuthUidInput().sendKeys("guid");

        page.getButtonDialogSave().click();

        Thread.sleep(1000);

        var tableRows = page.getTableRows();
        assertEquals(2, tableRows.size());

        assertTrue(page.getTableRowColumns()
                .anyMatch(rwc -> rwc.get(0).getText().equals("server-2")
                        && rwc.get(1).getText().equals("postgres://localhost:5432")
                        && rwc.get(2).getText().equals("0")
                        && rwc.get(3).getText().startsWith(DateUtility.formatDateOnly(new Date()))));

        assertTrue(page.getTableRowColumns()
                .anyMatch(rwc -> rwc.get(0).getText().equals("server-2")
                        && rwc.get(1).getText().equals("postgres://localhost:5432")
                        && rwc.get(2).getText().equals("0")
                        && rwc.get(3).getText().startsWith(DateUtility.formatDateOnly(new Date()))));
    }

    @Test
    @Category(E2ETest.class)
    public void editExistingServer() throws InterruptedException {
        var page = ServerPage.create(driver, port);
        var tableRows = page.getTableRows();
        assertEquals(1, tableRows.size());

        var rowColumns = tableRows.get(0).findElements(By.tagName("td"));
        assertEquals("server-1", rowColumns.get(0).getText());
        assertEquals("postgres://localhost:5431", rowColumns.get(1).getText());
        assertEquals("0", rowColumns.get(2).getText());
        assertTrue(rowColumns.get(3).getText().startsWith(DateUtility.formatDateOnly(new Date())));

        rowColumns.get(5).findElement(By.cssSelector("button[title='edit server']")).click();

        var displayNameInput = page.getDisplayNameInput();
        assertEquals("server-1", displayNameInput.getAttribute("value"));
        displayNameInput.clear();
        displayNameInput.sendKeys("server-new");

        var hostnameInput = page.getHostnameInput();
        assertEquals("localhost", hostnameInput.getAttribute("value"));
        hostnameInput.clear();
        hostnameInput.sendKeys("127.0.0.2");

        var driverInput = page.getDriverInput();
        assertEquals("postgres", driverInput.getAttribute("value"));
        driverInput.clear();
        driverInput.sendKeys("mysql");

        var portInput = page.getPortInput();
        assertEquals("5431", portInput.getAttribute("value"));
        portInput.clear();
        portInput.sendKeys("1234");

        var bitwardenAuthUidInput = page.getBitwardenAuthUidInput();
        assertEquals("b9369b30-fb43-4461-9075-09244da63cc2", bitwardenAuthUidInput.getAttribute("value"));

        page.getButtonDialogSave().click();

        Thread.sleep(1000);

        tableRows = page.getTableRows();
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
        var page = ServerPage.create(driver, port);
        var tableRows = page.getTableRows();
        assertEquals(1, tableRows.size());

        var rowColumns = tableRows.get(0).findElements(By.tagName("td"));
        assertEquals("server-1", rowColumns.get(0).getText());
        assertEquals("postgres://localhost:5431", rowColumns.get(1).getText());
        assertEquals("0", rowColumns.get(2).getText());
        assertTrue(rowColumns.get(3).getText().startsWith(DateUtility.formatDateOnly(new Date())));

        rowColumns.get(5).findElement(By.cssSelector("button[title='unlink server']")).click();

        Thread.sleep(1000);

        tableRows = page.getTableRows();
        assertEquals(0, tableRows.size());
    }

    @AfterEach
    public void closeConnection() {
        driver.close();
        driver.quit();
    }

}
