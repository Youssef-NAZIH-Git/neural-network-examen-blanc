package nazih.youssef.decorator;

import nazih.youssef.model.Layer;
import nazih.youssef.model.Neuron;

public class ScalingDecorator extends LayerDecorator {
    private final double factor;

    public ScalingDecorator(Layer layer, double factor) {
        super(layer);
        this.factor = factor;
    }

    @Override
    public void propagate() {
        layer.propagate();
        for (Neuron neuron : neurons)
            neuron.setOutput(neuron.getOutput() * factor);
    }

    @Override
    public String toString() {
        return layer + " scaled x" + factor;
    }
}
