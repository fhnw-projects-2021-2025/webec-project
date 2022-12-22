package ch.fhnw.webec.databasemanager.e2e;

import java.util.List;
import java.util.stream.Stream;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

public class ServerPage extends AbstractPage {

    public static ServerPage create(WebDriver driver, int port) {
        return create(driver, port, "/servers");
    }

    public static ServerPage create(WebDriver driver, int port, String path) {
        driver.get(BASE_URL + port + path);
        return PageFactory.initElements(driver, ServerPage.class);
    }

    @FindBy(id = "displayName")
    private WebElement displayNameInput;

    @FindBy(id = "hostname")
    private WebElement hostnameInput;

    @FindBy(id = "driver")
    private WebElement driverInput;

    @FindBy(id = "port")
    private WebElement portInput;

    @FindBy(id = "bitwardenAuthUid")
    private WebElement bitwardenAuthUidInput;

    public WebElement getDisplayNameInput() {
        return displayNameInput;
    }

    public WebElement getHostnameInput() {
        return hostnameInput;
    }

    public WebElement getDriverInput() {
        return driverInput;
    }

    public WebElement getPortInput() {
        return portInput;
    }

    public WebElement getBitwardenAuthUidInput() {
        return bitwardenAuthUidInput;
    }
}
