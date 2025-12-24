package com.ie23s.telegram.botrunner.plugins.voicetotext.events;

import com.ie23s.telegram.botrunner.plugins.voicetotext.entities.Transcription;

public record TranscriptionEndedEvent(Transcription transcription) {
}