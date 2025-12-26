package com.messenger.controller;

import com.messenger.dto.WebSocketMessage;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Controller
public class WebSocketController {

    private static final Logger logger = LoggerFactory.getLogger(WebSocketController.class);
    private final SimpMessagingTemplate messagingTemplate;

    public WebSocketController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/call/offer")
    public void handleOffer(@Payload WebSocketMessage message) {
        try {
            String destination = getDestination(message);
            messagingTemplate.convertAndSend(destination, message);
            logger.debug("Offer sent from {} to {}", message.getFrom(), destination);
        } catch (Exception e) {
            logger.error("Error handling offer", e);
        }
    }

    @MessageMapping("/call/answer")
    public void handleAnswer(@Payload WebSocketMessage message) {
        try {
            String destination = getDestination(message);
            messagingTemplate.convertAndSend(destination, message);
            logger.debug("Answer sent from {} to {}", message.getFrom(), destination);
        } catch (Exception e) {
            logger.error("Error handling answer", e);
        }
    }

    @MessageMapping("/call/ice-candidate")
    public void handleIceCandidate(@Payload WebSocketMessage message) {
        try {
            String destination = getDestination(message);
            messagingTemplate.convertAndSend(destination, message);
        } catch (Exception e) {
            logger.error("Error handling ICE candidate", e);
        }
    }

    @MessageMapping("/call/end")
    public void handleCallEnd(@Payload WebSocketMessage message) {
        try {
            String destination = getDestination(message);
            messagingTemplate.convertAndSend(destination, message);
            logger.debug("Call end signal sent from {} to {}", message.getFrom(), destination);
        } catch (Exception e) {
            logger.error("Error handling call end", e);
        }
    }

    @MessageMapping("/call/join")
    public void handleJoin(@Payload WebSocketMessage message) {
        try {
            String destination = getDestination(message);
            messagingTemplate.convertAndSend(destination, message);
            logger.debug("Join signal sent from {} to {}", message.getFrom(), destination);
        } catch (Exception e) {
            logger.error("Error handling join", e);
        }
    }

    private String getDestination(WebSocketMessage message) {
        if (message.getTo().equals("meeting") && message.getData() instanceof java.util.Map) {
            java.util.Map<String, Object> data = (java.util.Map<String, Object>) message.getData();
            String meetingId = (String) data.get("meetingId");
            if (meetingId != null) {
                return "/topic/meeting/" + meetingId;
            }
        }
        return "/topic/call/" + message.getTo();
    }
}

