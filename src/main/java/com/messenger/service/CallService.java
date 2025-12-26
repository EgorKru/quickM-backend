package com.messenger.service;

import com.messenger.model.Call;
import com.messenger.model.User;
import com.messenger.repository.CallRepository;
import com.messenger.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;

@Service
public class CallService {

    @Autowired
    private CallRepository callRepository;

    @Autowired
    private UserRepository userRepository;

    public Call startCall(Long callerId, Long receiverId) {
        User caller = userRepository.findById(callerId)
                .orElseThrow(() -> new RuntimeException("Caller not found"));
        User receiver = userRepository.findById(receiverId)
                .orElseThrow(() -> new RuntimeException("Receiver not found"));

        Call call = new Call();
        call.setCaller(caller);
        call.setReceiver(receiver);
        call.setStatus(Call.CallStatus.PENDING);
        call.setStartedAt(LocalDateTime.now());

        return callRepository.save(call);
    }

    public Call acceptCall(Long callId) {
        Call call = callRepository.findById(callId)
                .orElseThrow(() -> new RuntimeException("Call not found"));
        call.setStatus(Call.CallStatus.ACCEPTED);
        return callRepository.save(call);
    }

    public Call endCall(Long callId) {
        Call call = callRepository.findById(callId)
                .orElseThrow(() -> new RuntimeException("Call not found"));
        
        call.setStatus(Call.CallStatus.ENDED);
        call.setEndedAt(LocalDateTime.now());
        
        if (call.getStartedAt() != null) {
            Duration duration = Duration.between(call.getStartedAt(), call.getEndedAt());
            call.setDurationSeconds(duration.getSeconds());
        }

        return callRepository.save(call);
    }
}

