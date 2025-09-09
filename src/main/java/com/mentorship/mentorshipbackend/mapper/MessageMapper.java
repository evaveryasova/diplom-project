package com.mentorship.mentorshipbackend.mapper;

import com.mentorship.mentorshipbackend.dto.MessageDto;
import com.mentorship.mentorshipbackend.entity.Message;

public class MessageMapper {

    public static MessageDto toDto(Message message) {
        MessageDto dto = new MessageDto();
        dto.setId(message.getId());
        dto.setSenderId(message.getSender().getId());
        dto.setReceiverId(message.getReceiver().getId());
        dto.setContent(message.getContent());
        dto.setCreatedAt(message.getCreatedAt());
        dto.setIsRead(message.getIsRead());
        return dto;
    }

    public static Message toEntity(MessageDto dto) {
        Message message = new Message();
        message.setContent(dto.getContent());
        message.setCreatedAt(dto.getCreatedAt());
        message.setIsRead(Boolean.TRUE.equals(dto.getIsRead()));
        return message;
    }
}