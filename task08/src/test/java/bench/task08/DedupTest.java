package bench.task08;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DedupTest {

    private String run(String input) {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(outBytes, true, StandardCharsets.UTF_8));
            Dedup.main(new String[0]);
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
        return outBytes.toString(StandardCharsets.UTF_8);
    }

    @Test
    void basicExample() {
        String input = "b\na\nb\nc\na\n";
        assertEquals("b\na\nc\n", run(input));
    }

    @Test
    void emptyInputProducesEmptyOutput() {
        assertEquals("", run(""));
    }

    @Test
    void emptyLinesDeduplicate() {
        String input = "\n\nfoo\n\n";
        assertEquals("\nfoo\n", run(input));
    }

    @Test
    void crlfInputBecomesLfOutput() {
        String input = "a\r\nb\r\na\r\n";
        assertEquals("a\nb\n", run(input));
    }

    @Test
    void caseSensitiveComparison() {
        String input = "Foo\nfoo\nFoo\n";
        assertEquals("Foo\nfoo\n", run(input));
    }

    @Test
    void noTrailingNewlineOnLastLineStillHandled() {
        String input = "a\nb\na";
        assertEquals("a\nb\n", run(input));
    }
}
