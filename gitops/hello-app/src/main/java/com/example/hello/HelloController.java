package com.example.hello;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    private final String version;
    private final String environment;

    public HelloController(@Value("${app.version:local}") String version,
                           @Value("${app.environment:local}") String environment) {
        this.version = version;
        this.environment = environment;
    }

    @GetMapping("/")
    public String hello() {
        return "hello-app v" + version + " (" + environment + ")\n";
    }
}
