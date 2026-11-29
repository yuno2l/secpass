package com.example.secpass;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class PasswordController {

    private final PasswordService service;

    public PasswordController(PasswordService service) {
        this.service = service;
    }

    @GetMapping("/generate")
    public Map<String, String> generate(@RequestParam(defaultValue = "16") int length) {
        try {
            return Map.of("value", service.generate(length));
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @PostMapping("/strength")
    public StrengthResult strength(@RequestBody StrengthRequest request) {
        String candidate = request.value();
        if (candidate == null || candidate.isEmpty() || candidate.length() > PasswordService.MAX_LENGTH) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid input");
        }
        return service.analyze(candidate);
    }

    public record StrengthRequest(String value) {
    }
}
