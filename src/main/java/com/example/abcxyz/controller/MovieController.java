package com.example.abcxyz.controller;

import com.example.abcxyz.dto.request.MovieCreateRequest;
import com.example.abcxyz.dto.request.MovieUpdateRequest;
import com.example.abcxyz.dto.response.ApiResponse;
import com.example.abcxyz.dto.response.MovieResponse;
import com.example.abcxyz.service.MovieService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/movies")
public class MovieController {

    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<MovieResponse>>> getAll(@PageableDefault(
            size = 1, page = 1, sort = "movieId", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(200, "Success", this.movieService.getAll(pageable)));
    }

    @GetMapping("/{movieId}")
    public ResponseEntity<ApiResponse<MovieResponse>> getById(@PathVariable("movieId") Integer movieId) {
        return ResponseEntity.ok(ApiResponse.success(200, "Success", this.movieService.getById(movieId)));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<MovieResponse>> createMovie(@RequestPart MultipartFile file, @ModelAttribute @Valid MovieCreateRequest movieCreateRequest) throws IOException {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(201, "Create movie successfully", this.movieService.createMovie(movieCreateRequest, file)));
    }

    @PatchMapping(value = "/{movieId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<MovieResponse>> updateMovie(@PathVariable("movieId") Integer movieId, @RequestPart(required = false) MultipartFile file, @ModelAttribute @Valid MovieUpdateRequest movieUpdateRequest) throws IOException {
        return ResponseEntity.ok(ApiResponse.success(200, "Update movie successfully", this.movieService.updateMovie(movieId, movieUpdateRequest, file)));
    }
}
