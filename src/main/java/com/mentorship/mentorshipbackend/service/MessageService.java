package com.mentorship.mentorshipbackend.service;

import com.mentorship.mentorshipbackend.dto.MessageDto;

import java.util.List;

public interface MessageService {
    MessageDto sendMessage(MessageDto messageDto);
    List<MessageDto> getMessagesBetween(Long user1Id, Long user2Id);
    void markAsRead(Long messageId);
    void deleteMessage(Long id);
}