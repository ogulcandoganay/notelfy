package com.ogulcan.notely.service;

import com.ogulcan.notely.dto.NoteCreateDTO;
import com.ogulcan.notely.dto.NoteDTO;
import com.ogulcan.notely.dto.NoteUpdateDTO;
import com.ogulcan.notely.entity.Note;
import com.ogulcan.notely.entity.Tag;
import com.ogulcan.notely.entity.User;
import com.ogulcan.notely.exception.ResourceNotFoundException;
import com.ogulcan.notely.mapper.NoteMapper;
import com.ogulcan.notely.repository.NoteRepository;
import com.ogulcan.notely.repository.TagRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class NoteService {

    private final NoteRepository noteRepository;
    private final NoteMapper noteMapper;
    private final TagRepository tagRepository;
    private final PdfService pdfService;

    public NoteService(NoteRepository noteRepository, NoteMapper noteMapper, TagRepository tagRepository, PdfService pdfService) {
        this.noteRepository = noteRepository;
        this.noteMapper = noteMapper;
        this.tagRepository = tagRepository;
        this.pdfService = pdfService;

    }

    //Get Notes By User Method
    public List<NoteDTO> getNotesForCurrentUser(){
        User currentUser = getCurrentUser();
        List<Note> notes = noteRepository.findAllByUser(currentUser);
        return noteMapper.toNoteDtoList(notes);
    }

    // Create Note Method
    public NoteDTO createNote(NoteCreateDTO noteCreateDTO) {
        User currentUser = getCurrentUser();

        Set<Tag> tags = handleTags(noteCreateDTO.tags());

        Note note = Note.builder()
                .title(noteCreateDTO.title())
                .content(noteCreateDTO.content())
                .user(currentUser) // Associate the note with the current user.
                .tags(tags)
                .build();

        Note savedNote = noteRepository.save(note);
        return noteMapper.toNoteDTO(savedNote);
    }

    // Get Note By User Id Method
    public NoteDTO getNoteById(Long noteId) {

        User currentUser = getCurrentUser();
        Note note = noteRepository.findById(noteId)
                .orElseThrow(()-> new ResourceNotFoundException("Note not found with id: \" + noteId"));

        if (!note.getUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You do not have permission to access this note");
        }

        return noteMapper.toNoteDTO(note);
    }

    // Update Note Method
    public NoteDTO updateNoteById(Long noteId, NoteUpdateDTO noteUpdateDTO) {

        User currentUser = getCurrentUser();
        Note noteToUpdate = noteRepository.findById(noteId)
                .orElseThrow(()-> new ResourceNotFoundException("Note not found with id: \" + noteId"));

        if (!noteToUpdate.getUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You do not have permission to access this note");
        }

        Set<Tag> tags = handleTags(noteUpdateDTO.tags());

        // Update the note's fields with the new data from the DTO.
        noteToUpdate.setTitle(noteUpdateDTO.title());
        noteToUpdate.setContent(noteUpdateDTO.content());
        noteToUpdate.setTags(tags);

        // Save the updated note. The save() method handles updates if the entity has an ID
        Note updatedNote = noteRepository.save(noteToUpdate);

        return noteMapper.toNoteDTO(updatedNote);

    }

    // Delete Note Method
    public void deleteNoteById(Long noteId) {

        User currentUser = getCurrentUser();

        // Again, get the note and verify ownership before deleting.
        Note notToDelete = noteRepository.findById(noteId)
                .orElseThrow(()-> new ResourceNotFoundException("Note not found with id: \" + noteId"));

        if (!notToDelete.getUser().getId().equals(currentUser.getId())){
            throw new AccessDeniedException("You do not have permission to access this note");
        }

        // If checks pass, delete the note.
        noteRepository.delete(notToDelete);
    }

    // Toggle Note Method
    public NoteDTO toggleNotePublicStatus(Long noteId) {
        User currentUser = getCurrentUser();

        Note noteToToggle = noteRepository.findById(noteId)
                .orElseThrow(()-> new ResourceNotFoundException("Note not found with id: \" + noteId"));

        if (!noteToToggle.getUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You do not have permission to access this note");
        }

        // Toggle the isPublic flag.
        noteToToggle.setPublic(!noteToToggle.isPublic());

        noteRepository.save(noteToToggle);

        return noteMapper.toNoteDTO(noteToToggle);
    }

    public NoteDTO getPublicNoteById(Long noteId) {
        // Find the note first.
        Note note = noteRepository.findById(noteId)
                .orElseThrow(()-> new ResourceNotFoundException("Note not found with id: \" + noteId"));

        // SECURITY CHECK: If the note is NOT public, throw the same exception
        // so that outsiders cannot know if a private note exists.
        if(!note.isPublic()){
            throw new AccessDeniedException("You do not have permission to access this note");
        }
        return noteMapper.toNoteDTO(note);
    }

    // PDF Service Method Implemantion
    public ByteArrayInputStream downloadNoteAsPdf(Long noteId) {
        User currentUser = getCurrentUser();

        // First, find the note by its ID.
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new ResourceNotFoundException("Note not found with id: " + noteId));

        // SECURITY CHECK: Very important! A user can only download their own notes.
        if (!note.getUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You do not have permission to download this note");
        }

        // Convert the entity to a DTO to pass to the PdfService.
        NoteDTO noteDto = noteMapper.toNoteDTO(note);

        // Call the PdfService to generate the PDF bytes.
        return pdfService.generateNotePdf(noteDto);
    }


    // Add this private helper method to process tags
    private Set<Tag> handleTags(Set<String> tagNames) {
        if (tagNames == null || tagNames.isEmpty()) {
            return new HashSet<>();
        }
        // For each tag name, find if it exists or create a new one.
        return tagNames.stream()
                .map(name -> tagRepository.findByName(name)
                        .orElseGet(() -> tagRepository.save(Tag.builder().name(name).build())))
                .collect(Collectors.toSet());
    }

    private User getCurrentUser() {
        // A helper method to get the authenticated user from the security context.
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}
