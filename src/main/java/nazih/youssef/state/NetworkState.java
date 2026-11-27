package nazih.youssef.state;

import nazih.youssef.model.NeuralNetwork;

public interface NetworkState {
    default void train(NeuralNetwork network, double[][] inputs, double[][] targets) {
        throw new IllegalStateException("cannot train while in state " + name());
    }

    default void fit(NeuralNetwork network, double[][] inputs, double[][] targets) {
        throw new IllegalStateException("cannot fit while in state " + name());
    }

    default double[] predict(NeuralNetwork network, double[] input) {
        throw new IllegalStateException("cannot predict while in state " + name() + ", the network must be trained first");
    }

    String name();
}
