package nazih.youssef.activation;

public class ReLU implements ActivationFunction {
    @Override
    public double apply(double x) {
        return Math.max(0, x);
    }

    @Override
    public String name() {
        return "ReLU";
    }
}
