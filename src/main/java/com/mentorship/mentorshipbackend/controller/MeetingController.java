package com.mentorship.mentorshipbackend.controller;

import com.mentorship.mentorshipbackend.dto.MeetingDTO;
import com.mentorship.mentorshipbackend.service.MeetingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/meetings")
@RequiredArgsConstructor
public class MeetingController {

    private final MeetingService meetingService;

    @PostMapping
    public ResponseEntity<MeetingDTO> createMeeting(@RequestBody MeetingDTO meetingDTO) {
        MeetingDTO created = meetingService.createMeeting(meetingDTO);
        return ResponseEntity.ok(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MeetingDTO> getMeetingById(@PathVariable Long id) {
        MeetingDTO meeting = meetingService.getMeetingById(id);
        return ResponseEntity.ok(meeting);
    }

    @GetMapping
    public ResponseEntity<List<MeetingDTO>> getAllMeetings() {
        List<MeetingDTO> meetings = meetingService.getAllMeetings();
        return ResponseEntity.ok(meetings);
    }

    @GetMapping("/mentor/{mentorId}")
    public ResponseEntity<List<MeetingDTO>> getMeetingsByMentor(@PathVariable Long mentorId) {
        List<MeetingDTO> meetings = meetingService.getMeetingsByMentorId(mentorId);
        return ResponseEntity.ok(meetings);
    }

    @GetMapping("/trainee/{traineeId}")
    public ResponseEntity<List<MeetingDTO>> getMeetingsByTrainee(@PathVariable Long traineeId) {
        List<MeetingDTO> meetings = meetingService.getMeetingsByTraineeId(traineeId);
        return ResponseEntity.ok(meetings);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MeetingDTO> updateMeeting(@PathVariable Long id, @RequestBody MeetingDTO meetingDTO) {
        MeetingDTO updated = meetingService.updateMeeting(id, meetingDTO);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMeeting(@PathVariable Long id) {
        meetingService.deleteMeeting(id);
        return ResponseEntity.noContent().build();
    }
}