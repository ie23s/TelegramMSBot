package com.ie23s.telegram.botrunner.plugins.voicetotext.repositories;

import com.ie23s.telegram.botrunner.plugins.voicetotext.entities.RTranscription;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface TranscriptionRepository extends ReactiveCrudRepository<RTranscription, Integer> {
    // Insert: set entity.id = null and call save(entity).
}
