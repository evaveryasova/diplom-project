package com.mentorship.mentorshipbackend.service.impl;

import com.mentorship.mentorshipbackend.dto.MessageDto;
import com.mentorship.mentorshipbackend.entity.Message;
import com.mentorship.mentorshipbackend.entity.User;
import com.mentorship.mentorshipbackend.mapper.MessageMapper;
import com.mentorship.mentorshipbackend.repository.MessageRepository;
import com.mentorship.mentorshipbackend.repository.UserRepository;
import com.mentorship.mentorshipbackend.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;

    @Override
    public MessageDto sendMessage(MessageDto dto) {
        User sender = userRepository.findById(dto.getSenderId())
                .orElseThrow(() -> new RuntimeException("Sender not found"));
        User receiver = userRepository.findById(dto.getReceiverId())
                .orElseThrow(() -> new RuntimeException("Receiver not found"));

        Message message = MessageMapper.toEntity(dto);
        message.setSender(sender);
        message.setReceiver(receiver);
        message.setCreatedAt(LocalDateTime.now());
        message.setIsRead(false);

        return MessageMapper.toDto(messageRepository.save(message));
    }

    @Override
    public List<MessageDto> getMessagesBetween(Long user1Id, Long user2Id) {
        return messageRepository
                .findBySenderIdAndReceiverIdOrReceiverIdAndSenderIdOrderByCreatedAt(
                        user1Id, user2Id, user1Id, user2Id
                )
                .stream()
                .map(MessageMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public void markAsRead(Long messageId) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Message not found"));
        message.setIsRead(true);
        messageRepository.save(message);
    }

    @Override
    public void deleteMessage(Long id) {
        messageRepository.deleteById(id);
    }
}