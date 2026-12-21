package com.example;

public record Todo(int id, String text) {
    public String toJson() {
        return "{\"id\":" + id + ",\"text\":" + Json.quote(text) + "}";
    }
}
