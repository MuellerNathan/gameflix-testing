package com.gameflix.auth;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
class GameflixPageController {
    @GetMapping("/")
    String home() {
        return "index";
    }
}
