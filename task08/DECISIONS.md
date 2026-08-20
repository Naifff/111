Ambiguity -> chosen behavior -> rationale

1. Line-ending detection for input -> Use BufferedReader.readLine(), which splits on LF, CRLF, or a lone CR -> The task only mentions LF/CRLF explicitly, but accepting a lone CR as well is a strict superset that costs nothing and matches common text-file conventions; readLine() strips the terminator so content is never polluted with stray CR bytes.

2. Output line separator -> Always write '\n' between kept lines, regardless of platform -> Spec requires LF-only output; using System.lineSeparator() would break on Windows, so a literal '\n' is used instead.

3. Trailing newline on output -> Emit a trailing '\n' after the last kept line whenever at least one line was kept; emit nothing for empty input -> Matches "a trailing newline is emitted after the last line; empty input produces empty output" verbatim.

4. Input with no trailing newline on the last line -> Still treated as a complete line (BufferedReader.readLine() returns the final partial line) -> Standard line-reading semantics; the spec does not say to drop or alter such a line.

5. Line comparison -> Exact String.equals() via a HashSet<String>, no trimming, case-sensitive -> Directly matches "exact (byte-wise on the decoded string, case-sensitive, no trimming)"; decoding as UTF-8 first then comparing as Java Strings satisfies "byte-wise on the decoded string".

6. I/O error handling -> Catch IOException, print message to stderr, exit with code 1 -> Matches "I/O errors to stderr, exit 1"; all other paths exit 0 (the default JVM exit code when main returns normally).
