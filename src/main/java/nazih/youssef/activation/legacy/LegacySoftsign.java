package nazih.youssef.activation.legacy;

public class LegacySoftsign implements LegacyActivation {
    @Override
    public float compute(float input) {
        return input / (1f + Math.abs(input));
    }

    @Override
    public String getLabel() {
        return "LegacySoftsign";
    }
}
