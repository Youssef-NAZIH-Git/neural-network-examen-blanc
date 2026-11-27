package nazih.youssef.activation;

public class Tanh implements ActivationFunction {
    @Override
    public double apply(double x) {
        return Math.tanh(x);
    }

    @Override
    public String name() {
        return "Tanh";
    }
}
