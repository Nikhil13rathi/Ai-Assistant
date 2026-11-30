package com.nikhil.enterpriseai.monitoring;

import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/monitoring")
public class MonitoringInfo {
    @GetMapping("/about")
    public Map<String,String> about() {
        return Map.of("metrics","Micrometer metrics are exposed through Actuator",
            "prometheus","/actuator/prometheus",
            "health","/actuator/health",
            "trace","Use X-Correlation-ID at the API gateway and propagate it across services",
            "note","Do not expose detailed metrics or traces publicly in production.");
    }
}
