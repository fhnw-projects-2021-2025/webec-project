package ch.fhnw.webec.databasemanager.e2e;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;
import java.util.stream.Stream;

public abstract class AbstractPage {

    protected static final String BASE_URL = "http://localhost:";

    @FindBy(id = "button-dialog-save")
    private WebElement buttonDialogSave;

    @FindBy(id = "button-add")
    private WebElement addButton;

    @FindBy(tagName = "tbody")
    private WebElement tableBody;

    public WebElement getButtonDialogSave() {
        return buttonDialogSave;
    }

    public WebElement getAddButton() {
        return addButton;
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
