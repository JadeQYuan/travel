package com.travel.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class WebController {

    @RequestMapping("/*")
    public String index() {
        return "index"; // 对应 templates/index.html
    }

    @RequestMapping("/tr/**")
    public String admin() {
        return "index"; // 对应 templates/index.html
    }

    @RequestMapping("/t/s/**")
    public String share() {
        return "index"; // 对应 templates/index.html
    }
}
