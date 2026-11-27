package nazih.youssef.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

import nazih.youssef.activation.ActivationFunction;
import nazih.youssef.observer.Observable;
import nazih.youssef.observer.Observer;
import nazih.youssef.security.SecuredByAspect;

public class NeuralNetwork implements Observable {
    private static final int EPOCHS = 200;
    private static final double STEP = 0.1;

    private final List<Layer> layers = new ArrayList<>();
    private final List<Observer> observers = new ArrayList<>();
    private final Random random;
    private NetworkState state = new ConstructionState();
    private double loss = Double.NaN;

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
        if (first != (layer.getBase() instanceof InputLayer))
            throw new IllegalArgumentException("the input layer must be the first and only the first layer");
        if (!first && getLastLayer().getBase() instanceof OutputLayer)
            throw new IllegalStateException("no layer can be added after the output layer");

        layer.setIndex(layers.size());
        if (!first)
            getLastLayer().connectTo(layer, random);
        layers.add(layer);
        return this;
    }

    @SecuredByAspect(roles = "ADMIN")
    public void train(double[][] inputs, double[][] targets) {
        checkTrainingData(inputs, targets);
        state.train(this, inputs, targets);
    }

    @SecuredByAspect(roles = "ADMIN")
    public void fit(double[][] inputs, double[][] targets) {
        checkTrainingData(inputs, targets);
        state.fit(this, inputs, targets);
    }

    @SecuredByAspect(roles = {"USER", "ADMIN"})
    public double[] predict(double[] input) {
        return state.predict(this, input);
    }

    double[] forward(double[] input) {
        ((InputLayer) layers.getFirst().getBase()).setInputs(input);
        for (Layer layer : layers)
            layer.propagate();
        return getLastLayer().getOutputs();
    }

    void runTraining(double[][] inputs, double[][] targets) {
        loss = computeLoss(inputs, targets);
        for (int epoch = 0; epoch < EPOCHS; epoch++) {
            for (Layer layer : layers.subList(1, layers.size())) {
                for (Neuron neuron : layer.getNeurons()) {
                    for (Connection connection : neuron.getIncoming()) {
                        double oldWeight = connection.getWeight();
                        connection.setWeight(Math.clamp(oldWeight + random.nextGaussian() * STEP, 0, 1));
                        if (!improves(inputs, targets))
                            connection.setWeight(oldWeight);
                    }
                    double oldBias = neuron.getBias();
                    neuron.setBias(oldBias + random.nextGaussian() * STEP);
                    if (!improves(inputs, targets))
                        neuron.setBias(oldBias);
                }
            }
        }
    }

    private boolean improves(double[][] inputs, double[][] targets) {
        double newLoss = computeLoss(inputs, targets);
        if (newLoss >= loss)
            return false;
        loss = newLoss;
        return true;
    }

    private double computeLoss(double[][] inputs, double[][] targets) {
        double sum = 0;
        for (int i = 0; i < inputs.length; i++) {
            double[] output = forward(inputs[i]);
            for (int j = 0; j < output.length; j++)
                sum += Math.pow(output[j] - targets[i][j], 2);
        }
        return sum / inputs.length;
    }

    private void checkTrainingData(double[][] inputs, double[][] targets) {
        if (layers.size() < 2 || !(getLastLayer().getBase() instanceof OutputLayer))
            throw new IllegalStateException("the network needs an input and an output layer");
        if (inputs.length == 0 || inputs.length != targets.length)
            throw new IllegalArgumentException("inputs and targets must have the same non zero size");
        for (int i = 0; i < inputs.length; i++) {
            if (inputs[i].length != layers.getFirst().size() || targets[i].length != getLastLayer().size())
                throw new IllegalArgumentException("sample " + i + " does not match the input or output layer size");
        }
    }

    void setState(NetworkState state) {
        this.state = state;
        notifyObservers();
    }

    @Override
    public void subscribe(Observer observer) {
        observers.add(observer);
    }

    @Override
    public void unsubscribe(Observer observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers() {
        for (Observer observer : observers)
            observer.update(this);
    }

    public String getStateName() {
        return state.name();
    }

    public double getLoss() {
        return loss;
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

    public static NetworkBuilder builder() {
        return new NetworkBuilder();
    }

    public static class NetworkBuilder {
        private final List<Supplier<Layer>> layers = new ArrayList<>();
        private final List<Observer> observers = new ArrayList<>();
        private Long seed;

        public NetworkBuilder seed(long seed) {
            this.seed = seed;
            return this;
        }

        public NetworkBuilder input(int size) {
            layers.add(() -> new InputLayer(size));
            return this;
        }

        public NetworkBuilder hidden(int size, ActivationFunction activation) {
            layers.add(() -> new HiddenLayer(size, activation));
            return this;
        }

        public NetworkBuilder output(int size, ActivationFunction activation) {
            layers.add(() -> new OutputLayer(size, activation));
            return this;
        }

        public NetworkBuilder observer(Observer observer) {
            observers.add(observer);
            return this;
        }

        public NeuralNetwork build() {
            NeuralNetwork network = seed == null ? new NeuralNetwork() : new NeuralNetwork(seed);
            for (Supplier<Layer> layer : layers)
                network.addLayer(layer.get());
            observers.forEach(network::subscribe);
            return network;
        }
    }
}
