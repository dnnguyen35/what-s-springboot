package com.example.abcxyz.service.impl;

import com.example.abcxyz.dto.request.MovieCreateRequest;
import com.example.abcxyz.dto.request.MovieUpdateRequest;
import com.example.abcxyz.dto.response.MovieResponse;
import com.example.abcxyz.entity.Movie;
import com.example.abcxyz.exception.AppException;
import com.example.abcxyz.exception.ErrorCode;
import com.example.abcxyz.mapper.MovieMapper;
import com.example.abcxyz.repository.MovieRepository;
import com.example.abcxyz.service.FileService;
import com.example.abcxyz.service.MovieService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
@Transactional(readOnly = true)
public class MovieServiceImpl implements MovieService {

    private final MovieRepository movieRepo;
    private final FileService fileService;
    private final MovieMapper movieMapper;

    @Value("${project.poster}")
    private String path;

    @Value("${base.url}")
    private String baseUrl;

    public MovieServiceImpl(MovieRepository movieRepo, FileService fileService, MovieMapper movieMapper) {
        this.movieRepo = movieRepo;
        this.fileService = fileService;
        this.movieMapper = movieMapper;
    }

    @Transactional
    @Override
    public MovieResponse createMovie(MovieCreateRequest movieCreateRequest, MultipartFile file) throws IOException {
        String fileNameUploaded = this.fileService.uploadFile(this.path, file);

        movieCreateRequest.setPoster(fileNameUploaded);

        Movie movie = this.movieMapper.toEntity(movieCreateRequest);

        Movie savedMovie = this.movieRepo.save(movie);

        String posterUrl = this.buildPosterUrl(savedMovie.getPoster());

        MovieResponse movieResponse = this.movieMapper.toResponse(savedMovie);
        movieResponse.setPosterUrl(posterUrl);

        return movieResponse;
    }

    @Override
    public MovieResponse getById(Integer movieId) {
        Movie movie = this.movieRepo.findById(movieId).orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND, "Movie"));

        String posterUrl = this.buildPosterUrl(movie.getPoster());

        MovieResponse movieResponse = this.movieMapper.toResponse(movie);
        movieResponse.setPosterUrl(posterUrl);

        return movieResponse;
    }

    @Override
    public Page<MovieResponse> getAll(Pageable pageable) {
        Page<MovieResponse> pageMovies = this.movieRepo.findAll(pageable)
                .map(this.movieMapper::toResponse);
        return pageMovies;
    }

    @Transactional
    @Override
    public MovieResponse updateMovie(Integer movieId, MovieUpdateRequest movieUpdateRequest, MultipartFile file) throws IOException {
        Movie movie = this.movieRepo.findById(movieId).orElseThrow(() -> new RuntimeException("Movie not found"));

        String oldPoster = null;

        if (file != null && !file.isEmpty()) {
            oldPoster = movie.getPoster();
            String newPoster = this.fileService.uploadFile(this.path, file);
            movieUpdateRequest.setPoster(newPoster);
        }

        this.movieMapper.updateToEntity(movieUpdateRequest, movie);
        Movie savedMovie = this.movieRepo.save(movie);
        MovieResponse movieResponse = this.movieMapper.toResponse(savedMovie);
        movieResponse.setPosterUrl(this.buildPosterUrl(savedMovie.getPoster()));

        if (oldPoster != null && !oldPoster.isBlank()) {
            this.fileService.deleteFile(this.path, oldPoster);
        }

        return movieResponse;
    }

    private String buildPosterUrl(String fileName) {
        return this.baseUrl + "/file/" + fileName;
    }
}
