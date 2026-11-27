package nazih.youssef.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

import nazih.youssef.activation.ActivationFunction;

public abstract class Layer {
    protected final List<Neuron> neurons;

    protected Layer(int size, ActivationFunction activation) {
        if (size <= 0)
            throw new IllegalArgumentException("a layer needs at least one neuron");
        neurons = new ArrayList<>();
        for (int i = 0; i < size; i++)
            neurons.add(new Neuron("?" + (i + 1), activation));
    }

    protected Layer(Layer layer) {
        neurons = layer.neurons;
    }

    public abstract String getType();

    public Layer getBase() {
        return this;
    }

    public void propagate() {
        double[] sums = neurons.stream().mapToDouble(Neuron::weightedSum).toArray();
        for (int i = 0; i < neurons.size(); i++)
            neurons.get(i).activate(sums, i);
    }

    public void connectTo(Layer next, Random random) {
        for (Neuron source : neurons)
            for (Neuron destination : next.neurons)
                source.connectTo(destination, random.nextDouble());
    }

    void setIndex(int index) {
        for (int i = 0; i < neurons.size(); i++)
            neurons.get(i).setId("%d%d".formatted(index, i + 1));
    }

    public void setActivation(ActivationFunction activation) {
        neurons.forEach(n -> n.setActivation(activation));
    }

    public double[] getOutputs() {
        return neurons.stream().mapToDouble(Neuron::getOutput).toArray();
    }

    public List<Neuron> getNeurons() {
        return neurons;
    }

    public int size() {
        return neurons.size();
    }

    @Override
    public String toString() {
        String activations = neurons.stream()
                .map(n -> n.getActivation().name())
                .distinct()
                .collect(Collectors.joining("/"));
        return "%s(%d, %s)".formatted(getType(), size(), activations);
    }
}
