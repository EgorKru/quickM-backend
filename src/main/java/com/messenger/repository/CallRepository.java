package com.messenger.repository;

import com.messenger.model.Call;
import com.messenger.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CallRepository extends JpaRepository<Call, Long> {
    List<Call> findByCallerOrReceiverOrderByStartedAtDesc(User caller, User receiver);
}

