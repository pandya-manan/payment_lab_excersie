package com.payment.controller;

import com.payment.entity.*;
import com.payment.repository.*;
import com.payment.utility.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/notes")
public class NoteController {
    private final NoteRepository noteRepo;
    private final UserRepository userRepo;
    private final AesUtil aesUtil;

    public NoteController(NoteRepository noteRepo, UserRepository userRepo, AesUtil aesUtil){
        this.noteRepo = noteRepo; this.userRepo = userRepo; this.aesUtil = aesUtil;
    }

    record NoteReq(String title, String content) {}
    record NoteResp(Long id, String title, String content, Instant createdAt, Instant updatedAt) {}

    @PostMapping
    public ResponseEntity<?> create(@RequestBody NoteReq req, Authentication auth) throws Exception {
        User user = (User) auth.getPrincipal();
        Note n = new Note();
        n.setOwner(user);
        n.setTitle(req.title());
        n.setContentEncrypted(aesUtil.encrypt(req.content()));
        n.setCreatedAt(Instant.now());
        n.setUpdatedAt(Instant.now());
        noteRepo.save(n);
        return ResponseEntity.ok(Map.of("id", n.getId()));
    }

    @GetMapping
    public ResponseEntity<?> list(Authentication auth) throws Exception {
        User user = (User) auth.getPrincipal();
        List<NoteResp> list = noteRepo.findByOwner(user).stream().map(n -> {
            try {
                String plain = aesUtil.decrypt(n.getContentEncrypted());
                return new NoteResp(n.getId(), n.getTitle(), plain, n.getCreatedAt(), n.getUpdatedAt());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }).collect(Collectors.toList());
        return ResponseEntity.ok(list);
    }

    @GetMapping("{id}")
    public ResponseEntity<?> get(@PathVariable Long id, Authentication auth) throws Exception {
        User user = (User) auth.getPrincipal();
        Note n = noteRepo.findById(id).orElseThrow();
        if (!n.getOwner().getId().equals(user.getId())) return ResponseEntity.status(403).build();
        String plain = aesUtil.decrypt(n.getContentEncrypted());
        return ResponseEntity.ok(new NoteResp(n.getId(), n.getTitle(), plain, n.getCreatedAt(), n.getUpdatedAt()));
    }

    @PutMapping("{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody NoteReq req, Authentication auth) throws Exception {
        User user = (User) auth.getPrincipal();
        Note n = noteRepo.findById(id).orElseThrow();
        if (!n.getOwner().getId().equals(user.getId())) return ResponseEntity.status(403).build();
        n.setTitle(req.title());
        n.setContentEncrypted(aesUtil.encrypt(req.content()));
        n.setUpdatedAt(Instant.now());
        noteRepo.save(n);
        return ResponseEntity.ok(Map.of("message","updated"));
    }

    @DeleteMapping("{id}")
    public ResponseEntity<?> delete(@PathVariable Long id, Authentication auth) {
        User user = (User) auth.getPrincipal();
        Note n = noteRepo.findById(id).orElseThrow();
        if (!n.getOwner().getId().equals(user.getId())) return ResponseEntity.status(403).build();
        noteRepo.delete(n);
        return ResponseEntity.ok(Map.of("message","deleted"));
    }
}
