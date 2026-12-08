package app;

public @interface Retry {
    int times();
    String reason() default "none";
}
