package com.learnStore.store.controllers;

import com.learnStore.store.entities.Message;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;



@RestController
public class MessageController {
    @GetMapping("/message")
    public Message getMessage(){
        return new Message("Hello from Message");
    }
}
