package nazih.youssef.model;

import nazih.youssef.activation.Identity;

public class InputLayer extends Layer {
    public InputLayer(int size) {
        super(size, new Identity());
    }

    public void setInputs(double[] inputs) {
        if (inputs.length != size())
            throw new IllegalArgumentException("expected " + size() + " inputs, got " + inputs.length);
        for (int i = 0; i < inputs.length; i++)
            neurons.get(i).setOutput(inputs[i]);
    }

    @Override
    public void propagate() {
    }

    @Override
    public String getType() {
        return "InputLayer";
    }
}
