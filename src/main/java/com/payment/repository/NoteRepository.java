package com.payment.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.payment.entity.*;
@Repository
public interface NoteRepository extends JpaRepository<Note,Long>{

	List<Note> findByOwner(User owner);
}
