package com.example.gradingservice.service;

import com.example.gradingservice.client.EtudiantClient;
import com.example.gradingservice.dto.NoteDTO;
import com.example.gradingservice.entity.Note;
import com.example.gradingservice.exception.ResourceNotFoundException;
import com.example.gradingservice.repository.NoteRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class NoteService {

    private final NoteRepository repository;
    private final EtudiantClient etudiantClient;

    public NoteService(NoteRepository repository, EtudiantClient etudiantClient) {
        this.repository = repository;
        this.etudiantClient = etudiantClient;
    }

    public List<NoteDTO> findAll() {
        return repository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    public NoteDTO findById(Long id) {
        return repository.findById(id).map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Note non trouvée avec id " + id));
    }

    public NoteDTO create(NoteDTO noteDTO) {
        verifyStudentExists(noteDTO.getStudentId());
        Note note = toEntity(noteDTO);
        return toDto(repository.save(note));
    }

    public NoteDTO update(Long id, NoteDTO noteDTO) {
        Note note = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Note non trouvée avec id " + id));
        verifyStudentExists(noteDTO.getStudentId());
        note.setStudentId(noteDTO.getStudentId());
        note.setMatiere(noteDTO.getMatiere());
        note.setValeur(noteDTO.getValeur());
        return toDto(repository.save(note));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Note non trouvée avec id " + id);
        }
        repository.deleteById(id);
    }

    private void verifyStudentExists(Long studentId) {
        try {
            etudiantClient.getEtudiantById(studentId);
        } catch (Exception ex) {
            throw new ResourceNotFoundException("Étudiant introuvable avec id " + studentId);
        }
    }

    private NoteDTO toDto(Note note) {
        NoteDTO dto = new NoteDTO();
        dto.setId(note.getId());
        dto.setStudentId(note.getStudentId());
        dto.setMatiere(note.getMatiere());
        dto.setValeur(note.getValeur());
        return dto;
    }

    private Note toEntity(NoteDTO dto) {
        Note note = new Note();
        note.setStudentId(dto.getStudentId());
        note.setMatiere(dto.getMatiere());
        note.setValeur(dto.getValeur());
        return note;
    }
}
