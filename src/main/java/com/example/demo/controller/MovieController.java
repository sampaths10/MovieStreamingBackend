package com.example.demo.controller;

import com.example.demo.model.Movie;
import com.example.demo.service.MovieService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "http://127.0.0.1:5500") // Enable CORS for frontend
@RequestMapping("/movies")
public class MovieController {

    @Autowired
    private MovieService movieService;

    // Upload movie
    @PostMapping("/upload")
    public String uploadMovie(@RequestParam String name,
                              @RequestParam String description,
                              @RequestParam MultipartFile video,
                              @RequestParam MultipartFile thumbnail) {
        return movieService.uploadMovie(name, description, video, thumbnail);
    }

    // Fetch movie by ID
    @GetMapping("/{id}")
    public Movie getMovieById(@PathVariable String id) {
        return movieService.fetchMovieById(id);
    }

    // Fetch all movies
    @GetMapping("/all")
    public List<Movie> getAllMovies() {
        return movieService.fetchAllMovies();
    }

    @PutMapping("/{id}")
    public String editMovie(@PathVariable String id, @RequestBody Map<String, String> movieData) {
        String name = movieData.get("name");
        String description = movieData.get("description");

        return movieService.editMovie(id, name, description, null, null);
    }

    /*
    // Update movie
    @PutMapping("/{id}")
    public String editMovie(@PathVariable String id,
                            @RequestParam String name,
                            @RequestParam String description,
                            @RequestParam(required = false) MultipartFile video,
                            @RequestParam(required = false) MultipartFile thumbnail) {
        return movieService.editMovie(id, name, description, video, thumbnail);
    }*/

    // Delete movie
    @DeleteMapping("/{id}")
    public String deleteMovie(@PathVariable String id) {
        return movieService.deleteMovie(id);
    }
}
