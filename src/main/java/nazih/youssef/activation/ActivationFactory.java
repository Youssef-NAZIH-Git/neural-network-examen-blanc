package nazih.youssef.activation;

import java.util.Locale;
import java.util.Map;

import nazih.youssef.activation.legacy.LegacyActivationAdapter;
import nazih.youssef.activation.legacy.LegacyStep;

public final class ActivationFactory {
    private static final Map<String, ActivationFunction> REGISTRY = Map.of(
            "IDENTITY", new Identity(),
            "SIGMOID", new Sigmoid(),
            "TANH", new Tanh(),
            "RELU", new ReLU(),
            "SOFTMAX", new SoftMax(),
            "STEP", new LegacyActivationAdapter(new LegacyStep())
    );

    private ActivationFactory() {
    }

    public static ActivationFunction create(String name) {
        ActivationFunction function = REGISTRY.get(name.trim().toUpperCase(Locale.ROOT));
        if (function == null)
            throw new IllegalArgumentException("unknown activation function : " + name);
        return function;
    }
}
