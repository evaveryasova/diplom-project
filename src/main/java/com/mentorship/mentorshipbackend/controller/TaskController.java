package com.mentorship.mentorshipbackend.controller;

import com.mentorship.mentorshipbackend.dto.TaskDTO;
import com.mentorship.mentorshipbackend.entity.Tasks;
import com.mentorship.mentorshipbackend.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    @Autowired
    private TaskService taskService;

    @PreAuthorize("hasAnyRole('АДМИНИСТРАТОР', 'НАСТАВНИК', 'ПОДОПЕЧНЫЙ')")
    @GetMapping
    public List<Tasks> getAllTasks() {
        return taskService.getAllTasks();
    }

    @PreAuthorize("hasAnyRole('АДМИНИСТРАТОР', 'НАСТАВНИК', 'ПОДОПЕЧНЫЙ')")
    @GetMapping("/{id}")
    public Tasks getTaskById(@PathVariable Long id) {
        return taskService.getTaskById(id);
    }

    @PreAuthorize("hasAnyRole('НАСТАВНИК', 'АДМИНИСТРАТОР')")
    @PostMapping
    public Tasks createTask(@RequestBody Tasks task) {
        return taskService.createTask(task);
    }

    @PreAuthorize("hasAnyRole('НАСТАВНИК', 'АДМИНИСТРАТОР')")
    @PutMapping("/{id}")
    public Tasks updateTask(@PathVariable Long id, @RequestBody Tasks task) {
        return taskService.updateTask(id, task);
    }

    @PreAuthorize("hasAnyRole('НАСТАВНИК', 'АДМИНИСТРАТОР')")
    @DeleteMapping("/{id}")
    public void deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
    }

    @PreAuthorize("hasAnyRole('НАСТАВНИК', 'АДМИНИСТРАТОР')")
    @GetMapping("/mentor/{mentorId}")
    public List<TaskDTO> getTasksByMentorId(@PathVariable Long mentorId) {
        return taskService.getTasksByMentorId(mentorId);
    }
}