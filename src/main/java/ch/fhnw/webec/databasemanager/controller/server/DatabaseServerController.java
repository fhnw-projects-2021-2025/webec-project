package ch.fhnw.webec.databasemanager.controller.server;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DatabaseServerController {

    @GetMapping("/servers")
    public String servers() {
        return "server/servers";
    }

}
