package io.github.controlleraudit.itest;

import io.github.controlleraudit.annotation.AuditIgnore;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class HelloController {

    @PostMapping("/hello")
    public Map<String, String> hello(@RequestBody Map<String, String> body) {
        return Map.of("greeting", "hi " + body.get("name"));
    }

    @GetMapping("/greet")
    public Map<String, String> greet(@RequestParam String name) {
        return Map.of("greeting", "hi " + name);
    }

    @GetMapping("/boom")
    public String boom(@RequestParam String reason) {
        throw new IllegalStateException("failed with password=" + reason);
    }

    @AuditIgnore
    @GetMapping("/quiet")
    public String quiet() {
        return "shh";
    }
}
