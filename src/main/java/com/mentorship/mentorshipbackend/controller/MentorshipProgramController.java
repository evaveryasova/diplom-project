package com.mentorship.mentorshipbackend.controller;

import com.mentorship.mentorshipbackend.entity.MentorshipProgram;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.mentorship.mentorshipbackend.service.MentorshipProgramService;

import java.util.List;
import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/api/programs")
@RequiredArgsConstructor
public class MentorshipProgramController {

    private final MentorshipProgramService programService;

    @PreAuthorize("hasAnyRole('АДМИНИСТРАТОР', 'НАСТАВНИК', 'ПОДОПЕЧНЫЙ')")
    @GetMapping
    public List<MentorshipProgram> getAllPrograms() {
        return programService.getAllPrograms();
    }

    @PreAuthorize("hasAnyRole('АДМИНИСТРАТОР', 'НАСТАВНИК', 'ПОДОПЕЧНЫЙ')")
    @GetMapping("/{id}")
    public MentorshipProgram getProgramById(@PathVariable Long id) {
        return programService.getProgramById(id);
    }

    @PreAuthorize("hasRole('АДМИНИСТРАТОР')")
    @PostMapping
    public MentorshipProgram createProgram(@RequestBody MentorshipProgram program) {
        return programService.createProgram(program);
    }

    @PreAuthorize("hasRole('АДМИНИСТРАТОР')")
    @PutMapping("/{id}")
    public MentorshipProgram updateProgram(@PathVariable Long id, @RequestBody MentorshipProgram program) {
        return programService.updateProgram(id, program);
    }

    @PreAuthorize("hasRole('АДМИНИСТРАТОР')")
    @DeleteMapping("/{id}")
    public void deleteProgram(@PathVariable Long id) {
        programService.deleteProgram(id);
    }
}