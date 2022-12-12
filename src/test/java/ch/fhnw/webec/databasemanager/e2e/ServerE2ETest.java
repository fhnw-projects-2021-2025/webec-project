package ch.fhnw.webec.databasemanager.e2e;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.htmlunit.HtmlUnitDriver;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;

import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

import org.junit.Test;
import org.springframework.beans.factory.annotation.Value;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@AutoConfigureTestDatabase
public class ServerE2ETest {

    @Value("${local.server.port}")
    // @LocalServerPort
    int port = 8080;

    WebDriver driver = new HtmlUnitDriver();

    @Test
    public void fhnwLink() {

        driver.navigate().to("http://localhost:" + port);
        // driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.getPageSource();
        var t = driver.findElements(By.tagName("body")).stream().toArray();
        driver.findElement(By.id("displayName")).sendKeys("server-1");
        driver.findElement(By.id("hostname")).sendKeys("localhost");
        driver.findElement(By.id("driver")).sendKeys("org.postgresql.Driver");
        driver.findElement(By.id("port")).sendKeys("5432");
        driver.findElement(By.id("bitwarden")).sendKeys("guid");

        driver.findElement(By.id("button-dialog-save")).click();

        // driver.findElement(By.tagName("tbody")).
    }

}
