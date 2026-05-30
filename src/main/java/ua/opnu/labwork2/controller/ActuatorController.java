package ua.opnu.labwork2.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/actuator")
public class ActuatorController {

    @GetMapping("/health")
    public String getHealth() {
        return "GET /actuator/health OK.";
    }

    @GetMapping("/metrics")
    public String getMetrics() {
        return "GET /actuator/metrics OK.";
    }

    @GetMapping("/prometheus")
    public String getPrometheus() {
        return "GET /actuator/prometheus OK.";
    }
}
