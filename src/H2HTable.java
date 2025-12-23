import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.io.*;

public class H2HTable {

    public static class Record {
        public int W;
        public int L;

        public Record() {}

        public Record(int w, int l) {
            this.W = w; this.L = l;
        }
    }

    /**
     * Builds and returns a head-to-head matrix table.
     *
     * Table shape:
     * - Row 0 is header: ["Tm", team1, team2, ...]
     * - Each subsequent row starts with the row team abbreviation
     * - Each cell is the row team's wins (W) vs the column team
     * - Diagonal is "--"
     */
    public static List<List<String>> buildTable(Map<String, Map<String, Record>> data) {
        List<String> teams = new ArrayList<>(data.keySet());
        Collections.sort(teams);

        List<List<String>> table = new ArrayList<>();

        List<String> header = new ArrayList<>();
        header.add("Tm");
        header.addAll(teams);
        table.add(header);

        for (String rowTeam : teams) {
            List<String> row = new ArrayList<>();
            row.add(rowTeam);

            for (String colTeam : teams) {
                if (rowTeam.equals(colTeam)) {
                    row.add("--");
                } else {
                    Record r = safeGet(data, rowTeam, colTeam);
                    row.add(r == null ? "" : String.valueOf(r.W));
                }
            }

            table.add(row);
        }

        return table;
    }

    /**
     * Reads the JSON from disk and returns the built matrix.
     */
    public static List<List<String>> buildMatrixFromJsonFile(String jsonPath) throws IOException {
        Path path = resolveExistingPath(jsonPath);

        ObjectMapper mapper = new ObjectMapper();
        Map<String, Map<String, Record>> data = mapper.readValue(
                path.toFile(),
                new TypeReference<Map<String, Map<String, Record>>>() {}
        );

        return buildTable(data);
    }

        public static void main (String[] args){
            String path = (args.length > 0) ? args[0] : "records.json";

            try {
                List<List<String>> matrix = buildMatrixFromJsonFile(path);

                if (matrix.isEmpty()) {
                    System.err.println("Matrix was empty. Check input JSON format.");
                    System.exit(1);
                }
            } catch (IOException e) {
                System.err.println("Failed to read input file:");
                System.err.println(e.getMessage());
                System.exit(1);
            } catch (Exception e) {
                System.err.println("Unexpected error:");
                System.err.println(e.getMessage());
                System.exit(1);
            }
        }

    private static Record safeGet(Map<String, Map<String, Record>> data, String team, String opp) {
        Map<String, Record> vs = data.get(team);
        if (vs == null) return null;
        return vs.get(opp);
    }

    private static Path resolveExistingPath(String providedPath) throws FileNotFoundException {
        List<Path> candidates = new ArrayList<>();

        Path p0 = Paths.get(providedPath);
        candidates.add(p0);

        Path directory = Paths.get(System.getProperty("user.dir"));
        candidates.add(directory.resolve(providedPath));
        candidates.add(directory.resolve("src").resolve(providedPath));
        candidates.add(directory.resolve("resources").resolve(providedPath));
        candidates.add(directory.resolve("src").resolve("main").resolve("resources").resolve(providedPath));

        for (Path c : candidates) {
            if (c != null && Files.exists(c) && Files.isRegularFile(c)) {
                return c.normalize().toAbsolutePath();
            }
        }

        StringBuilder str = new StringBuilder();
        str.append("Could not find JSON file: '").append(providedPath).append("'\n");
        str.append("Tried these locations:\n");
        for (Path c : candidates) {
            str.append(" - ").append(c.normalize().toAbsolutePath()).append("\n");
        }
        throw new FileNotFoundException(str.toString());
    }
}