package com.ogulcan.notely.controller;

import com.ogulcan.notely.dto.NoteDTO;
import com.ogulcan.notely.repository.NoteRepository;
import com.ogulcan.notely.service.NoteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public/notes")
public class PublicNoteController {

    NoteService noteService;

    public PublicNoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<NoteDTO> getPublicNoteById(@PathVariable Long id) {
        return ResponseEntity.ok(noteService.getPublicNoteById(id));
    }
}
