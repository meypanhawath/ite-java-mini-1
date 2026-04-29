package com.tmdb.app.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tmdb.app.model.*;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.io.entity.EntityUtils;

public class TmdbApiService {
    private static final String BASE_URL = "https://api.themoviedb.org/3";
    private static final String API_TOKEN = "Bearer eyJhbGciOiJIUzI1NiJ9.eyJhdWQiOiI4NjZjNjg1MTU0ODQ3ZDQ1ZjQ1YTFlNTNkZDlmNTkwYyIsIm5iZiI6MTc2MDQ2MDA3Ni4yOTQwMDAxLCJzdWIiOiI2OGVlN2QyY2U1NjNjZGJlZmY1ZWVlZTEiLCJzY29wZXMiOlsiYXBpX3JlYWQiXSwidmVyc2lvbiI6MX0.uUxszkn1Ro2yG28xJrFF4z4tXnMuqOMEIN8AS9uaZ_4";
    private final ObjectMapper mapper = new ObjectMapper();

    public MovieListResponse searchMovies(String query, int page) throws Exception {
        String url = BASE_URL + "/search/movie?query=" + encode(query) + "&page=" + page;
        return fetch(url, MovieListResponse.class);
    }

    public MovieListResponse getPopularMovies(int page) throws Exception {
        String url = BASE_URL + "/movie/popular?page=" + page;
        return fetch(url, MovieListResponse.class);
    }

    public MovieListResponse getTopRatedMovies(int page) throws Exception {
        String url = BASE_URL + "/movie/top_rated?page=" + page;
        return fetch(url, MovieListResponse.class);
    }

    public MovieListResponse getUpcomingMovies(int page) throws Exception {
        String url = BASE_URL + "/movie/upcoming?page=" + page;
        return fetch(url, MovieListResponse.class);
    }

    public MovieListResponse getNowPlayingMovies(int page) throws Exception {
        String url = BASE_URL + "/movie/now_playing?page=" + page;
        return fetch(url, MovieListResponse.class);
    }

    public MovieListResponse getMoviesByGenre(int genreId, int page) throws Exception {
        String url = BASE_URL + "/discover/movie?with_genres=" + genreId + "&page=" + page;
        return fetch(url, MovieListResponse.class);
    }

    public MovieDetail getMovieDetail(int movieId) throws Exception {
        String url = BASE_URL + "/movie/" + movieId;
        return fetch(url, MovieDetail.class);
    }

    public VideoResponse getMovieVideos(int movieId) throws Exception {
        String url = BASE_URL + "/movie/" + movieId + "/videos";
        return fetch(url, VideoResponse.class);
    }

    public GenreListResponse getGenres() throws Exception {
        String url = BASE_URL + "/genre/movie/list";
        return fetch(url, GenreListResponse.class);
    }

    private <T> T fetch(String url, Class<T> clazz) throws Exception {
        try (CloseableHttpClient client = HttpClients.createDefault()) {
            HttpGet request = new HttpGet(url);
            request.setHeader("Authorization", API_TOKEN);
            request.setHeader("Accept", "application/json");

            try (CloseableHttpResponse response = client.execute(request)) {
                String json = EntityUtils.toString(response.getEntity());
                return mapper.readValue(json, clazz);
            }
        }
    }

    private String encode(String value) {
        return java.net.URLEncoder.encode(value, java.nio.charset.StandardCharsets.UTF_8);
    }
}
