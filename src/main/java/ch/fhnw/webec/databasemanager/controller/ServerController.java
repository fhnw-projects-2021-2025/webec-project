package ch.fhnw.webec.databasemanager.controller;

import java.util.ArrayList;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class ServerController {

    @GetMapping("/servers")
    public String servers(Model model) {
        var list = new ArrayList<DatabaseServerItem>();
        list.add(new DatabaseServerItem("Server 1", "mysql", "db_mysql", 3306, 2));
        list.add(new DatabaseServerItem("Server 2", "postgres", "db_postgres", 5432, 3));
        list.add(new DatabaseServerItem("Server 3", "mssql", "db_mssql", 1433, 1));
        model.addAttribute("list", list);

        return "server/servers";
    }

    @GetMapping("/add-server")
    public String addServer(Model model) {
        return "server/add-server";
    }

    @GetMapping("/edit-server/{id}")
    public String editServer(@PathVariable("id") Integer id, Model model) {
        return "server/edit-server";
    }

}
