package com.ogulcan.notely.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "notes")
public class Note {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Lob // Specifies that the property should be persisted as a large objects
    @Column(columnDefinition = "TEXT") // Use TEXT type for longer content.
    private String content;

    @CreationTimestamp // Automatically sets the value when the entity is first created
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp // Automatically sets the value when the entity is updated
    private LocalDateTime updatedAt;

    @Column(nullable = false)
    private boolean isPublic = false;

    @ManyToOne(fetch = FetchType.LAZY) // Many notes belong to only one user
    @JoinColumn(name = "user_id" , nullable = false) // Foreign key column in the 'notes' table
    private User user;

    // EAGER fetch: Whenever a Note is loaded, all associated Tags are also immediately loaded.
    // Cascade PERSIST: When saving a Note, any new Tags in the set will also be persisted automatically.
    // Cascade MERGE: When updating a Note, changes to its associated Tags will also be merged automatically.
    @ManyToMany(fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "note_tags", // This is the name of the intermediate join table.
            joinColumns = @JoinColumn(name = "note_id"), // Foreign key for the Note entity.
            inverseJoinColumns = @JoinColumn(name = "tag_id") // Foreign key for the Tag entity.
    )
    private Set<Tag> tags = new HashSet<>();

}
