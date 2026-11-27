package nazih.youssef.activation;

import java.util.Arrays;

public class SoftMax implements ActivationFunction {
    @Override
    public double apply(double x) {
        throw new UnsupportedOperationException("softmax needs the sums of the whole layer");
    }

    @Override
    public double[] apply(double[] xs) {
        double max = Arrays.stream(xs).max().orElse(0);
        double[] exps = Arrays.stream(xs).map(x -> Math.exp(x - max)).toArray();
        double total = Arrays.stream(exps).sum();
        return Arrays.stream(exps).map(e -> e / total).toArray();
    }

    @Override
    public String name() {
        return "SoftMax";
    }
}
