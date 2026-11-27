package nazih.youssef.model;

public class ConstructionState implements NetworkState {
    @Override
    public void train(NeuralNetwork network, double[][] inputs, double[][] targets) {
        network.setState(new TrainingState());
        network.runTraining(inputs, targets);
        network.setState(new TrainedState());
    }

    @Override
    public void fit(NeuralNetwork network, double[][] inputs, double[][] targets) {
        train(network, inputs, targets);
    }

    @Override
    public String name() {
        return "Construction";
    }
}
