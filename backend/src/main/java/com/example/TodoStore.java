package com.example;

import java.util.ArrayList;
import java.util.List;

/** Keeps the todos in memory (they reset when the app restarts). */
public class TodoStore {

    private final List<Todo> todos = new ArrayList<>();
    private int nextId = 1;

    public synchronized Todo add(String text) {
        Todo todo = new Todo(nextId++, text);
        todos.add(todo);
        return todo;
    }

    public synchronized List<Todo> list() {
        return new ArrayList<>(todos);
    }

    public synchronized boolean delete(int id) {
        return todos.removeIf(t -> t.id() == id);
    }

    public synchronized String toJson() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < todos.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(todos.get(i).toJson());
        }
        return sb.append(']').toString();
    }
}
