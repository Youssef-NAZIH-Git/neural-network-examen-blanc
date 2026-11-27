package nazih.youssef.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class NeuralNetwork {
    private final List<Layer> layers = new ArrayList<>();
    private final Random random;

    public NeuralNetwork() {
        this(new Random());
    }

    public NeuralNetwork(long seed) {
        this(new Random(seed));
    }

    private NeuralNetwork(Random random) {
        this.random = random;
    }

    public NeuralNetwork addLayer(Layer layer) {
        boolean first = layers.isEmpty();
        if (first != (layer instanceof InputLayer))
            throw new IllegalArgumentException("the input layer must be the first and only the first layer");
        if (!first && getLastLayer() instanceof OutputLayer)
            throw new IllegalStateException("no layer can be added after the output layer");

        layer.setIndex(layers.size());
        if (!first)
            getLastLayer().connectTo(layer, random);
        layers.add(layer);
        return this;
    }

    public double[] predict(double[] input) {
        if (layers.size() < 2 || !(getLastLayer() instanceof OutputLayer))
            throw new IllegalStateException("the network needs an input and an output layer");

        ((InputLayer) layers.getFirst()).setInputs(input);
        for (Layer layer : layers)
            layer.propagate();
        return getLastLayer().getOutputs();
    }

    public List<Layer> getLayers() {
        return Collections.unmodifiableList(layers);
    }

    public int getConnectionCount() {
        return layers.stream()
                .flatMap(l -> l.getNeurons().stream())
                .mapToInt(n -> n.getOutgoing().size())
                .sum();
    }

    private Layer getLastLayer() {
        return layers.getLast();
    }

    @Override
    public String toString() {
        return "NeuralNetwork" + layers;
    }
}
