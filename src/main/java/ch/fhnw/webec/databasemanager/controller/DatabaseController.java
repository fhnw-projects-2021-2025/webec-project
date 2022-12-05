package ch.fhnw.webec.databasemanager.controller;

import java.util.stream.Collectors;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import ch.fhnw.webec.databasemanager.dto.DatabaseDisplayItem;
import ch.fhnw.webec.databasemanager.service.DatabaseService;

@Controller
public class DatabaseController {

    private final DatabaseService databaseService;

    public DatabaseController(DatabaseService databaseService) {
        this.databaseService = databaseService;
    }

    @GetMapping("/databases")
    public String getDatabases(Model model) {
        var databases = this.databaseService.getDataByAll()
                .stream()
                .map(database -> new DatabaseDisplayItem(
                        database.getId(),
                        database.getSqlName(),
                        database.getDatabaseServer().getDisplayName(),
                        database.getDatabasePurpose()))
                .collect(Collectors.toList());

        model.addAttribute("databases", databases);

        return "database/databases";
    }

}
