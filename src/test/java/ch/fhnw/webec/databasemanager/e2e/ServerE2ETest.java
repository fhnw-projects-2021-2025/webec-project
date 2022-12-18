package ch.fhnw.webec.databasemanager.e2e;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.htmlunit.HtmlUnitDriver;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;

import ch.fhnw.webec.databasemanager.repository.AbstractRepositoryTest;
import io.github.bonigarcia.wdm.WebDriverManager;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Duration;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(SpringRunner.class)
@ContextConfiguration(initializers = AbstractRepositoryTest.TestDatabaseContextInitializer.class)
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
public class ServerE2ETest {

    @LocalServerPort
    int port;

    WebDriver driver;

    @Before
    public void e2eBrowser() {
        WebDriverManager.chromedriver().version("108.0.5359.71").setup();
        driver = new ChromeDriver();
    }

    @Test
    public void addNewServer() {
        driver.navigate().to("http://localhost:" + port);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(1));

        driver.findElement(By.id("button-add-server")).click();

        driver.findElement(By.id("displayName")).sendKeys("server-1");
        driver.findElement(By.id("hostname")).sendKeys("localhost");
        driver.findElement(By.id("driver")).sendKeys("org.postgresql.Driver");
        driver.findElement(By.id("port")).sendKeys("5432");
        driver.findElement(By.id("bitwardenAuthUid")).sendKeys("guid");

        driver.findElement(By.id("button-dialog-save")).click();

        var tableColumns = driver.findElement(By.tagName("tbody")).findElements(By.tagName("tr"));

        assertEquals(1, tableColumns.size());
    }

}
