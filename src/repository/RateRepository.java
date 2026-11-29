package repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// holds the saved hourly rates
public class RateRepository {
    private static final String FILE = "rates.txt";   // lines: category|rate

    // empty map on the first run (the defaults stay)
    public Map<String, Double> load() {
        Map<String, Double> rates = new LinkedHashMap<>();
        for (String line : FileStorage.readLines(FILE)) {
            if (line.isBlank()) continue;
            try {
                String[] parts = line.split("\\|", -1);
                rates.put(parts[0], Double.parseDouble(parts[1]));
            } catch (RuntimeException e) {
                throw new StorageException("Bad line in " + FILE + ": " + line, e);
            }
        }
        return rates;
    }

    public void save(Map<String, Double> rates) {
        List<String> lines = new ArrayList<>();
        for (Map.Entry<String, Double> entry : rates.entrySet()) {
            lines.add(entry.getKey() + "|" + entry.getValue());
        }
        FileStorage.writeLines(FILE, lines);
    }
}