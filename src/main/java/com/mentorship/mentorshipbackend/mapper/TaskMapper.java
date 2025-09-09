package com.mentorship.mentorshipbackend.mapper;

import com.mentorship.mentorshipbackend.dto.TaskDTO;
import com.mentorship.mentorshipbackend.entity.MentorshipProgram;
import com.mentorship.mentorshipbackend.entity.Tasks;
import com.mentorship.mentorshipbackend.entity.User;

public class TaskMapper {

    public static TaskDTO toDTO(Tasks task) {
        TaskDTO dto = new TaskDTO();
        dto.setId(task.getId());
        dto.setTitle(task.getTitle());
        dto.setDescription(task.getDescription());
        dto.setDeadline(task.getDeadline());
        dto.setCreatedAt(task.getCreatedAt());
        dto.setProgramId(task.getProgram() != null ? task.getProgram().getId() : null);
        dto.setMentorId(task.getMentor() != null ? task.getMentor().getId() : null);
        dto.setTraineeName(task.getTrainee() != null ? task.getTrainee().getFullName() : null);
        return dto;
    }

    public static Tasks toEntity(TaskDTO dto) {
        Tasks task = new Tasks();
        task.setId(dto.getId());
        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        task.setDeadline(dto.getDeadline());
        task.setCreatedAt(dto.getCreatedAt());

        if (dto.getProgramId() != null) {
            MentorshipProgram program = new MentorshipProgram();
            program.setId(dto.getProgramId());
            task.setProgram(program);
        }

        if (dto.getMentorId() != null) {
            User mentor = new User();
            mentor.setId(dto.getMentorId()); // корректная установка
            task.setMentor(mentor);
        }

        return task;
    }

}