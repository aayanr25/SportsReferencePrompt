import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * This test class tests each of the methods from H2HTable.java
 * separately so they're functionality is confirmed.
 *
 * @author Aayan Ramamurthy
 * @version December 23 2025
 */

public class H2HTableTest {

    @Test
    void buildTable_createsHeaderAndCorrectDimensions() {
        Map<String, Map<String, H2HTable.Record>> data = new HashMap<>();
        data.put("BRO", Map.of("BSN", new H2HTable.Record(10, 12)));
        data.put("BSN", Map.of("BRO", new H2HTable.Record(12, 10)));

        List<List<String>> table = H2HTable.buildTable(data);

        assertEquals(3, table.size(), "Expected header + 2 team rows");
        assertEquals(List.of("Tm", "BRO", "BSN"), table.get(0), "Header row should match sorted team order");

        for (List<String> row : table) {
            assertEquals(3, row.size(), "Each row should have 3 columns: label + 2 teams");
        }
    }

    @Test
    void buildTable_setsDiagonalAndWinsCorrectly() {
        Map<String, Map<String, H2HTable.Record>> data = new HashMap<>();
        data.put("BRO", Map.of("BSN", new H2HTable.Record(10, 12)));
        data.put("BSN", Map.of("BRO", new H2HTable.Record(12, 10)));

        List<List<String>> table = H2HTable.buildTable(data);

        List<String> header = table.get(0);
        int broCol = header.indexOf("BRO");
        int bsnCol = header.indexOf("BSN");

        List<String> broRow = table.stream().filter(r -> r.get(0).equals("BRO")).findFirst().orElseThrow();
        List<String> bsnRow = table.stream().filter(r -> r.get(0).equals("BSN")).findFirst().orElseThrow();

        assertEquals("--", broRow.get(broCol));
        assertEquals("--", bsnRow.get(bsnCol));

        assertEquals("10", broRow.get(bsnCol), "BRO vs BSN should show BRO wins (10)");
        assertEquals("12", bsnRow.get(broCol), "BSN vs BRO should show BSN wins (12)");
    }

    @Test
    void buildMatrixFromJsonFile_readsJsonAndBuildsTable() throws IOException {
        String json = """
                {
                  "BRO": { "BSN": { "W": 10, "L": 12 } },
                  "BSN": { "BRO": { "W": 12, "L": 10 } }
                }
                """;

        Path temp = Files.createTempFile("records", ".json");
        Files.writeString(temp, json);

        List<List<String>> table = H2HTable.buildMatrixFromJsonFile(temp.toString());

        assertEquals(List.of("Tm", "BRO", "BSN"), table.get(0));

        List<String> broRow = table.stream().filter(r -> r.get(0).equals("BRO")).findFirst().orElseThrow();
        List<String> bsnRow = table.stream().filter(r -> r.get(0).equals("BSN")).findFirst().orElseThrow();

        assertEquals("--", broRow.get(1));
        assertEquals("10", broRow.get(2));
        assertEquals("12", bsnRow.get(1));
        assertEquals("--", bsnRow.get(2));
    }
}