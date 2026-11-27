package nazih.youssef.observer;

import java.util.ArrayList;
import java.util.List;

import nazih.youssef.model.NeuralNetwork;

public class Dashboard implements Observer {
    private final List<String> history = new ArrayList<>();
    private NeuralNetwork network;

    @Override
    public void update(Observable source) {
        if (source instanceof NeuralNetwork neuralNetwork) {
            network = neuralNetwork;
            history.add(network.getStateName());
            System.out.println("[dashboard] new state : " + network.getStateName());
        }
    }

    public void printStats() {
        System.out.println("[dashboard] transitions : " + history.size() + " " + history);
        if (network != null) {
            System.out.println("[dashboard] current state : " + network.getStateName());
            System.out.println("[dashboard] layers : " + network.getLayers());
            System.out.println("[dashboard] connections : " + network.getConnectionCount());
            System.out.println("[dashboard] loss : " + network.getLoss());
        }
    }
}
