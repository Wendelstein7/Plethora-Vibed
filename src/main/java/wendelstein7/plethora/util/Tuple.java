package wendelstein7.plethora.util;

/** A simple pair of values. */
public record Tuple<A, B>(A a, B b) {
    public A getA() {
        return a;
    }

    public B getB() {
        return b;
    }
}
