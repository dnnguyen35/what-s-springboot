package com.example.abcxyz.mapper;

import com.example.abcxyz.dto.request.MovieCreateRequest;
import com.example.abcxyz.dto.request.MovieUpdateRequest;
import com.example.abcxyz.dto.response.MovieResponse;
import com.example.abcxyz.entity.Movie;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface MovieMapper {

    @Mapping(target = "movieId", ignore = true)
    Movie toEntity(MovieCreateRequest movieCreateRequest);

    @Mapping(target = "posterUrl", ignore = true)
    MovieResponse toResponse(Movie movie);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateToEntity(MovieUpdateRequest movieUpdateRequest, @MappingTarget Movie movie);
}
