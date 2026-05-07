package com.example.gradingservice.kafka;

import com.example.gradingservice.event.NoteEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class NoteKafkaProducerService {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public NoteKafkaProducerService(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishNoteCreated(NoteEvent event) {
        kafkaTemplate.send("note-created", event);
    }
}
