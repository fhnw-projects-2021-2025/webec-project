package ch.fhnw.webec.databasemanager.controller;

import java.util.ArrayList;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DatabaseController {

    @GetMapping("/databases")
    public String index(Model model) {
        var list = new ArrayList<DatabaseItem>();
        list.add(new DatabaseItem("Database", "Server 1", "TEST"));
        list.add(new DatabaseItem("Database", "Server 2", "DEVELOPMENT"));
        list.add(new DatabaseItem("Database", "Server 3", "PRODUCTION"));
        list.add(new DatabaseItem("Database", "Server 4", "TRAINING"));
        model.addAttribute("list", list);

        return "databases";
    }

}
