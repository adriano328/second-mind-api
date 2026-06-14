package com.group.secondmind.repository;

import com.group.secondmind.model.Note;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NoteRepository extends JpaRepository<Note, Long> {
    List<Note> findTop8ByOwnerIdOrderByCreatedAtDesc(Long ownerId);
    List<Note> findByOwnerIdOrderByCreatedAtDesc(Long ownerId);
    long countByOwnerId(Long ownerId);
}
