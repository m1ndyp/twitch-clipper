package com.twitchclipper.backend.controller;

import com.twitchclipper.backend.model.Clip;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import com.twitchclipper.backend.repository.ClipRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;

@RestController
@RequestMapping("/api/clips")
@CrossOrigin(origins = "*")
public class ClipController {
    @Autowired
    private ClipRepository clipRepository;

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> downloadClip(@PathVariable Long id) {
        Clip clip = clipRepository.findById(id).orElseThrow(() -> new RuntimeException("Clip is not found. Id: " + id));

        File file = new File(clip.getFilePath());
        if(!file.exists())
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);

        Resource resource = new FileSystemResource(file);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("video/mp4"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + clip.getFileName() + "\"")
                .body(resource);

    }

    @GetMapping("/{id}/stream")
    public ResponseEntity<Resource> streamClip(@PathVariable Long id)
    {
        Clip clip = clipRepository.findById(id).orElseThrow(() -> new RuntimeException("Clip is not found. Id: " + id));

        File file = new File(clip.getFilePath());
        if(!file.exists())
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);

        Resource resource = new FileSystemResource(file);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("video/mp4"))
                .body(resource);

    }

}
