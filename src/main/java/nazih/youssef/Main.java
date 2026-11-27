package nazih.youssef;

import java.util.Arrays;

import nazih.youssef.activation.ReLU;
import nazih.youssef.activation.Sigmoid;
import nazih.youssef.activation.SoftMax;
import nazih.youssef.activation.Tanh;
import nazih.youssef.activation.legacy.LegacyActivationAdapter;
import nazih.youssef.activation.legacy.LegacySoftsign;
import nazih.youssef.activation.legacy.LegacyStep;
import nazih.youssef.activation.legacy.LegacyStepAdapter;
import nazih.youssef.model.HiddenLayer;
import nazih.youssef.model.InputLayer;
import nazih.youssef.model.Layer;
import nazih.youssef.model.NeuralNetwork;
import nazih.youssef.model.Neuron;
import nazih.youssef.model.OutputLayer;

public class Main {
    private static final double[] X = {1.0, 0.5, -1.0};

    public static void main(String[] args) {
        strategyDemo();
        adapterDemo();
    }

    private static void strategyDemo() {
        System.out.println("=== a : strategy ===");
        NeuralNetwork network = buildNetwork();
        Layer hidden = network.getLayers().get(1);
        Layer output = network.getLayers().get(2);

        System.out.println("connections: " + network.getConnectionCount());
        for (Layer layer : network.getLayers())
            System.out.println(layer.getType() + " -> " + layer.getNeurons().stream().map(Neuron::getId).toList());
        System.out.println("x = " + Arrays.toString(X));
        show(network);

        output.setActivation(new SoftMax());
        show(network);

        hidden.setActivation(new Tanh());
        show(network);

        hidden.getNeurons().getFirst().setActivation(new ReLU());
        show(network);
    }

    private static void adapterDemo() {
        System.out.println("\n=== b : adapter ===");
        NeuralNetwork network = buildNetwork();
        Layer hidden = network.getLayers().get(1);
        network.getLayers().get(2).setActivation(new SoftMax());
        show(network);

        hidden.setActivation(new LegacyActivationAdapter(new LegacySoftsign()));
        show(network);

        hidden.setActivation(new LegacyActivationAdapter(new LegacyStep()));
        show(network);

        hidden.setActivation(new LegacyStepAdapter());
        show(network);
    }

    private static NeuralNetwork buildNetwork() {
        return new NeuralNetwork(42)
                .addLayer(new InputLayer(3))
                .addLayer(new HiddenLayer(5, new Sigmoid()))
                .addLayer(new OutputLayer(2, new Sigmoid()));
    }

    private static void show(NeuralNetwork network) {
        double[] y = network.predict(X);
        System.out.printf("%-100s y = %s, sum = %.4f%n", network, Arrays.toString(y), Arrays.stream(y).sum());
    }
}
