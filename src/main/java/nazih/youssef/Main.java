package nazih.youssef;

import java.util.Arrays;

import nazih.youssef.activation.ReLU;
import nazih.youssef.activation.Sigmoid;
import nazih.youssef.activation.SoftMax;
import nazih.youssef.activation.Tanh;
import nazih.youssef.model.HiddenLayer;
import nazih.youssef.model.InputLayer;
import nazih.youssef.model.Layer;
import nazih.youssef.model.NeuralNetwork;
import nazih.youssef.model.Neuron;
import nazih.youssef.model.OutputLayer;

public class Main {
    public static void main(String[] args) {
        HiddenLayer hidden = new HiddenLayer(5, new Sigmoid());
        OutputLayer output = new OutputLayer(2, new Sigmoid());
        NeuralNetwork network = new NeuralNetwork(42)
                .addLayer(new InputLayer(3))
                .addLayer(hidden)
                .addLayer(output);

        System.out.println(network);
        System.out.println("connections: " + network.getConnectionCount());
        for (Layer layer : network.getLayers())
            System.out.println(layer.getType() + " -> " + layer.getNeurons().stream().map(Neuron::getId).toList());

        double[] x = {1.0, 0.5, -1.0};
        System.out.println("\nx = " + Arrays.toString(x));
        show(network, x);

        output.setActivation(new SoftMax());
        show(network, x);

        hidden.setActivation(new Tanh());
        show(network, x);

        hidden.getNeurons().getFirst().setActivation(new ReLU());
        show(network, x);
    }

    private static void show(NeuralNetwork network, double[] x) {
        double[] y = network.predict(x);
        System.out.printf("%-75s y = %s, sum = %.4f%n", network, Arrays.toString(y), Arrays.stream(y).sum());
    }
}
