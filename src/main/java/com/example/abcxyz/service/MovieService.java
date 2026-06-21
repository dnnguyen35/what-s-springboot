package com.example.abcxyz.service;

import com.example.abcxyz.dto.request.MovieCreateRequest;
import com.example.abcxyz.dto.request.MovieUpdateRequest;
import com.example.abcxyz.dto.response.MovieResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface MovieService {

    MovieResponse createMovie(MovieCreateRequest movieCreateRequest, MultipartFile file) throws IOException;

    MovieResponse getById(Integer movieId);

    Page<MovieResponse> getAll(Pageable pageable);

    MovieResponse updateMovie(Integer movieId, MovieUpdateRequest movieUpdateRequest, MultipartFile file) throws IOException;
}
