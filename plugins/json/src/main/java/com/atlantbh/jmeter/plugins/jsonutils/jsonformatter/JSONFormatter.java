/*!
 * AtlantBH Custom Jmeter Components v1.0.0
 * http://www.atlantbh.com/jmeter-components/
 *
 * Copyright 2011, AtlantBH
 *
 * Licensed under the under the Apache License, Version 2.0.
 */
package com.atlantbh.jmeter.plugins.jsonutils.jsonformatter;

import net.sf.json.JSONException;
import net.sf.json.JSONSerializer;
import net.sf.json.JsonConfig;
import org.apache.jmeter.processor.PostProcessor;
import org.apache.jmeter.testelement.AbstractTestElement;
import org.apache.jmeter.threads.JMeterContext;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * This is main class for JSON formatter which contains formatJSON method that
 * takes sample result and do pretty print in JSON
 */
public class JSONFormatter extends AbstractTestElement implements PostProcessor {
    private static final Logger log = LoggerFactory.getLogger(JSONFormatter.class);
    private static final long serialVersionUID = 1L;
    private static final JsonConfig config = new JsonConfig();
    private static final String INDENT = "    "; // TODO: make a property to manage the indent
    // a string, a separator, or anything else (number, true, null...)
    private static final Pattern TOKEN = Pattern.compile(
            "\"[^\"\\\\]*+(?:\\\\.[^\"\\\\]*+)*+\"|'[^'\\\\]*+(?:\\\\.[^'\\\\]*+)*+'|[{}\\[\\],:]|[^\\s{}\\[\\],:]++");

    public JSONFormatter() {
        super();
    }

    private String formatJSON(String json) {
        JSONSerializer.toJSON(json, config); // throws JSONException if it isn't JSON

        // indents the text itself, because json-lib changes values, like decimals that don't fit in a float
        Deque<String> tokens = new ArrayDeque<>();
        Matcher matcher = TOKEN.matcher(json);
        while (matcher.find()) {
            tokens.add(matcher.group());
        }
        return formatValue(tokens);
    }

    private String formatValue(Deque<String> tokens) {
        String open = tokens.poll();
        if (open == null) {
            throw new JSONException("Unexpected end of JSON");
        }
        if (!open.equals("{") && !open.equals("[")) {
            return open;
        }

        String close = open.equals("{") ? "}" : "]";
        List<String> items = new ArrayList<>();
        while (!close.equals(tokens.peek())) {
            String item = formatValue(tokens);
            if (":".equals(tokens.peek())) {
                tokens.remove();
                item += ": " + formatValue(tokens);
            }
            items.add(item);
            if (!close.equals(tokens.peek()) && !",".equals(tokens.poll())) {
                throw new JSONException("Expected ',' or '" + close + "' after " + item);
            }
        }
        tokens.remove();

        String body = String.join(",\n", items);
        if (items.size() > 1) {
            body = ("\n" + body).replace("\n", "\n" + INDENT) + "\n";
        }
        return open + body + close;
    }

    @Override
    public void process() {
        JMeterContext context = getThreadContext();
        String responseData = context.getPreviousResult().getResponseDataAsString();
        try {
            String str = this.formatJSON(responseData);
            context.getPreviousResult().setResponseData(str.getBytes());
        } catch (JSONException e) {
            log.warn("Failed to format JSON: " + e.getMessage());
            log.debug("Failed to format JSON", e);
        }
    }
}
