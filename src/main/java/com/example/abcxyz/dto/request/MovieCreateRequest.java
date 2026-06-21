package com.example.abcxyz.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Set;

@NoArgsConstructor
@Getter
@Setter
public class MovieCreateRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 200)
    private String title;

    @NotBlank(message = "Director is required")
    @Size(max = 200)
    private String director;

    @NotBlank(message = "Studio is required")
    @Size(max = 200)
    private String studio;

    @NotEmpty(message = "Cast is required")
    private Set<@NotBlank(message = "Cast's name can not be blank") @Size(max = 200) String> movieCast;

    @NotNull(message = "ReleaseYear is required")
    private Integer releaseYear;

    private String poster;
}
