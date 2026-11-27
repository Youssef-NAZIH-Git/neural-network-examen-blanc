package nazih.youssef.decorator;

import nazih.youssef.model.Layer;
import nazih.youssef.model.Neuron;

public class ClippingDecorator extends LayerDecorator {
    private final double min;
    private final double max;

    public ClippingDecorator(Layer layer, double min, double max) {
        super(layer);
        if (min > max)
            throw new IllegalArgumentException("min must be lower than max");
        this.min = min;
        this.max = max;
    }

    @Override
    public void propagate() {
        layer.propagate();
        for (Neuron neuron : neurons)
            neuron.setOutput(Math.clamp(neuron.getOutput(), min, max));
    }

    @Override
    public String toString() {
        return layer + " clipped to [" + min + ", " + max + "]";
    }
}
