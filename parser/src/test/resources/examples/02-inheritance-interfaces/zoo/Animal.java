package zoo;

public abstract class Animal implements Named, java.io.Serializable {
    public abstract String sound();
}

class Dog extends Animal {
    public String name() {
        return super.toString();
    }

    public String sound() {
        return System.lineSeparator();
    }
}
