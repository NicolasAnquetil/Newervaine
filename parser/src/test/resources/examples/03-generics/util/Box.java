package util;

import java.util.List;

public class Box<T extends Number> {
    private T value;
    private List<T> items;

    public T get() {
        return value;
    }

    public <R> R pick(R other) {
        return other;
    }

    public int count() {
        return items.size();
    }
}

class IntBox extends Box<Integer> { }
