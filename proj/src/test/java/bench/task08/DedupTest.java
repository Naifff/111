package bench.task08;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class DedupTest {

    private String run(String input) {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        try {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));
            Dedup.main(new String[0]);
            System.out.flush();
            return out.toString(StandardCharsets.UTF_8);
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
    }

    @Test
    void matchesSpecExample() {
        assertEquals("b\nc\na\n", run("b\na\nb\nc\na\n"));
    }

    @Test
    void handlesCrlf() {
        assertEquals("b\na\n", run("a\r\nb\r\na\r\n"));
    }

    @Test
    void emptyInputProducesEmptyOutput() {
        assertEquals("", run(""));
    }

    @Test
    void emptyLinesDeduplicate() {
        assertEquals("a\n\n", run("\na\n\n"));
    }

    @Test
    void caseSensitive() {
        assertEquals("A\na\n", run("a\nA\na\n"));
    }

    @Test
    void noTrailingNewlineInInputStillEmitsOne() {
        assertEquals("a\nb\n", run("a\nb"));
    }
}
