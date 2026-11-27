package nazih.youssef.activation;

public class Identity implements ActivationFunction {
    @Override
    public double apply(double x) {
        return x;
    }

    @Override
    public String name() {
        return "Identity";
    }
}
