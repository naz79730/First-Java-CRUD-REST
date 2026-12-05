package com.naz79730.crud.info;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/info")
public class InfoController {

    private final InfoResponse info;

    public InfoController(@Value("${app.student-id}") String studentId,
                          @Value("${spring.application.name}") String applicationName,
                          @Value("${app.version}") String version) {
        this.info = new InfoResponse(studentId, applicationName, version);
    }

    @GetMapping
    public InfoResponse getInfo() {
        return info;
    }

    public record InfoResponse(String studentId, String applicationName, String version) {
    }
}
