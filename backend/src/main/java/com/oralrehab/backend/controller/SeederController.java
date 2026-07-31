package com.oralrehab.backend.controller;

import com.oralrehab.backend.config.DemoDataSeeder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/seed")
public class SeederController {

    @Autowired
    private DemoDataSeeder demoDataSeeder;

    @PostMapping("/demo")
    public ResponseEntity<Map<String, String>> seedDemo() {
        String result = demoDataSeeder.seedDemoData();
        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", result);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/demo")
    public ResponseEntity<Map<String, String>> getSeedDemo() {
        String result = demoDataSeeder.seedDemoData();
        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", result);
        return ResponseEntity.ok(response);
    }
}
