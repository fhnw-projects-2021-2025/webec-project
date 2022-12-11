package ch.fhnw.webec.databasemanager.controller;

import ch.fhnw.webec.databasemanager.common.DateUtility;
import ch.fhnw.webec.databasemanager.dto.DatabaseDisplayItem;
import ch.fhnw.webec.databasemanager.dto.DatabaseItem;
import ch.fhnw.webec.databasemanager.dto.DatabaseSaveItem;
import ch.fhnw.webec.databasemanager.model.AbstractEntity;
import ch.fhnw.webec.databasemanager.model.Database;
import ch.fhnw.webec.databasemanager.service.DatabaseService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/databases")
public class DatabaseApiController {

    private final DatabaseService databaseService;

    public DatabaseApiController(DatabaseService databaseService) {
        this.databaseService = databaseService;
    }

    @GetMapping
    public ResponseEntity<List<DatabaseDisplayItem>> getDatabases() {
        List<DatabaseDisplayItem> databases = this.databaseService.getDataByAll()
            .stream()
            .sorted(Comparator.comparing(AbstractEntity::getId))
            .map(database -> new DatabaseDisplayItem(
                database.getId(),
                database.getSqlName(),
                database.getDatabaseServer().getDisplayName(),
                database.getDatabasePurpose(),
                DateUtility.formatDateTime(database.getCreatedOn()),
                DateUtility.formatDateTime(database.getUpdatedOn())))
            .collect(Collectors.toList());

        return ResponseEntity.ok(databases);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DatabaseItem> getDatabase(@PathVariable Integer id) {
        Database database = databaseService.getDataByKey(id).orElseThrow();
        return new ResponseEntity<>(new DatabaseItem(
            database.getId(),
            database.getSqlName(),
            database.getDatabaseServer().getDisplayName(),
            database.getDatabasePurpose()),
            HttpStatus.OK);
    }

    @PutMapping("/create")
    public ResponseEntity<?> createDatabase(@RequestBody DatabaseSaveItem saveItem) {
        databaseService.create(saveItem);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PostMapping("/{id}/save")
    public ResponseEntity<?> saveDatabase(@PathVariable Integer id, @RequestBody DatabaseSaveItem saveItem) {
        databaseService.save(id, saveItem);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @DeleteMapping("/{id}/delete")
    public ResponseEntity<?> deleteDatabase(@PathVariable Integer id) {
        databaseService.deleteById(id);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
