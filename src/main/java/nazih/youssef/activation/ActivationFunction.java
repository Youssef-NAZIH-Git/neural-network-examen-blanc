package nazih.youssef.activation;

import java.util.Arrays;

public interface ActivationFunction {
    double apply(double x);

    default double[] apply(double[] xs) {
        return Arrays.stream(xs).map(this::apply).toArray();
    }

    String name();
}
