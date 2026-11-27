package nazih.youssef.activation.legacy;

import nazih.youssef.activation.ActivationFunction;

public class LegacyStepAdapter extends LegacyStep implements ActivationFunction {
    @Override
    public double apply(double x) {
        return super.compute((float) x);
    }

    @Override
    public String name() {
        return super.getLabel() + "[class adapter]";
    }
}
