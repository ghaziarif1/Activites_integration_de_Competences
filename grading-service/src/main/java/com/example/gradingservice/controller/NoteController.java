package com.example.gradingservice.controller;

import com.example.gradingservice.dto.NoteDTO;
import com.example.gradingservice.service.NoteService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notes")
public class NoteController {

    private final NoteService service;

    public NoteController(NoteService service) {
        this.service = service;
    }

    @GetMapping
    public List<NoteDTO> getAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public NoteDTO getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<NoteDTO> create(@Valid @RequestBody NoteDTO noteDTO) {
        return ResponseEntity.ok(service.create(noteDTO));
    }

    @PutMapping("/{id}")
    public NoteDTO update(@PathVariable Long id, @Valid @RequestBody NoteDTO noteDTO) {
        return service.update(id, noteDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
