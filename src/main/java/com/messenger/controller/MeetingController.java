package com.messenger.controller;

import com.messenger.dto.CreateMeetingRequest;
import com.messenger.dto.MeetingDto;
import com.messenger.service.MeetingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/meetings")
@CrossOrigin(origins = "http://localhost:3000")
public class MeetingController {

    @Autowired
    private MeetingService meetingService;

    @Autowired
    private com.messenger.service.UserService userService;

    @PostMapping
    public ResponseEntity<MeetingDto> createMeeting(
            @Valid @RequestBody CreateMeetingRequest request,
            Authentication authentication) {
        String username = ((UserDetails) authentication.getPrincipal()).getUsername();
        Long userId = userService.getUserByUsername(username).getId();
        
        MeetingDto meeting = meetingService.createMeeting(userId, request);
        return ResponseEntity.ok(meeting);
    }

    @GetMapping("/{meetingId}")
    public ResponseEntity<MeetingDto> getMeeting(@PathVariable String meetingId) {
        try {
            MeetingDto meeting = meetingService.getMeetingByMeetingId(meetingId);
            return ResponseEntity.ok(meeting);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}

