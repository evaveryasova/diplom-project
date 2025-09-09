package com.mentorship.mentorshipbackend.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/test")
public class TestController {

    @GetMapping("/secure")
    @PreAuthorize("hasAnyRole('АДМИНИСТРАТОР', 'НАСТАВНИК','ПОДОПЕЧНЫЙ')")
    public String securedTest() {
        return "Доступ разрешён!";
    }

    @GetMapping("/public")
    public String publicTest() {
        return "Открытый доступ работает!";
    }
}