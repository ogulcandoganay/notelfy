package com.ogulcan.notely.repository;

import com.ogulcan.notely.entity.Note;
import com.ogulcan.notely.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NoteRepository extends JpaRepository<Note, Long> {

    // Spring Data JPA automatically creates the query from the method name.
    List<Note> findAllByUser(User user);
}
