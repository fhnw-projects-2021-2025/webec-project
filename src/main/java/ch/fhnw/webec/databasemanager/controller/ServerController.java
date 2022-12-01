package ch.fhnw.webec.databasemanager.controller;

import java.util.ArrayList;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ServerController {

    @GetMapping("/servers")
    public String index(Model model) {
        var list = new ArrayList<DatabaseServerItem>();
        list.add(new DatabaseServerItem("Server 1", "mysql", "db_mysql", 3306, 2));
        list.add(new DatabaseServerItem("Server 2", "postgres", "db_postgres", 5432, 3));
        list.add(new DatabaseServerItem("Server 3", "mssql", "db_mssql", 1433, 1));
        model.addAttribute("list", list);

        return "servers";
    }

}
