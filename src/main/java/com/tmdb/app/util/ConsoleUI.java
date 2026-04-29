package com.tmdb.app.util;

import com.tmdb.app.model.MovieDetail;
import com.tmdb.app.model.MovieListResponse;
import com.tmdb.app.service.MovieService;

import java.util.Scanner;

public class ConsoleUI {
    private final Scanner scanner = new Scanner(System.in);
    private final MovieService movieService = new MovieService();

    public void start() {
        while (true) {
            printMainMenu();
            String choice = prompt("Enter choice: ");

            switch (choice) {
                case "1" -> handleSearch();
                case "2" -> handleList(movieService::popular, "POPULAR MOVIES");
                case "3" -> handleList(movieService::topRated, "TOP RATED MOVIES");
                case "4" -> handleList(movieService::upcoming, "UPCOMING MOVIES");
                case "5" -> handleList(movieService::nowPlaying, "NOW PLAYING MOVIES");
                case "6" -> handleBrowseByGenre();
                case "7" -> {
                    System.out.println("\nGoodbye!");
                    return;
                }
                default -> System.out.println("Invalid choice. Try again.");
            }
        }
    }

    private void printMainMenu() {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║         ISTAD MOVIE DISCOVERY        ║");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.println("║  1. Search Movies                    ║");
        System.out.println("║  2. Popular Movies                   ║");
        System.out.println("║  3. Top Rated Movies                 ║");
        System.out.println("║  4. Upcoming Movies                  ║");
        System.out.println("║  5. Now Playing Movies               ║");
        System.out.println("║  6. Browse by Genre                  ║");
        System.out.println("║  7. Exit                             ║");
        System.out.println("╚══════════════════════════════════════╝");
    }

    private void handleSearch() {
        String query = prompt("\nEnter movie title to search: ");
        if (query == null || query.trim().isEmpty()) {
            System.out.println("Search cannot be empty.");
            return;
        }
        try {
            MovieListResponse response = movieService.search(query.trim(), 1);
            showResults(response, "SEARCH RESULTS");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    @FunctionalInterface
    interface MovieListFetcher {
        MovieListResponse fetch(int page) throws Exception;
    }

    private void handleList(MovieListFetcher fetcher, String title) {
        try {
            MovieListResponse response = fetcher.fetch(1);
            showResults(response, title);
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void handleBrowseByGenre() {
        try {
            var genreResponse = movieService.getClass().getDeclaredMethod("getApiService").invoke(movieService);
        } catch (Exception ignored) {
        }

        try {
            var genres = new com.tmdb.app.service.TmdbApiService().getGenres().getGenres();
            System.out.println("\n=== GENRES ===");
            System.out.println(TableFormatter.formatGenreList(genres));

            String input = prompt("Enter genre number: ");
            int num = Integer.parseInt(input);
            if (num < 1 || num > genres.size()) {
                System.out.println("Invalid genre number.");
                return;
            }
            int genreId = genres.get(num - 1).getId();
            MovieListResponse response = movieService.byGenre(genreId, 1);
            showResults(response, "GENRE: " + genres.get(num - 1).getName().toUpperCase());
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void showResults(MovieListResponse response, String title) {
        if (response == null || response.getResults() == null || response.getResults().isEmpty()) {
            System.out.println("No results found.");
            return;
        }

        while (true) {
            System.out.println("\n=== " + title + " ===");
            System.out.println(TableFormatter.formatMovieList(
                response.getResults(),
                response.getPage(),
                response.getTotalPages(),
                response.getTotalResults()
            ));

            System.out.println("\nCommands: detail <id> | next | prev | goto <page> | back | exit");
            String cmd = prompt("> ");

            if (cmd == null || cmd.trim().isEmpty()) continue;

            String[] parts = cmd.trim().split("\s+", 2);
            String action = parts[0].toLowerCase();

            try {
                switch (action) {
                    case "detail" -> {
                        if (parts.length < 2) {
                            System.out.println("Usage: detail <movie_id>");
                            continue;
                        }
                        int movieId = Integer.parseInt(parts[1]);
                        showMovieDetail(movieId);
                    }
                    case "next" -> {
                        MovieListResponse next = movieService.nextPage();
                        if (next == null) {
                            System.out.println("Already on last page.");
                        } else {
                            response = next;
                        }
                    }
                    case "prev" -> {
                        MovieListResponse prev = movieService.prevPage();
                        if (prev == null) {
                            System.out.println("Already on first page.");
                        } else {
                            response = prev;
                        }
                    }
                    case "goto" -> {
                        if (parts.length < 2) {
                            System.out.println("Usage: goto <page_number>");
                            continue;
                        }
                        int page = Integer.parseInt(parts[1]);
                        MovieListResponse gotoPage = movieService.goToPage(page);
                        if (gotoPage == null) {
                            System.out.println("Invalid page number.");
                        } else {
                            response = gotoPage;
                        }
                    }
                    case "back" -> {
                        return;
                    }
                    case "exit" -> {
                        System.out.println("\nGoodbye!");
                        System.exit(0);
                    }
                    default -> System.out.println("Unknown command.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid number format.");
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void showMovieDetail(int movieId) {
        try {
            MovieDetail detail = movieService.getDetail(movieId);
            String trailerUrl = movieService.getTrailerUrl(movieId);
            System.out.println(TableFormatter.formatMovieDetail(detail, trailerUrl));
            prompt("\nPress Enter to go back...");
        } catch (Exception e) {
            System.out.println("Error fetching detail: " + e.getMessage());
        }
    }

    private String prompt(String message) {
        System.out.print(message);
        return scanner.nextLine();
    }
}
