package bench.task08;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

public class Dedup {

    public static void main(String[] args) {
        try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(System.in, StandardCharsets.UTF_8));
             Writer writer = new OutputStreamWriter(System.out, StandardCharsets.UTF_8)) {
            Set<String> seen = new HashSet<>();
            String line;
            boolean first = true;
            while ((line = reader.readLine()) != null) {
                if (seen.add(line)) {
                    if (!first) {
                        writer.write('\n');
                    }
                    writer.write(line);
                    first = false;
                }
            }
            if (!first) {
                writer.write('\n');
            }
            writer.flush();
        } catch (IOException e) {
            System.err.println("I/O error: " + e.getMessage());
            System.exit(1);
        }
    }
}
