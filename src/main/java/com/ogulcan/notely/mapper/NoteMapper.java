package com.ogulcan.notely.mapper;


import com.ogulcan.notely.entity.Tag;
import com.ogulcan.notely.dto.NoteDTO;
import com.ogulcan.notely.entity.Note;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named; // Import Named

import java.util.Collections; // Import Collections
import java.util.List;
import java.util.Set; // Import Set
import java.util.stream.Collectors; // Import Collectors

@Mapper(componentModel = "spring")
public interface NoteMapper {

    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "tags", target = "tags", qualifiedByName = "tagsToTagNames") // Use our custom mapping method
    NoteDTO toNoteDTO(Note note);

    List<NoteDTO> toNoteDtoList(List<Note> notes);

    // This custom method converts a Set of Tag objects to a Set of tag names (String)
    @Named("tagsToTagNames")
    default Set<String> tagsToTagNames(Set<Tag> tags) {
        if (tags == null) {
            return Collections.emptySet();
        }
        return tags.stream()
                .map(Tag::getName)
                .collect(Collectors.toSet());
    }
}