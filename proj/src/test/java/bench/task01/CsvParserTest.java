package bench.task01;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.StringReader;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvParserTest {

    private final CsvParser parser = new CsvParser();

    @Test
    void emptyInputParsesToEmptyList() throws IOException {
        assertEquals(List.of(), parser.parse(new StringReader("")));
    }

    @Test
    void bomOnlyParsesToEmptyList() throws IOException {
        assertEquals(List.of(), parser.parse(new StringReader("﻿")));
    }

    @Test
    void singleLineBreakParsesToOneEmptyField() throws IOException {
        assertEquals(List.of(List.of("")), parser.parse(new StringReader("\n")));
        assertEquals(List.of(List.of("")), parser.parse(new StringReader("\r\n")));
    }

    @Test
    void emptyFieldsPreserved() throws IOException {
        assertEquals(List.of(List.of("a", "", "b")), parser.parse(new StringReader("a,,b")));
    }

    @Test
    void quotedFieldWithCommaAndEscapedQuote() throws IOException {
        List<List<String>> result = parser.parse(new StringReader("a,\"b,c\",d\r\n\"x\"\"y\",,\r\n"));
        assertEquals(List.of("a", "b,c", "d"), result.get(0));
        assertEquals(List.of("x\"y", "", ""), result.get(1));
    }

    @Test
    void trailingRecordWithoutNewline() throws IOException {
        assertEquals(List.of(List.of("a", "b")), parser.parse(new StringReader("a,b")));
    }

    @Test
    void trailingCommaProducesTrailingEmptyField() throws IOException {
        assertEquals(List.of(List.of("a", "")), parser.parse(new StringReader("a,")));
    }

    @Test
    void raggedRecordsAllowed() throws IOException {
        List<List<String>> result = parser.parse(new StringReader("a,b\nc\n"));
        assertEquals(List.of("a", "b"), result.get(0));
        assertEquals(List.of("c"), result.get(1));
    }

    @Test
    void quotedFieldWithNewlinesInsideIsLiteral() throws IOException {
        List<List<String>> result = parser.parse(new StringReader("\"a\nb\",c"));
        assertEquals(List.of("a\nb", "c"), result.get(0));
    }

    @Test
    void bomAtStartIsSkipped() throws IOException {
        assertEquals(List.of(List.of("a", "b")), parser.parse(new StringReader("﻿a,b")));
    }

    @Test
    void quoteInUnquotedFieldIsError() {
        CsvFormatException e = assertThrows(CsvFormatException.class,
                () -> parser.parse(new StringReader("a\"b,c")));
        assertEquals(1, e.getLine());
        assertEquals(2, e.getColumn());
    }

    @Test
    void unterminatedQuoteIsError() {
        CsvFormatException e = assertThrows(CsvFormatException.class,
                () -> parser.parse(new StringReader("\"unterminated")));
        assertEquals(1, e.getLine());
        assertEquals(1, e.getColumn());
    }

    @Test
    void contentAfterClosingQuoteIsError() {
        CsvFormatException e = assertThrows(CsvFormatException.class,
                () -> parser.parse(new StringReader("\"a\"b,c")));
        assertEquals(1, e.getLine());
        assertEquals(4, e.getColumn());
    }

    @Test
    void lineAndColumnTrackedAcrossLines() {
        CsvFormatException e = assertThrows(CsvFormatException.class,
                () -> parser.parse(new StringReader("a,b\nc\"d,e")));
        assertEquals(2, e.getLine());
        assertEquals(2, e.getColumn());
    }

    @Test
    void neverReturnsNull() throws IOException {
        assertTrue(parser.parse(new StringReader("")) != null);
    }
}
