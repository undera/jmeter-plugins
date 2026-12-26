/*
 * Copyright 2013 undera.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.atlantbh.jmeter.plugins.jsonutils.jsonformatter;

import org.apache.jmeter.samplers.SampleResult;
import org.apache.jmeter.threads.JMeterContext;
import org.apache.jmeter.threads.JMeterContextService;
import org.junit.Assert;
import org.junit.Test;

public class JSONFormatterTest {

    @Test
    public void testProcess_dict() {
        System.out.println("process dict");
        JSONFormatter instance = new JSONFormatter();
        JMeterContext threadContext = JMeterContextService.getContext();
        SampleResult res = new SampleResult();
        res.setResponseData("{\"a\":1,\"b\":2}", "UTF8");
        threadContext.setPreviousResult(res);
        instance.process();
        Assert.assertEquals("{\n    \"a\": 1,\n    \"b\": 2\n}", res.getResponseDataAsString());
    }

    @Test
    public void testProcess_array() {
        System.out.println("process array");
        JSONFormatter instance = new JSONFormatter();
        JMeterContext threadContext = JMeterContextService.getContext();
        SampleResult res = new SampleResult();
        res.setResponseData("[]", "UTF8");
        threadContext.setPreviousResult(res);
        instance.process();
    }

    @Test
    public void testProcess_string() {
        System.out.println("process str");
        JSONFormatter instance = new JSONFormatter();
        JMeterContext threadContext = JMeterContextService.getContext();
        SampleResult res = new SampleResult();
        res.setResponseData("\"str\"", "UTF8");
        threadContext.setPreviousResult(res);
        instance.process();
    }

    @Test
    public void testProcess_float() {
        System.out.println("process float");
        JSONFormatter instance = new JSONFormatter();
        JMeterContext threadContext = JMeterContextService.getContext();
        SampleResult res = new SampleResult();
        res.setResponseData("3.14", "UTF8");
        threadContext.setPreviousResult(res);
        instance.process();
    }

    @Test
    public void testProcess_null() {
        System.out.println("process null");
        JSONFormatter instance = new JSONFormatter();
        JMeterContext threadContext = JMeterContextService.getContext();
        SampleResult res = new SampleResult();
        res.setResponseData("null", "UTF8");
        threadContext.setPreviousResult(res);
        instance.process();
    }

    @Test
    public void testProcess_Failure() {
        System.out.println("process");
        JSONFormatter instance = new JSONFormatter();
        JMeterContext threadContext = JMeterContextService.getContext();
        SampleResult res = new SampleResult();
        res.setResponseData("<html>", "UTF8");
        threadContext.setPreviousResult(res);
        instance.process();
    }

    private String format(String json) {
        JSONFormatter instance = new JSONFormatter();
        SampleResult res = new SampleResult();
        res.setResponseData(json, "UTF8");
        JMeterContextService.getContext().setPreviousResult(res);
        instance.process();
        return res.getResponseDataAsString();
    }

    @Test
    public void testProcess_keepsValues() {
        Assert.assertEquals("[\n    51.5073509,\n    123456789012.5,\n    1.10,\n    1E5\n]",
                format("[51.5073509,123456789012.5,1.10,1E5]"));
        Assert.assertEquals("[\n    null,\n    \"null\",\n    \"</b>\"\n]",
                format("[null,\"null\",\"</b>\"]"));
    }

    @Test
    public void testProcess_nested() {
        String formatted = "{\n    \"a\": {\"b\": [\n        1,\n        {}\n    ]},\n    \"c, \\\"d\\\": {\": []\n}";
        Assert.assertEquals(formatted, format("{\"a\":{\"b\":[1,{ }]} , \"c, \\\"d\\\": {\" :\n[]}"));
        Assert.assertEquals(formatted, format(formatted));
    }

    @Test
    public void testProcess_invalidIsUnchanged() {
        for (String json : new String[]{"{\"a\":1", "[1 2]", "{\"a\"=1;\"b\":2}", ""}) {
            Assert.assertEquals(json, format(json));
        }
    }
}
