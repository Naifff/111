package bench.task01;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintStream;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.List;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        try (Writer out = new OutputStreamWriter(System.out, StandardCharsets.UTF_8);
             BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
            CsvParser parser = new CsvParser();
            List<List<String>> records = parser.parse(in);
            StringBuilder sb = new StringBuilder();
            for (List<String> record : records) {
                sb.append(String.join("\t", record));
                sb.append('\n');
            }
            out.write(sb.toString());
            out.flush();
        } catch (CsvFormatException e) {
            PrintStream err = System.err;
            err.println("error: " + e.getMessage() + " at " + e.getLine() + ":" + e.getColumn());
            System.exit(2);
        } catch (IOException e) {
            System.err.println("error: " + e.getMessage());
            System.exit(2);
        }
    }
}
