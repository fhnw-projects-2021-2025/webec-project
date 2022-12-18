package ch.fhnw.webec.databasemanager.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MiscController {

    @GetMapping("/*")
    public String fallback() {
        return "redirect:/servers";
    }

    @GetMapping("/about")
    public String about() {
        return "about";
    }
}
