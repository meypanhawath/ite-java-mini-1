package com.tmdb.app.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MovieDetail {
    private int id;
    private String title;
    private String overview;
    @JsonProperty("vote_average")
    private double voteAverage;
    @JsonProperty("release_date")
    private String releaseDate;
    private int runtime;
    private String status;
    private List<Genre> genres;
    @JsonProperty("poster_path")
    private String posterPath;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Genre {
        private int id;
        private String name;
    }
}