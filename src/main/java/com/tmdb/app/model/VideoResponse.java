package com.tmdb.app.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class VideoResponse {
    private List<Video> results;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Video {
        private String key;
        private String site;
        private String type;
        @JsonProperty("official")
        private boolean official;
    }
}
