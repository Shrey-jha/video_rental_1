package com.example.rentvideo.controller;

import com.example.rentvideo.model.Video;
import com.example.rentvideo.service.VideoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/videos")
@RequiredArgsConstructor
public class VideoController {
    private final VideoService service;
    @GetMapping
    public ResponseEntity<List<Video>> getAllVideos(){
        return ResponseEntity.ok(service.getAllVideos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Video> getVideoById(@PathVariable Long id){
        return ResponseEntity.ok(service.getVideoById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Video> createVideo(@RequestBody Video video){
        Video created = service.createVideo(video);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Video> updateVideo(@PathVariable Long id,@RequestBody Video video){
        Video updated = service.updateVideo(id, video);
        return ResponseEntity.ok(video);
    }
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Video> deleteVideo(@PathVariable Long id){
        service.deleteVideo(id);
        return ResponseEntity.noContent().build();
    }

}
