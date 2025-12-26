package com.messenger.service;

import com.messenger.dto.MeetingDto;
import com.messenger.dto.CreateMeetingRequest;
import com.messenger.model.Meeting;
import com.messenger.model.User;
import com.messenger.repository.MeetingRepository;
import com.messenger.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class MeetingService {

    @Autowired
    private MeetingRepository meetingRepository;

    @Autowired
    private UserRepository userRepository;

    @Value("${app.frontend.url:http://localhost:3000}")
    private String frontendUrl;

    public MeetingDto createMeeting(Long userId, CreateMeetingRequest request) {
        User creator = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Meeting meeting = new Meeting();
        meeting.setCreator(creator);
        meeting.setTitle(request.getTitle());
        meeting.setIsActive(true);

        meeting = meetingRepository.save(meeting);

        return convertToDto(meeting);
    }

    public MeetingDto getMeetingByMeetingId(String meetingId) {
        Meeting meeting = meetingRepository.findByMeetingId(meetingId)
                .orElseThrow(() -> new RuntimeException("Meeting not found"));

        if (!meeting.getIsActive()) {
            throw new RuntimeException("Meeting is not active");
        }

        return convertToDto(meeting);
    }

    private MeetingDto convertToDto(Meeting meeting) {
        MeetingDto dto = new MeetingDto();
        dto.setId(meeting.getId());
        dto.setMeetingId(meeting.getMeetingId());
        dto.setCreatorId(meeting.getCreator().getId());
        dto.setCreatorName(meeting.getCreator().getDisplayName() != null 
                ? meeting.getCreator().getDisplayName() 
                : meeting.getCreator().getUsername());
        dto.setTitle(meeting.getTitle());
        dto.setMeetingUrl(frontendUrl + "/meeting/" + meeting.getMeetingId());
        dto.setIsActive(meeting.getIsActive());
        return dto;
    }
}

