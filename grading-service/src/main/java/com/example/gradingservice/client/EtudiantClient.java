package com.example.gradingservice.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class EtudiantClient {

    @Value("${clients.etudiant-service.url}")
    private String etudiantServiceUrl;

    private final RestClient restClient = RestClient.create();

    public ResponseEntity<Object> getEtudiantById(Long id) {
        return restClient.get()
                .uri(etudiantServiceUrl + "/api/etudiants/{id}", id)
                .retrieve()
                .toEntity(Object.class);
    }
}
