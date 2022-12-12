package ch.fhnw.webec.databasemanager.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DatabaseServerController {

    @GetMapping("/servers")
    public String servers() {
        return "server/servers";
    }

    // todo: find better way
    @GetMapping("/")
    public String defaultPage() {
        return "redirect:servers";
    }

}
