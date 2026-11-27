package nazih.youssef.model;

import java.util.ArrayList;
import java.util.List;

import nazih.youssef.activation.ActivationFunction;

public class Neuron {
    private String id;
    private final List<Connection> incoming = new ArrayList<>();
    private final List<Connection> outgoing = new ArrayList<>();
    private ActivationFunction activation;
    private double bias;
    private double output;

    public Neuron(String id, ActivationFunction activation) {
        this.id = id;
        this.activation = activation;
    }

    public double weightedSum() {
        double sum = bias;
        for (Connection c : incoming)
            sum += c.getSource().getOutput() * c.getWeight();
        return sum;
    }

    public void activate(double[] layerSums, int index) {
        output = activation.apply(layerSums)[index];
    }

    public void connectTo(Neuron destination, double weight) {
        Connection connection = new Connection(this, destination, weight);
        outgoing.add(connection);
        destination.incoming.add(connection);
    }

    public String getId() {
        return id;
    }

    void setId(String id) {
        this.id = id;
    }

    public List<Connection> getIncoming() {
        return incoming;
    }

    public List<Connection> getOutgoing() {
        return outgoing;
    }

    public ActivationFunction getActivation() {
        return activation;
    }

    public void setActivation(ActivationFunction activation) {
        this.activation = activation;
    }

    public double getBias() {
        return bias;
    }

    public void setBias(double bias) {
        this.bias = bias;
    }

    public double getOutput() {
        return output;
    }

    public void setOutput(double output) {
        this.output = output;
    }
}
