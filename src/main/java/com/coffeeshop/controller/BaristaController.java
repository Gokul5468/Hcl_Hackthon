package com.coffeeshop.controller;

import com.coffeeshop.model.Barista;
import com.coffeeshop.service.BaristaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/baristas")
@CrossOrigin(origins = "*")
public class BaristaController {

    @Autowired
    private BaristaService baristaService;

    @GetMapping
    public List<Barista> getBaristas() {

        return baristaService.getBaristaStatus();
    }
}
