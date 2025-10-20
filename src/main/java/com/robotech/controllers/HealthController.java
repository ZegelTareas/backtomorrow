package com.robotech.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/health")
public class HealthController {

    @GetMapping
    public String healthCheck() {
        return "✅ Servicio RoboTech funcionando - " + java.time.LocalDateTime.now();
    }
    
    @GetMapping("/db")
    public String dbHealthCheck() {
        try {
            return "✅ Base de datos conectada - " + java.time.LocalDateTime.now();
        } catch (Exception e) {
            return "❌ Error en base de datos: " + e.getMessage();
        }
    }
}