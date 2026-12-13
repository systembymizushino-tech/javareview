# P07: CSV parser

Topic: exception handling, parsing

Implement `javareview.p07.Csv.parse`.

```java
public static java.util.List<java.util.List<String>> parse(java.io.Reader in) throws java.io.IOException, CsvException
// CsvException (provided) has a constructor CsvException(String message, int line) and getLine()
```
Rules: fields are separated by commas and records by `\n` or `\r\n`. A field may be wrapped in double quotes;
inside quotes, commas and line breaks are literal and `""` is one quote character. A trailing line break at the end of
input does not create an empty record; an empty input gives an empty list. Text after a closing quote other than a
comma or line break, or a quote inside an unquoted field, throws CsvException; an unterminated quoted field throws
CsvException whose line is the line where that field **started** (lines count from 1). The caller owns the Reader:
do not close it.
