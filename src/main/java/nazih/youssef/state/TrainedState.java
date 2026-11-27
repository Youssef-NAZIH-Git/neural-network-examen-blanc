package nazih.youssef.state;

import nazih.youssef.model.NeuralNetwork;

public class TrainedState implements NetworkState {
    @Override
    public double[] predict(NeuralNetwork network, double[] input) {
        return network.forward(input);
    }

    @Override
    public String name() {
        return "Trained";
    }
}
