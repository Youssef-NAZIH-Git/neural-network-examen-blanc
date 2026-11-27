package nazih.youssef.activation.legacy;

import java.util.Objects;

import nazih.youssef.activation.ActivationFunction;

public class LegacyActivationAdapter implements ActivationFunction {
    private final LegacyActivation legacy;

    public LegacyActivationAdapter(LegacyActivation legacy) {
        this.legacy = Objects.requireNonNull(legacy);
    }

    @Override
    public double apply(double x) {
        return legacy.compute((float) x);
    }

    @Override
    public String name() {
        return legacy.getLabel() + "[adapter]";
    }
}
