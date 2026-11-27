package nazih.youssef.model;

import nazih.youssef.activation.ActivationFunction;

public class OutputLayer extends Layer {
    public OutputLayer(int size, ActivationFunction activation) {
        super(size, activation);
    }

    @Override
    public String getType() {
        return "OutputLayer";
    }
}
