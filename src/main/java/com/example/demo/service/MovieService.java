package com.example.demo.service;

import com.example.demo.model.Movie;
import com.example.demo.repository.MovieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
public class MovieService {

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private MinioService minioService;

    // Upload movie
    public String uploadMovie(String name, String description, MultipartFile video, MultipartFile thumbnail) {
        try {
            String videoUrl = minioService.uploadVideo(video.getOriginalFilename(), video.getInputStream(), video.getSize(), video.getContentType());
            String thumbnailUrl = minioService.uploadThumbnail(thumbnail.getOriginalFilename(), thumbnail.getInputStream(), thumbnail.getSize(), thumbnail.getContentType());

            Movie movie = new Movie(name, description, thumbnailUrl, videoUrl);
            movieRepository.save(movie);

            return "Movie uploaded successfully with ID: " + movie.getId();
        } catch (Exception e) {
            e.printStackTrace();
            return "Failed to upload movie: " + e.getMessage();
        }
    }

    // Fetch movie by ID
    public Movie fetchMovieById(String movieId) {
        return movieRepository.findById(movieId)
                .orElseThrow(() -> new RuntimeException("Movie with ID " + movieId + " not found."));
    }

    // Fetch all movies
    public List<Movie> fetchAllMovies() {
        return movieRepository.findAll();
    }

    // Edit movie
    public String editMovie(String id, String name, String description, MultipartFile video, MultipartFile thumbnail) {
        Optional<Movie> movieOptional = movieRepository.findById(id);

        if (movieOptional.isPresent()) {
            Movie movie = movieOptional.get();
            movie.setName(name);
            movie.setDescription(description);

            try {
                // Update video if provided
                if (video != null && !video.isEmpty()) {
                    String videoUrl = minioService.uploadVideo(video.getOriginalFilename(), video.getInputStream(), video.getSize(), video.getContentType());
                    movie.setVideoUrl(videoUrl);
                }

                // Update thumbnail if provided
                if (thumbnail != null && !thumbnail.isEmpty()) {
                    String thumbnailUrl = minioService.uploadThumbnail(thumbnail.getOriginalFilename(), thumbnail.getInputStream(), thumbnail.getSize(), thumbnail.getContentType());
                    movie.setThumbnailUrl(thumbnailUrl);
                }

                movieRepository.save(movie);
                return "Movie updated successfully!";
            } catch (Exception e) {
                e.printStackTrace();
                return "Failed to update movie: " + e.getMessage();
            }
        } else {
            return "Movie with ID " + id + " not found.";
        }
    }

    // Delete movie
    public String deleteMovie(String id) {
        Optional<Movie> movieOptional = movieRepository.findById(id);

        if (movieOptional.isPresent()) {
            Movie movie = movieOptional.get();

            // Delete video from MinIO
            if (movie.getVideoUrl() != null) {
                minioService.deleteFile(movie.getVideoUrl());
            }

            // Delete thumbnail from MinIO
            if (movie.getThumbnailUrl() != null) {
                minioService.deleteFile(movie.getThumbnailUrl());
            }

            // Delete movie from database
            movieRepository.deleteById(id);

            return "Movie deleted successfully!";
        } else {
            return "Movie with ID " + id + " not found.";
        }
    }

}
