package com.example.abcxyz.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Set;

@NoArgsConstructor
@Getter
@Setter
public class MovieUpdateRequest {

    @Size(max = 200)
    @Pattern(regexp = "^(?!\\s*$).+", message = "Title is required")
    private String title;

    @Size(max = 200)
    @Pattern(regexp = "^(?!\\s*$).+", message = "Director is required")
    private String director;

    @Size(max = 200)
    @Pattern(regexp = "^(?!\\s*$).+", message = "Studio is required")
    private String studio;

    @Size(min = 1, message = "Cast is required")
    private Set<@NotBlank @Size(max = 200) String> movieCast;

    @Positive
    private Integer releaseYear;

    private String poster;
}
