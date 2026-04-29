package com.tmdb.app.util;

import com.tmdb.app.model.Movie;
import com.tmdb.app.model.MovieDetail;
import org.nocrala.tools.texttablefmt.BorderStyle;
import org.nocrala.tools.texttablefmt.CellStyle;
import org.nocrala.tools.texttablefmt.ShownBorders;
import org.nocrala.tools.texttablefmt.Table;

import java.util.List;

public class TableFormatter {

    public static String formatMovieList(List<Movie> movies, int page, int totalPages, int totalResults) {
        Table table = new Table(6, BorderStyle.UNICODE_ROUND_BOX_WIDE, ShownBorders.ALL);
        CellStyle center = new CellStyle(CellStyle.HorizontalAlign.CENTER);
        CellStyle left = new CellStyle(CellStyle.HorizontalAlign.LEFT);

        table.addCell("ID", center);
        table.addCell("TITLE", left);
        table.addCell("RELEASE", center);
        table.addCell("RATING", center);
        table.addCell("TOTAL RATE", center);
        table.addCell("POPULARITY", center);

        int no = 1;
        for (Movie m : movies) {
            table.addCell(String.valueOf(m.getId()), center);
            table.addCell(m.getTitle() != null ? m.getTitle() : "N/A", left);
            table.addCell(m.getReleaseDate() != null && !m.getReleaseDate().isEmpty() ? m.getReleaseDate() : "N/A", center);
            table.addCell(String.format("%.1f", m.getVoteAverage()), center);
            table.addCell(String.valueOf(m.getTotalVote()), center);
            table.addCell(String.valueOf(m.getPopularity()), center);
        }

        String header = "\n" + "═".repeat(100) + "\n";
        header += "  \t\tPAGE " + page + " OF " + totalPages + " | TOTAL RESULTS: " + totalResults + "\n";
        header += "═".repeat(100) + "\n";

        return header + table.render();
    }

    public static String formatMovieDetail(MovieDetail detail, String trailerUrl) {
        Table table = new Table(2, BorderStyle.UNICODE_ROUND_BOX_WIDE, ShownBorders.ALL);
        CellStyle left = new CellStyle(CellStyle.HorizontalAlign.LEFT);

        table.addCell("Field", left);
        table.addCell("Value", left);

        table.addCell("ID", left);
        table.addCell(String.valueOf(detail.getId()), left);

        table.addCell("Title", left);
        table.addCell(detail.getTitle() != null ? detail.getTitle() : "N/A", left);

        table.addCell("Overview", left);
        table.addCell(detail.getOverview() != null ? detail.getOverview() : "N/A", left);

        table.addCell("Rating", left);
        table.addCell(String.format("%.1f / 10", detail.getVoteAverage()), left);

        table.addCell("Genres", left);
        String genres = "N/A";
        if (detail.getGenres() != null && !detail.getGenres().isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < detail.getGenres().size(); i++) {
                sb.append(detail.getGenres().get(i).getName());
                if (i < detail.getGenres().size() - 1) sb.append(", ");
            }
            genres = sb.toString();
        }
        table.addCell(genres, left);

        table.addCell("Runtime", left);
        table.addCell(detail.getRuntime() > 0 ? detail.getRuntime() + " min" : "N/A", left);

        table.addCell("Release Date", left);
        table.addCell(detail.getReleaseDate() != null ? detail.getReleaseDate() : "N/A", left);

        table.addCell("Status", left);
        table.addCell(detail.getStatus() != null ? detail.getStatus() : "N/A", left);

        table.addCell("Trailer", left);
        table.addCell(trailerUrl != null ? trailerUrl : "No trailer available", left);

        return "\n" + table.render();
    }

    public static String formatGenreList(List<com.tmdb.app.model.GenreListResponse.Genre> genres) {
        Table table = new Table(2, BorderStyle.UNICODE_ROUND_BOX_WIDE, ShownBorders.ALL);
        CellStyle center = new CellStyle(CellStyle.HorizontalAlign.CENTER);
        CellStyle left = new CellStyle(CellStyle.HorizontalAlign.LEFT);

        table.addCell("No", center);
        table.addCell("Genre", left);

        int no = 1;
        for (com.tmdb.app.model.GenreListResponse.Genre g : genres) {
            table.addCell(String.valueOf(no++), center);
            table.addCell(g.getName(), left);
        }

        return "\n" + table.render();
    }
}
