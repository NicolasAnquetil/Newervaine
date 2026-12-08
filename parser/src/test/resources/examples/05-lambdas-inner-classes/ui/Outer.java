package ui;

public class Outer {
    private int total;

    static class Nested { }

    class Inner {
        void bump() {
            total = total + 1;
        }
    }

    void run() {
        class Local { }
        Runnable r = () -> total = 0;
        Runnable a = new Runnable() {
            public void run() { }
        };
        r.run();
    }
}
