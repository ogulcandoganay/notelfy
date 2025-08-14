package com.ogulcan.notely.repository;

import com.ogulcan.notely.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TagRepository extends JpaRepository<Tag, Long> {

    // Finds a tag by its name.
    Optional<Tag> findByName(String name);
}
