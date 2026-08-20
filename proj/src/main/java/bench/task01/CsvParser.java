package bench.task01;

import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

/**
 * RFC 4180 CSV parser with the clarifications documented in DECISIONS.md.
 */
public final class CsvParser {

    private enum State {
        FIELD_START,
        UNQUOTED,
        QUOTED,
        QUOTED_ESCAPE_CHECK
    }

    public List<List<String>> parse(Reader input) throws IOException {
        StringBuilder sb = new StringBuilder();
        char[] buf = new char[8192];
        int r;
        while ((r = input.read(buf)) != -1) {
            sb.append(buf, 0, r);
        }
        char[] s = sb.toString().toCharArray();
        int n = s.length;

        int pos = 0;
        // Skip a leading UTF-8 BOM if present (it decodes to U+FEFF).
        if (n > 0 && s[0] == '﻿') {
            pos = 1;
        }

        List<List<String>> records = new ArrayList<>();
        if (n - pos == 0) {
            return records;
        }

        List<String> record = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        State state = State.FIELD_START;
        boolean pending = false;

        long line = 1;
        long col = 1;

        long quoteStartLine = 0;
        long quoteStartCol = 0;

        while (true) {
            boolean eof = pos >= n;
            char c = eof ? '\0' : s[pos];

            switch (state) {
                case FIELD_START -> {
                    if (eof) {
                        if (pending) {
                            record.add(field.toString());
                            records.add(record);
                        }
                        return records;
                    } else if (c == '"') {
                        quoteStartLine = line;
                        quoteStartCol = col;
                        pending = true;
                        state = State.QUOTED;
                        pos++;
                        col++;
                    } else if (c == ',') {
                        pending = true;
                        record.add("");
                        pos++;
                        col++;
                    } else if (c == '\r' || c == '\n') {
                        record.add(field.toString());
                        records.add(record);
                        record = new ArrayList<>();
                        field = new StringBuilder();
                        pending = false;
                        pos = consumeNewline(s, n, pos);
                        line++;
                        col = 1;
                    } else {
                        pending = true;
                        field.append(c);
                        state = State.UNQUOTED;
                        pos++;
                        col++;
                    }
                }
                case UNQUOTED -> {
                    if (eof) {
                        record.add(field.toString());
                        records.add(record);
                        return records;
                    } else if (c == '"') {
                        throw new CsvFormatException(
                                "quote character not allowed inside an unquoted field", line, col);
                    } else if (c == ',') {
                        record.add(field.toString());
                        field = new StringBuilder();
                        state = State.FIELD_START;
                        pos++;
                        col++;
                    } else if (c == '\r' || c == '\n') {
                        record.add(field.toString());
                        records.add(record);
                        record = new ArrayList<>();
                        field = new StringBuilder();
                        state = State.FIELD_START;
                        pending = false;
                        pos = consumeNewline(s, n, pos);
                        line++;
                        col = 1;
                    } else {
                        field.append(c);
                        pos++;
                        col++;
                    }
                }
                case QUOTED -> {
                    if (eof) {
                        throw new CsvFormatException(
                                "unterminated quoted field", quoteStartLine, quoteStartCol);
                    } else if (c == '"') {
                        state = State.QUOTED_ESCAPE_CHECK;
                        pos++;
                        col++;
                    } else if (c == '\n') {
                        field.append(c);
                        pos++;
                        line++;
                        col = 1;
                    } else if (c == '\r') {
                        field.append(c);
                        if (pos + 1 < n && s[pos + 1] == '\n') {
                            field.append('\n');
                            pos += 2;
                        } else {
                            pos++;
                        }
                        line++;
                        col = 1;
                    } else {
                        field.append(c);
                        pos++;
                        col++;
                    }
                }
                case QUOTED_ESCAPE_CHECK -> {
                    if (eof) {
                        record.add(field.toString());
                        records.add(record);
                        return records;
                    } else if (c == '"') {
                        field.append('"');
                        state = State.QUOTED;
                        pos++;
                        col++;
                    } else if (c == ',') {
                        record.add(field.toString());
                        field = new StringBuilder();
                        state = State.FIELD_START;
                        pos++;
                        col++;
                    } else if (c == '\r' || c == '\n') {
                        record.add(field.toString());
                        records.add(record);
                        record = new ArrayList<>();
                        field = new StringBuilder();
                        state = State.FIELD_START;
                        pending = false;
                        pos = consumeNewline(s, n, pos);
                        line++;
                        col = 1;
                    } else {
                        throw new CsvFormatException(
                                "unexpected content after closing quote", line, col);
                    }
                }
            }
        }
    }

    private static int consumeNewline(char[] s, int n, int pos) {
        char c = s[pos];
        if (c == '\r' && pos + 1 < n && s[pos + 1] == '\n') {
            return pos + 2;
        }
        return pos + 1;
    }
}
