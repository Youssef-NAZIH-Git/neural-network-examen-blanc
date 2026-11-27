package nazih.youssef.model;

import nazih.youssef.activation.ActivationFunction;

public class HiddenLayer extends Layer {
    public HiddenLayer(int size, ActivationFunction activation) {
        super(size, activation);
    }

    @Override
    public String getType() {
        return "HiddenLayer";
    }
}
