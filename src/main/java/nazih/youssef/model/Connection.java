package nazih.youssef.model;

public class Connection {
    private final Neuron source;
    private final Neuron destination;
    private double weight;

    public Connection(Neuron source, Neuron destination, double weight) {
        this.source = source;
        this.destination = destination;
        setWeight(weight);
    }

    public Neuron getSource() {
        return source;
    }

    public Neuron getDestination() {
        return destination;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        if (weight < 0 || weight > 1)
            throw new IllegalArgumentException("weight must be between 0 and 1, got " + weight);
        this.weight = weight;
    }

    @Override
    public String toString() {
        return "%s -> %s (w=%.3f)".formatted(source.getId(), destination.getId(), weight);
    }
}
