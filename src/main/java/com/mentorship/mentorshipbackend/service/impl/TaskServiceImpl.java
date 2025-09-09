package com.mentorship.mentorshipbackend.service.impl;

import com.mentorship.mentorshipbackend.dto.TaskDTO;
import com.mentorship.mentorshipbackend.entity.MentorshipProgram;
import com.mentorship.mentorshipbackend.entity.Tasks;
import com.mentorship.mentorshipbackend.entity.User;
import com.mentorship.mentorshipbackend.mapper.TaskMapper;
import com.mentorship.mentorshipbackend.repository.MentorshipProgramRepository;
import com.mentorship.mentorshipbackend.repository.TaskRepository;
import com.mentorship.mentorshipbackend.repository.UserRepository;
import com.mentorship.mentorshipbackend.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskServiceImpl implements TaskService {

    @Autowired
    private TaskRepository taskRepository;
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MentorshipProgramRepository programRepository;

    @Override
    public List<Tasks> getAllTasks() {
        return taskRepository.findAll();
    }

    @Override
    public Tasks getTaskById(Long id) {
        return taskRepository.findById(id).orElse(null);
    }

    @Override
    public Tasks createTask(Tasks task) {
        if (task.getMentor() != null && task.getMentor().getId() != null) {
            User mentor = userRepository.findById(task.getMentor().getId())
                    .orElseThrow(() -> new RuntimeException("Наставник не найден"));
            task.setMentor(mentor);
        }

        if (task.getTrainee() != null && task.getTrainee().getId() != null) {
            User trainee = userRepository.findById(task.getTrainee().getId())
                    .orElseThrow(() -> new RuntimeException("Подопечный не найден"));
            task.setTrainee(trainee);
        }

        if (task.getProgram() != null && task.getProgram().getId() != null) {
            MentorshipProgram program = programRepository.findById(task.getProgram().getId())
                    .orElseThrow(() -> new RuntimeException("Программа не найдена"));
            task.setProgram(program);
        }

        return taskRepository.save(task);
    }

    @Override
    public Tasks updateTask(Long id, Tasks updatedTask) {
        Tasks task = taskRepository.findById(id).orElse(null);
        if (task != null) {
            task.setTitle(updatedTask.getTitle());
            task.setDescription(updatedTask.getDescription());
            task.setDeadline(updatedTask.getDeadline());
            task.setProgram(updatedTask.getProgram());
            return taskRepository.save(task);
        }
        return null;
    }

    @Override
    public void deleteTask(Long id) {
        taskRepository.deleteById(id);
    }

    @Override
    public List<TaskDTO> getTasksByMentorId(Long mentorId) {
        return taskRepository.findAll().stream()
                .filter(task -> task.getMentor() != null && task.getMentor().getId().equals(mentorId))
                .map(TaskMapper::toDTO)
                .collect(Collectors.toList());
    }

}
