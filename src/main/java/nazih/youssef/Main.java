package nazih.youssef;

import java.util.Arrays;

import nazih.youssef.activation.Sigmoid;
import nazih.youssef.model.HiddenLayer;
import nazih.youssef.model.InputLayer;
import nazih.youssef.model.Layer;
import nazih.youssef.model.NeuralNetwork;
import nazih.youssef.model.OutputLayer;

public class Main {
    public static void main(String[] args) {
        NeuralNetwork network = new NeuralNetwork(42)
                .addLayer(new InputLayer(3))
                .addLayer(new HiddenLayer(5, new Sigmoid()))
                .addLayer(new OutputLayer(2, new Sigmoid()));

        System.out.println(network);
        System.out.println("connections: " + network.getConnectionCount());
        for (Layer layer : network.getLayers())
            System.out.println(layer.getType() + " -> " + layer.getNeurons().stream().map(n -> n.getId()).toList());

        double[] x = {1.0, 0.5, -1.0};
        double[] y = network.predict(x);
        System.out.println("x = " + Arrays.toString(x));
        System.out.println("y = " + Arrays.toString(y));
    }
}
