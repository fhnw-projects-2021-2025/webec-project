package ch.fhnw.webec.databasemanager.controller;

import java.util.Arrays;
import java.util.Comparator;
import java.util.stream.Collectors;

import ch.fhnw.webec.databasemanager.dto.KeyValuePair;
import ch.fhnw.webec.databasemanager.model.AbstractEntity;
import ch.fhnw.webec.databasemanager.model.DatabasePurpose;
import ch.fhnw.webec.databasemanager.service.DatabaseServerService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import ch.fhnw.webec.databasemanager.service.DatabaseService;

@Controller
public class DatabaseController {

    private final DatabaseService databaseService;
    private final DatabaseServerService databaseServerService;

    public DatabaseController(DatabaseService databaseService, DatabaseServerService databaseServerService) {
        this.databaseService = databaseService;
        this.databaseServerService = databaseServerService;
    }

    @GetMapping("/databases")
    public String getDatabases(Model model) {
        model.addAttribute("databaseServers", databaseServerService.getDataByAll()
            .stream()
            .sorted(Comparator.comparing(AbstractEntity::getId))
            .map(databaseServer -> new KeyValuePair<>(databaseServer.getId(), databaseServer.getDisplayName()))
            .collect(Collectors.toList()));
        model.addAttribute("purpose", Arrays
            .stream(DatabasePurpose.values())
            .map(purpose -> new KeyValuePair<>(purpose, purpose))
            .collect(Collectors.toList()));
        return "database/databases";
    }

}
