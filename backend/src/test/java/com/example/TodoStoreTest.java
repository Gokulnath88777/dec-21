package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TodoStoreTest {

    @Test
    void startsEmpty() {
        assertEquals("[]", new TodoStore().toJson());
    }

    @Test
    void addGivesIncreasingIds() {
        TodoStore store = new TodoStore();
        assertEquals(1, store.add("one").id());
        assertEquals(2, store.add("two").id());
        assertEquals(2, store.list().size());
    }

    @Test
    void deleteRemovesTodo() {
        TodoStore store = new TodoStore();
        Todo t = store.add("temp");
        assertTrue(store.delete(t.id()));
        assertFalse(store.delete(t.id()));
        assertEquals(0, store.list().size());
    }

    @Test
    void toJsonListsTodos() {
        TodoStore store = new TodoStore();
        store.add("one");
        assertEquals("[{\"id\":1,\"text\":\"one\"}]", store.toJson());
    }
}
