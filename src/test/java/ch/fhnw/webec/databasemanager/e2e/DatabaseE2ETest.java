package ch.fhnw.webec.databasemanager.e2e;

import ch.fhnw.webec.databasemanager.common.DateUtility;
import ch.fhnw.webec.databasemanager.dto.DatabaseSaveItem;
import ch.fhnw.webec.databasemanager.dto.DatabaseServerSaveItem;
import ch.fhnw.webec.databasemanager.model.DatabasePurpose;
import ch.fhnw.webec.databasemanager.model.DatabaseServer;
import ch.fhnw.webec.databasemanager.service.DatabaseServerService;
import ch.fhnw.webec.databasemanager.service.DatabaseService;
import ch.fhnw.webec.databasemanager.setup.TestDatabaseContextInitializer;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.openqa.selenium.By;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.Date;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(SpringRunner.class)
@ContextConfiguration(initializers = TestDatabaseContextInitializer.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class DatabaseE2ETest extends AbstractE2ETest {

    @Autowired
    private DatabaseService databaseService;

    @Autowired
    private DatabaseServerService databaseServerService;

    @Before
    @Override
    public void setupE2eBrowser() {
        databaseService.getDataByAll()
            .forEach(database -> databaseService.deleteById(database.getId()));
        databaseServerService.getDataByAll()
            .forEach(databaseServer -> databaseServerService.deleteById(databaseServer.getId()));

        DatabaseServer databaseServer = databaseServerService.create(new DatabaseServerSaveItem("server-1",
            "localhost",
            "postgres",
            5431,
            "b9369b30-fb43-4461-9075-09244da63cc2"));
        databaseServerService.create(new DatabaseServerSaveItem("server-2",
            "localhost",
            "postgres",
            5432,
            "30f17187-b6ce-4c3c-9ed6-aeb9adde1a43"));
        databaseService.create(new DatabaseSaveItem("database-1", databaseServer.getId(), DatabasePurpose.TEST));
        super.setupE2eBrowser();
    }

    @Test
    public void addNewDatabase() throws InterruptedException {
        var page = DatabasePage.create(driver, port);
        page.getAddButton().click();

        page.getSqlNameInput().sendKeys("new-database");
        page.getDatabaseServerIdInput().sendKeys("server-1");
        page.getPurposeInput().sendKeys(DatabasePurpose.TEST.toString());

        page.getButtonDialogSave().click();

        Thread.sleep(1000);

        var tableRows = page.getTableRows();
        assertEquals(2, tableRows.size());

        assertTrue(page.getTableRowColumns()
            .anyMatch(rwc -> rwc.get(0).getText().equals("new-database")
                && rwc.get(1).getText().equals("server-1")
                && rwc.get(2).getText().equals(DatabasePurpose.TEST.toString())
                && rwc.get(3).getText().startsWith(DateUtility.formatDateOnly(new Date()))));

        assertTrue(page.getTableRowColumns()
            .anyMatch(rwc -> rwc.get(0).getText().equals("database-1")
                && rwc.get(1).getText().equals("server-1")
                && rwc.get(2).getText().equals(DatabasePurpose.TEST.toString())
                && rwc.get(3).getText().startsWith(DateUtility.formatDateOnly(new Date()))));
    }

    @Test
    public void editExistingDatabase() throws InterruptedException {
        var page = DatabasePage.create(driver, port);
        var tableRows = page.getTableRows();
        assertEquals(1, tableRows.size());

        var rowColumns = tableRows.get(0).findElements(By.tagName("td"));
        assertEquals("database-1", rowColumns.get(0).getText());
        assertEquals("server-1", rowColumns.get(1).getText());
        assertEquals(DatabasePurpose.TEST.toString(), rowColumns.get(2).getText());
        assertTrue(rowColumns.get(3).getText().startsWith(DateUtility.formatDateOnly(new Date())));

        rowColumns.get(5).findElement(By.cssSelector("button[title='edit database']")).click();

        var sqlNameInput = page.getSqlNameInput();
        assertEquals("database-1", sqlNameInput.getAttribute("value"));
        sqlNameInput.clear();
        sqlNameInput.sendKeys("edit-database-1");

        page.getButtonDialogSave().click();

        Thread.sleep(1000);

        tableRows = page.getTableRows();
        assertEquals(1, tableRows.size());

        rowColumns = tableRows.get(0).findElements(By.tagName("td"));
        assertEquals("edit-database-1", rowColumns.get(0).getText());
        assertEquals("server-1", rowColumns.get(1).getText());
        assertEquals(DatabasePurpose.TEST.toString(), rowColumns.get(2).getText());
        assertTrue(rowColumns.get(3).getText().startsWith(DateUtility.formatDateOnly(new Date())));
    }

    @Test
    public void deleteExistingServer() throws InterruptedException {
        var page = DatabasePage.create(driver, port);

        var tableRows = page.getTableRows();
        assertEquals(1, tableRows.size());

        var rowColumns = tableRows.get(0).findElements(By.tagName("td"));
        assertEquals("database-1", rowColumns.get(0).getText());
        assertEquals("server-1", rowColumns.get(1).getText());
        assertEquals(DatabasePurpose.TEST.toString(), rowColumns.get(2).getText());
        assertTrue(rowColumns.get(3).getText().startsWith(DateUtility.formatDateOnly(new Date())));

        rowColumns.get(5).findElement(By.cssSelector("button[title='delete database']")).click();

        Thread.sleep(1000);

        tableRows = page.getTableRows();
        assertEquals(0, tableRows.size());
    }
}
