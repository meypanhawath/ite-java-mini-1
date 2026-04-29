package com.tmdb.app.service;

import com.tmdb.app.model.Movie;
import com.tmdb.app.model.MovieDetail;
import com.tmdb.app.model.MovieListResponse;
import com.tmdb.app.model.VideoResponse;

import java.util.List;

public class MovieService {
    private final TmdbApiService apiService = new TmdbApiService();
    private String currentQuery;
    private int currentPage;
    private int totalPages;
    private List<Movie> currentResults;
    private String currentMode;
    private int currentGenreId;

    public MovieListResponse search(String query, int page) throws Exception {
        currentMode = "search";
        currentQuery = query;
        currentPage = page;
        MovieListResponse response = apiService.searchMovies(query, page);
        totalPages = response.getTotalPages();
        currentResults = response.getResults();
        return response;
    }

    public MovieListResponse popular(int page) throws Exception {
        currentMode = "popular";
        currentPage = page;
        MovieListResponse response = apiService.getPopularMovies(page);
        totalPages = response.getTotalPages();
        currentResults = response.getResults();
        return response;
    }

    public MovieListResponse topRated(int page) throws Exception {
        currentMode = "top_rated";
        currentPage = page;
        MovieListResponse response = apiService.getTopRatedMovies(page);
        totalPages = response.getTotalPages();
        currentResults = response.getResults();
        return response;
    }

    public MovieListResponse upcoming(int page) throws Exception {
        currentMode = "upcoming";
        currentPage = page;
        MovieListResponse response = apiService.getUpcomingMovies(page);
        totalPages = response.getTotalPages();
        currentResults = response.getResults();
        return response;
    }

    public MovieListResponse nowPlaying(int page) throws Exception {
        currentMode = "now_playing";
        currentPage = page;
        MovieListResponse response = apiService.getNowPlayingMovies(page);
        totalPages = response.getTotalPages();
        currentResults = response.getResults();
        return response;
    }

    public MovieListResponse byGenre(int genreId, int page) throws Exception {
        currentMode = "genre";
        currentGenreId = genreId;
        currentPage = page;
        MovieListResponse response = apiService.getMoviesByGenre(genreId, page);
        totalPages = response.getTotalPages();
        currentResults = response.getResults();
        return response;
    }

    public MovieListResponse nextPage() throws Exception {
        if (currentPage < totalPages) {
            return goToPage(currentPage + 1);
        }
        return null;
    }

    public MovieListResponse prevPage() throws Exception {
        if (currentPage > 1) {
            return goToPage(currentPage - 1);
        }
        return null;
    }

    public MovieListResponse goToPage(int page) throws Exception {
        if (page < 1 || page > totalPages) {
            return null;
        }
        return switch (currentMode) {
            case "search" -> search(currentQuery, page);
            case "popular" -> popular(page);
            case "top_rated" -> topRated(page);
            case "upcoming" -> upcoming(page);
            case "now_playing" -> nowPlaying(page);
            case "genre" -> byGenre(currentGenreId, page);
            default -> null;
        };
    }

    public MovieDetail getDetail(int movieId) throws Exception {
        return apiService.getMovieDetail(movieId);
    }

    public String getTrailerUrl(int movieId) throws Exception {
        VideoResponse videos = apiService.getMovieVideos(movieId);
        if (videos.getResults() == null || videos.getResults().isEmpty()) {
            return null;
        }
        for (VideoResponse.Video video : videos.getResults()) {
            if ("YouTube".equalsIgnoreCase(video.getSite()) && "Trailer".equalsIgnoreCase(video.getType())) {
                return "https://youtube.com/watch?v=" + video.getKey();
            }
        }
        return null;
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public List<Movie> getCurrentResults() {
        return currentResults;
    }
}
