package ch.fhnw.webec.databasemanager.controller;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import ch.fhnw.webec.databasemanager.common.DateUtility;
import ch.fhnw.webec.databasemanager.common.FormatUtility;
import ch.fhnw.webec.databasemanager.model.AbstractEntity;
import ch.fhnw.webec.databasemanager.model.DatabaseServer;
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

import ch.fhnw.webec.databasemanager.dto.DatabaseServerDisplayItem;
import ch.fhnw.webec.databasemanager.dto.DatabaseServerItem;
import ch.fhnw.webec.databasemanager.dto.DatabaseServerSaveItem;
import ch.fhnw.webec.databasemanager.service.DatabaseServerService;

@RestController
@RequestMapping("/api/servers")
public class DatabaseServerApiController {

    private final DatabaseServerService databaseServerService;

    public DatabaseServerApiController(DatabaseServerService databaseServerService) {
        this.databaseServerService = databaseServerService;
    }

    @GetMapping
    public ResponseEntity<List<DatabaseServerDisplayItem>> getDatabaseServers() {
        var servers = this.databaseServerService.getDataByAll()
            .stream()
            .sorted(Comparator.comparing(AbstractEntity::getId))
            .map(databaseServer -> new DatabaseServerDisplayItem(
                databaseServer.getId(),
                databaseServer.getDisplayName(),
                FormatUtility.formatConnectionString(databaseServer),
                databaseServer.getDatabases().size(),
                DateUtility.formatDateTime(databaseServer.getCreatedOn()),
                DateUtility.formatDateTime(databaseServer.getUpdatedOn())))
            .collect(Collectors.toList());

        return ResponseEntity.ok(servers);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DatabaseServerItem> getDatabaseServer(@PathVariable Integer id) {
        var databaseServer = databaseServerService.getDataByKey(id);
        return new ResponseEntity<>(new DatabaseServerItem(
            databaseServer.getId(),
            databaseServer.getDisplayName(),
            databaseServer.getHostname(),
            databaseServer.getDriver(),
            databaseServer.getPort(),
            databaseServer.getBitwardenAuthUid()),
            HttpStatus.OK);
    }

    @PutMapping("/create")
    public ResponseEntity<?> createDatabaseServer(@RequestBody DatabaseServerSaveItem saveItem) {
        DatabaseServer databaseServer = databaseServerService.create(saveItem);
        return new ResponseEntity<>(databaseServer.getId(), HttpStatus.OK);
    }

    @PostMapping("/{id}/save")
    public ResponseEntity<?> saveDatabaseServer(@PathVariable Integer id,
                                                @RequestBody DatabaseServerSaveItem saveItem) {
        databaseServerService.save(id, saveItem);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @DeleteMapping("/{id}/delete")
    public ResponseEntity<?> deleteDatabaseServer(@PathVariable Integer id) {
        databaseServerService.deleteById(id);
        return new ResponseEntity<>(HttpStatus.OK);
    }

}
