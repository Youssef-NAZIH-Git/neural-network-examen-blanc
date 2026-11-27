package nazih.youssef.activation.legacy;

public class LegacyStep implements LegacyActivation {
    @Override
    public float compute(float input) {
        return input >= 0 ? 1f : 0f;
    }

    @Override
    public String getLabel() {
        return "LegacyStep";
    }
}
