package com.example.etudiants.kafka;

import com.example.etudiants.event.EtudiantEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaProducerService {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public KafkaProducerService(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishEtudiantCreated(EtudiantEvent event) {
        kafkaTemplate.send("etudiant-created", event);
    }
}
