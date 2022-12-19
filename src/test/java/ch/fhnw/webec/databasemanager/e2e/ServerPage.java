package ch.fhnw.webec.databasemanager.e2e;

import java.util.List;
import java.util.stream.Stream;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

public class ServerPage {

    private static final String BASE_URL = "http://localhost:";

    public static ServerPage create(WebDriver driver, int port) {
        return create(driver, port, "/contacts");
    }

    public static ServerPage create(WebDriver driver, int port, String path) {
        driver.get(BASE_URL + port + path);
        return PageFactory.initElements(driver, ServerPage.class);
    }

    @FindBy(id = "button-dialog-save")
    private WebElement buttonDialogSave;

    @FindBy(id = "button-add-server")
    private WebElement buttonAddServer;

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

    @FindBy(tagName = "tbody")
    private WebElement tableBody;

    public WebElement getButtonDialogSave() {
        return buttonDialogSave;
    }

    public WebElement getButtonAddServer() {
        return buttonAddServer;
    }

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

    public WebElement getTableBody() {
        return tableBody;
    }

    public List<WebElement> getTableRows() {
        return tableBody.findElements(By.tagName("tr"));
    }

    public Stream<List<WebElement>> getTableRowColumns() {
        return getTableRows().stream()
                .map(tbr -> tbr.findElements(By.tagName("td")));
    }

}
