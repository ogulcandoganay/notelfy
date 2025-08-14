package com.ogulcan.notely.controller;

import com.ogulcan.notely.dto.NoteCreateDTO;
import com.ogulcan.notely.dto.NoteDTO;
import com.ogulcan.notely.dto.NoteUpdateDTO;
import com.ogulcan.notely.service.NoteService;
import jakarta.validation.Valid;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.util.List;

@RestController
@RequestMapping("/api/v1/notes")
public class NoteController {

    private final NoteService noteService;

    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @GetMapping
    public ResponseEntity<List<NoteDTO>> getNotesForCurrentUser() {
        return ResponseEntity.ok(noteService.getNotesForCurrentUser());
    }

    @PostMapping
    public ResponseEntity<NoteDTO> createNote(@Valid @RequestBody NoteCreateDTO noteCreateDTO){
        NoteDTO createNote = noteService.createNote(noteCreateDTO);
        return new ResponseEntity<>(createNote, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<NoteDTO> getNoteById(@PathVariable Long id) {
        return ResponseEntity.ok(noteService.getNoteById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<NoteDTO> updateNote(@PathVariable Long id,
                                              @Valid @RequestBody NoteUpdateDTO noteUpdateDTO) {
        return ResponseEntity.ok(noteService.updateNoteById(id, noteUpdateDTO));
    }

    @DeleteMapping("/{id}")
        public ResponseEntity<Void> deleteNote(@PathVariable Long id){
        noteService.deleteNoteById(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/toggle-public")
    public ResponseEntity<NoteDTO> togglePublicNote(@PathVariable Long id){
        return ResponseEntity.ok(noteService.toggleNotePublicStatus(id));
    }

    @GetMapping(value = "/{id}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<InputStreamResource> downloadNoteAsPdf(@PathVariable Long id) {
        // Get the PDF byte stream from the service.
        ByteArrayInputStream pdfInputStream = noteService.downloadNoteAsPdf(id);

        // Set up the HTTP headers for the response.
        HttpHeaders headers = new HttpHeaders();
        // This header tells the browser to open a "Save As" dialog with the specified filename.
        headers.add("Content-Disposition", "attachment; filename=note_" + id + ".pdf");

        return ResponseEntity
                .ok()
                .headers(headers)
                .contentType(MediaType.APPLICATION_PDF)
                .body(new InputStreamResource(pdfInputStream));
    }
}
