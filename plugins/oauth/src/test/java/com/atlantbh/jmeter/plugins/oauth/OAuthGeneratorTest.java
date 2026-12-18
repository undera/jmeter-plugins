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
package com.atlantbh.jmeter.plugins.oauth;

import java.util.List;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

public class OAuthGeneratorTest {

    public OAuthGeneratorTest() {
    }

    @BeforeClass
    public static void setUpClass() {
    }

    @AfterClass
    public static void tearDownClass() {
    }

    @Before
    public void setUp() {
    }

    @After
    public void tearDown() {
    }

    /**
     * Test of getInstance method, of class OAuthGenerator.
     */
    @Test
    public void testGetInstance() {
        System.out.println("getInstance");
        String consumerKey = "";
        String consumerSecret = "";
        OAuthGenerator expResult = null;
        OAuthGenerator result = OAuthGenerator.getInstance(consumerKey, consumerSecret);
    }

    /**
     * Test of getAuthorization method, of class OAuthGenerator.
     */
    @Test
    public void testGetAuthorization() {
        System.out.println("getAuthorization");
        String url = "http://localhost/";
        String method = "";
        OAuthGenerator instance = OAuthGenerator.getInstance("http://localhost/", "");
        String expResult = "";
        String result = instance.getAuthorization(url, method);
    }

    /**
     * Query values containing '=' (base64 padding, filter expressions) must
     * be kept whole, otherwise the OAuth signature is computed over an
     * empty value and the server rejects the request.
     */
    @Test
    public void testProcessQueryParametersKeepsEqualsInValue() {
        OAuthGenerator instance = OAuthGenerator.getInstance("key", "secret");
        List<Parameter> params = instance.processQueryParameters(
                "token=abc==&filter=a=b&plain=x&empty=&flag");
        Assert.assertEquals(5, params.size());
        Assert.assertEquals("token", params.get(0).getKey());
        Assert.assertEquals("abc==", params.get(0).getValue());
        Assert.assertEquals("filter", params.get(1).getKey());
        Assert.assertEquals("a=b", params.get(1).getValue());
        Assert.assertEquals("x", params.get(2).getValue());
        Assert.assertEquals("", params.get(3).getValue());
        Assert.assertEquals("flag", params.get(4).getKey());
        Assert.assertEquals("", params.get(4).getValue());
    }
}
