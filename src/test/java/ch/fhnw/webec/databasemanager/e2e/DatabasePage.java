package ch.fhnw.webec.databasemanager.e2e;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

public class DatabasePage extends AbstractPage {

    public static DatabasePage create(WebDriver driver, int port) {
        return create(driver, port, "/databases");
    }

    public static DatabasePage create(WebDriver driver, int port, String path) {
        driver.get(BASE_URL + port + path);
        return PageFactory.initElements(driver, DatabasePage.class);
    }

    @FindBy(id = "sqlName")
    private WebElement sqlNameInput;

    @FindBy(id = "databaseServerId")
    private WebElement databaseServerIdInput;

    @FindBy(id = "purpose")
    private WebElement purposeInput;

    public WebElement getSqlNameInput() {
        return sqlNameInput;
    }

    public WebElement getDatabaseServerIdInput() {
        return databaseServerIdInput;
    }

    public WebElement getPurposeInput() {
        return purposeInput;
    }
}
