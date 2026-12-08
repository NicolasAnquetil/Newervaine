package shop;

public class Counter {
    private int count = 0;
    private final String label;

    public Counter(String label) {
        this.label = label;
    }

    public int next() {
        count = count + 1;
        return count;
    }

    public String describe() {
        return label.trim();
    }
}
