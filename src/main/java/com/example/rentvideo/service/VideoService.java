package com.example.rentvideo.service;

import com.example.rentvideo.exception.ResourceNotFoundException;
import com.example.rentvideo.model.Video;
import com.example.rentvideo.repository.VideoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VideoService {

    private final VideoRepository videoRepository;

    public List<Video> getAllVideos() {
        return videoRepository.findAll();
    }

    public Video getVideoById(Long id) {
        return videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + id));
    }

    public Video createVideo(Video video) {
        // Ensure default availability is true
        if (video.getAvailable() == null) {
            video.setAvailable(true);
        }
        return videoRepository.save(video);
    }

    public Video updateVideo(Long id, Video updatedVideo) {
        Video existingVideo = getVideoById(id);
        
        existingVideo.setTitle(updatedVideo.getTitle());
        existingVideo.setDirector(updatedVideo.getDirector());
        existingVideo.setGenre(updatedVideo.getGenre());
        if (updatedVideo.getAvailable() != null) {
            existingVideo.setAvailable(updatedVideo.getAvailable());
        }

        return videoRepository.save(existingVideo);
    }

    public void deleteVideo(Long id) {
        Video video = getVideoById(id);
        videoRepository.delete(video);
    }
}
