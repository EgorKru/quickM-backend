package com.messenger.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MeetingDto {
    private Long id;
    private String meetingId;
    private Long creatorId;
    private String creatorName;
    private String title;
    private String meetingUrl;
    private Boolean isActive;
}

