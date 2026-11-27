package nazih.youssef.model;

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
