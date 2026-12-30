package kg.apc.jmeter.config;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.LoggerFactory;
import org.apache.jorphan.util.JOrphanUtils;
import org.slf4j.Logger;

public class VariableFromCsvFileReader {

    private static final Logger log = LoggerFactory.getLogger(VariableFromCsvFileReader.class);
    private BufferedReader input;

    /**
     * Initialize a new CSV reader for the named file.
     *
     * @param csvFileName name of the CSV input file
     */
    public VariableFromCsvFileReader(String csvFileName) {
        try {
            input = new BufferedReader(new FileReader(csvFileName));
        } catch (FileNotFoundException ex) {
            log.error("File not found: " + ex.getMessage());
        }
    }

    /**
     * Initialize a new CSV reader with a BufferedReader as input.
     *
     * @param input the CSV input
     */
    public VariableFromCsvFileReader(BufferedReader input) {
        this.input = input;
    }

    /**
     * Parses (name, value) pairs from the input and returns the result as a Map. The name is taken from the first column and
     * value from the second column. If an input line contains only one column its value is defaulted to an empty string.
     * Any extra columns are ignored.
     *
     * @param prefix a prefix to apply to the mapped variable names
     * @param separator the field delimiter
     * @return a map of (name, value) pairs
     */
    public Map<String, String> getDataAsMap(String prefix, String separator) {
        return getDataAsMap(prefix, separator, 0);
    }

    /**
     * Parses (name, value) pairs from the input and returns the result as a Map, with the option to skip the first line.
     * The name is taken from the first column and value from the second column. If an input line contains only one
     * column its value is defaulted to an empty string. Any extra columns are ignored.
     *
     * If the input contains headers, call with skipLines equal to the number of lines of headers. A negative value for
     * skipLines yields the same result as 0.
     *
     * @param prefix a prefix to apply to the mapped variable names
     * @param separator the field delimiter
     * @param skipLines the number of lines at the beginning of the input to skip
     * @return a map of (name, value) pairs
     */
    public Map<String, String> getDataAsMap(String prefix, String separator, int skipLines) {
	if (separator.isEmpty()) {
	    throw new IllegalArgumentException("CSV separator cannot be empty");
	}

	Map<String, String> variables = new HashMap<>();
	if (input != null) {
	    List<String> lines = new ArrayList<>();
	    try {
		String line;
		while ((line = input.readLine()) != null) {
		    lines.add(line);
		}
	    } catch (IOException ex) {
		log.error("Error while reading: " + ex.getMessage());
	    }
	    int searchLimit = lines.size();
	    for (int i = 0; i < lines.size(); i++) {
		if (i >= skipLines) {
		    String line = lines.get(i);
		    if (!line.startsWith("#")) {
			String[] lineValues = JOrphanUtils.split(line, separator, false);

			if (lineValues.length == 1) {
			    log.warn("Less than 2 columns at line: " + line);
			    variables.put(prefix + lineValues[0], "");
			} else if (lineValues.length >= 2) {
			    // the value can contain the separator if it's quoted
			    String value = line.substring(lineValues[0].length() + separator.length());
			    if (!value.startsWith("\"")) {
				variables.put(prefix + lineValues[0], lineValues[1]);
				continue;
			    }
			    int closingQuote = findClosingQuote(value, separator, 1);
			    if (closingQuote >= 0) {
				value = value.substring(1, closingQuote);
			    } else {
				StringBuilder quoted = new StringBuilder(value.substring(1));
				for (int next = i + 1; next < searchLimit; next++) {
				    String continuation = lines.get(next);
				    closingQuote = findClosingQuote(continuation, separator, 0);
				    quoted.append('\n');
				    if (closingQuote >= 0) {
					quoted.append(continuation, 0, closingQuote);
					i = next;
					break;
				    }
				    quoted.append(continuation);
				}
				if (closingQuote < 0) {
				    // No later line can close a multiline value.
				    searchLimit = i;
				    log.warn("Unclosed quoted value at line {}", i + 1);
				    continue;
				}
				value = quoted.toString();
			    }
			    variables.put(prefix + lineValues[0], value.replace("\"\"", "\""));
			}
		    }
		}
	    }
	}
	return variables;
    }

    /**
     * Finds the quote that closes a quoted value, which is followed by the separator or by the end of the line.
     *
     * @return the index of the closing quote, or -1 if the value continues on the next line
     */
    private static int findClosingQuote(String value, String separator, int start) {
        for (int i = value.indexOf('"', start); i >= 0; i = value.indexOf('"', i + 1)) {
            if (value.startsWith("\"\"", i)) {
                i++; // escaped quote
            } else if (i == value.length() - 1 || value.startsWith(separator, i + 1)) {
                return i;
            }
        }
        return -1;
    }
}
