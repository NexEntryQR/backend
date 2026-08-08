package com.eventaccess;

import com.jayway.jsonpath.JsonPath;
import java.nio.charset.StandardCharsets;
import org.springframework.test.web.servlet.MvcResult;

final class JsonPathSupport {

    private JsonPathSupport() {
    }

    static long longValue(MvcResult result, String path) throws java.io.UnsupportedEncodingException {
        Number number = JsonPath.read(result.getResponse().getContentAsString(StandardCharsets.UTF_8), path);
        return number.longValue();
    }
}
