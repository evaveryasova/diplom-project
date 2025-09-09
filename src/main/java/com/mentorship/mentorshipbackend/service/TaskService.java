package com.mentorship.mentorshipbackend.service;

import com.mentorship.mentorshipbackend.dto.TaskDTO;
import com.mentorship.mentorshipbackend.entity.Tasks;
import java.util.List;

public interface TaskService {
    List<Tasks> getAllTasks();
    Tasks getTaskById(Long id);
    Tasks createTask(Tasks task);
    Tasks updateTask(Long id, Tasks task);
    void deleteTask(Long id);
    List<TaskDTO> getTasksByMentorId(Long mentorId);

}