package com.learnStore.store.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Controller
@RequestMapping("/")
public class HomeController {
    @GetMapping("/")
    public String index(){
        return "index.html";
    }

    @GetMapping("/hello")
    public String another(Model model){
        model.addAttribute("name", "Jampa");
        return "index";
    }
}
