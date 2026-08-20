package bench.task08;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

public class Dedup {

    public static void main(String[] args) {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(System.in, StandardCharsets.UTF_8));
             BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(System.out, StandardCharsets.UTF_8))) {

            Map<String, Boolean> lines = new LinkedHashMap<>(16, 0.75f, true);
            String line;
            while ((line = reader.readLine()) != null) {
                lines.put(line, Boolean.TRUE);
            }
            for (String l : lines.keySet()) {
                writer.write(l);
                writer.write('\n');
            }
            writer.flush();
        } catch (IOException e) {
            System.err.println("I/O error: " + e.getMessage());
            System.exit(1);
        }
    }
}
