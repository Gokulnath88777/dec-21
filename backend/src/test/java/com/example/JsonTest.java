package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class JsonTest {

    @Test
    void quoteEscapesSpecialCharacters() {
        assertEquals("\"say \\\"hi\\\"\"", Json.quote("say \"hi\""));
        assertEquals("\"a\\nb\"", Json.quote("a\nb"));
    }

    @Test
    void extractsTextField() {
        assertEquals("Learn Docker", Json.extractText("{\"text\":\"Learn Docker\"}"));
        assertEquals("Learn Docker", Json.extractText("{ \"text\" : \"Learn Docker\" }"));
    }

    @Test
    void extractsEscapedQuotes() {
        assertEquals("say \"hi\"", Json.extractText("{\"text\":\"say \\\"hi\\\"\"}"));
    }

    @Test
    void returnsNullWhenMissing() {
        assertNull(Json.extractText("{\"other\":\"x\"}"));
        assertNull(Json.extractText(null));
    }
}
