package com.tmdb.app.ui;

import com.tmdb.app.model.GenreListResponse;
import com.tmdb.app.model.Movie;
import com.tmdb.app.model.MovieDetail;
import com.tmdb.app.model.MovieListResponse;
import com.tmdb.app.service.MovieService;
import org.fusesource.jansi.Ansi;
import org.fusesource.jansi.AnsiConsole;

import java.util.List;
import java.util.Scanner;

public class ConsoleUI {
    private final Scanner scanner = new Scanner(System.in);
    private final MovieService movieService = new MovieService();

    public ConsoleUI() {
        AnsiConsole.systemInstall();
    }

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
                    System.out.println(Ansi.ansi().fg(Ansi.Color.GREEN).a("\nGoodbye!").reset());
                    return;
                }
                default -> System.out.println(Ansi.ansi().fg(Ansi.Color.RED).a("Invalid choice. Try again.").reset());
            }
        }
    }

    private void printMainMenu() {
        System.out.println(Ansi.ansi().fg(Ansi.Color.CYAN).a("\n╔══════════════════════════════════════╗").reset());
        System.out.println(Ansi.ansi().fg(Ansi.Color.CYAN).a("║         ISTAD MOVIE DISCOVERY         ║").reset());
        System.out.println(Ansi.ansi().fg(Ansi.Color.CYAN).a("╠══════════════════════════════════════╣").reset());
        System.out.println(Ansi.ansi().fg(Ansi.Color.WHITE).a("║  1. Search Movies                    ║").reset());
        System.out.println(Ansi.ansi().fg(Ansi.Color.WHITE).a("║  2. Popular Movies                   ║").reset());
        System.out.println(Ansi.ansi().fg(Ansi.Color.WHITE).a("║  3. Top Rated Movies                 ║").reset());
        System.out.println(Ansi.ansi().fg(Ansi.Color.WHITE).a("║  4. Upcoming Movies                  ║").reset());
        System.out.println(Ansi.ansi().fg(Ansi.Color.WHITE).a("║  5. Now Playing Movies               ║").reset());
        System.out.println(Ansi.ansi().fg(Ansi.Color.WHITE).a("║  6. Browse by Genre                  ║").reset());
        System.out.println(Ansi.ansi().fg(Ansi.Color.WHITE).a("║  7. Exit                             ║").reset());
        System.out.println(Ansi.ansi().fg(Ansi.Color.CYAN).a("╚══════════════════════════════════════╝").reset());
    }

    private void handleSearch() {
        String query = prompt("\nEnter movie title to search: ");
        if (query == null || query.trim().isEmpty()) {
            System.out.println(Ansi.ansi().fg(Ansi.Color.RED).a("Search cannot be empty.").reset());
            return;
        }
        try {
            MovieListResponse response = movieService.search(query.trim(), 1);
            showResults(response, "SEARCH RESULTS");
        } catch (Exception e) {
            System.out.println(Ansi.ansi().fg(Ansi.Color.RED).a("Error: " + e.getMessage()).reset());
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
            System.out.println(Ansi.ansi().fg(Ansi.Color.RED).a("Error: " + e.getMessage()).reset());
        }
    }

    private void handleBrowseByGenre() {
        try {
            var genreResponse = movieService.getClass().getDeclaredMethod("getApiService").invoke(movieService);
        } catch (Exception ignored) {
        }

        try {
            var genres = new com.tmdb.app.service.TmdbApiService().getGenres().getGenres();
            System.out.println(Ansi.ansi().fg(Ansi.Color.YELLOW).a("\n=== GENRES ===").reset());
            System.out.println(TableFormatter.formatGenreList(genres));

            String input = prompt("Enter genre number: ");
            int num = Integer.parseInt(input);
            if (num < 1 || num > genres.size()) {
                System.out.println(Ansi.ansi().fg(Ansi.Color.RED).a("Invalid genre number.").reset());
                return;
            }
            int genreId = genres.get(num - 1).getId();
            MovieListResponse response = movieService.byGenre(genreId, 1);
            showResults(response, "GENRE: " + genres.get(num - 1).getName().toUpperCase());
        } catch (Exception e) {
            System.out.println(Ansi.ansi().fg(Ansi.Color.RED).a("Error: " + e.getMessage()).reset());
        }
    }

    private void showResults(MovieListResponse response, String title) {
        if (response == null || response.getResults() == null || response.getResults().isEmpty()) {
            System.out.println(Ansi.ansi().fg(Ansi.Color.YELLOW).a("No results found.").reset());
            return;
        }

        while (true) {
            System.out.println(Ansi.ansi().fg(Ansi.Color.YELLOW).a("\n=== " + title + " ===").reset());
            System.out.println(TableFormatter.formatMovieList(
                response.getResults(),
                response.getPage(),
                response.getTotalPages(),
                response.getTotalResults()
            ));

            System.out.println(Ansi.ansi().fg(Ansi.Color.CYAN).a("\nCommands: detail <id> | next | prev | goto <page> | back | exit").reset());
            String cmd = prompt("> ");

            if (cmd == null || cmd.trim().isEmpty()) continue;

            String[] parts = cmd.trim().split("\s+", 2);
            String action = parts[0].toLowerCase();

            try {
                switch (action) {
                    case "detail" -> {
                        if (parts.length < 2) {
                            System.out.println(Ansi.ansi().fg(Ansi.Color.RED).a("Usage: detail <movie_id>").reset());
                            continue;
                        }
                        int movieId = Integer.parseInt(parts[1]);
                        showMovieDetail(movieId);
                    }
                    case "next" -> {
                        MovieListResponse next = movieService.nextPage();
                        if (next == null) {
                            System.out.println(Ansi.ansi().fg(Ansi.Color.RED).a("Already on last page.").reset());
                        } else {
                            response = next;
                        }
                    }
                    case "prev" -> {
                        MovieListResponse prev = movieService.prevPage();
                        if (prev == null) {
                            System.out.println(Ansi.ansi().fg(Ansi.Color.RED).a("Already on first page.").reset());
                        } else {
                            response = prev;
                        }
                    }
                    case "goto" -> {
                        if (parts.length < 2) {
                            System.out.println(Ansi.ansi().fg(Ansi.Color.RED).a("Usage: goto <page_number>").reset());
                            continue;
                        }
                        int page = Integer.parseInt(parts[1]);
                        MovieListResponse gotoPage = movieService.goToPage(page);
                        if (gotoPage == null) {
                            System.out.println(Ansi.ansi().fg(Ansi.Color.RED).a("Invalid page number.").reset());
                        } else {
                            response = gotoPage;
                        }
                    }
                    case "back" -> {
                        return;
                    }
                    case "exit" -> {
                        System.out.println(Ansi.ansi().fg(Ansi.Color.GREEN).a("\nGoodbye!").reset());
                        System.exit(0);
                    }
                    default -> System.out.println(Ansi.ansi().fg(Ansi.Color.RED).a("Unknown command.").reset());
                }
            } catch (NumberFormatException e) {
                System.out.println(Ansi.ansi().fg(Ansi.Color.RED).a("Invalid number format.").reset());
            } catch (Exception e) {
                System.out.println(Ansi.ansi().fg(Ansi.Color.RED).a("Error: " + e.getMessage()).reset());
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
            System.out.println(Ansi.ansi().fg(Ansi.Color.RED).a("Error fetching detail: " + e.getMessage()).reset());
        }
    }

    private String prompt(String message) {
        System.out.print(Ansi.ansi().fg(Ansi.Color.WHITE).a(message).reset());
        return scanner.nextLine();
    }
}
