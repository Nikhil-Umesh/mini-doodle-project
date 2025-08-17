package com.example.doodle.repo;

import com.example.doodle.domain.Participant;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

/** Repository for participants. */
public interface ParticipantRepository extends JpaRepository<Participant, UUID> {}
