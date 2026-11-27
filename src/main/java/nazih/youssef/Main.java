package nazih.youssef;

import java.util.Arrays;

import nazih.youssef.activation.ActivationFactory;
import nazih.youssef.activation.ReLU;
import nazih.youssef.activation.Sigmoid;
import nazih.youssef.activation.SoftMax;
import nazih.youssef.activation.Tanh;
import nazih.youssef.activation.legacy.LegacyActivationAdapter;
import nazih.youssef.activation.legacy.LegacySoftsign;
import nazih.youssef.activation.legacy.LegacyStep;
import nazih.youssef.activation.legacy.LegacyStepAdapter;
import nazih.youssef.decorator.ClippingDecorator;
import nazih.youssef.decorator.ScalingDecorator;
import nazih.youssef.model.HiddenLayer;
import nazih.youssef.model.InputLayer;
import nazih.youssef.model.Layer;
import nazih.youssef.model.NeuralNetwork;
import nazih.youssef.model.Neuron;
import nazih.youssef.model.OutputLayer;
import nazih.youssef.observer.Dashboard;
import nazih.youssef.security.SecurityContext;

public class Main {
    private static final double[] X = {1.0, 0.5, -1.0};
    private static final double[][] INPUTS = {{1, 0, 0}, {0, 0, 1}, {1, 0.5, 0}, {0, 0.5, 1}};
    private static final double[][] TARGETS = {{1, 0}, {0, 1}, {1, 0}, {0, 1}};

    public static void main(String[] args) {
        SecurityContext security = SecurityContext.getInstance();
        security.authenticate("root", "1234");
        try {
            strategyDemo();
            adapterDemo();
            stateDemo();
            observerDemo();
            decoratorDemo();
            improvementsDemo();
        } finally {
            security.clear();
        }
        securityDemo();
    }

    private static void improvementsDemo() {
        System.out.println("\n=== 4 : builder and factory ===");
        Dashboard dashboard = new Dashboard();
        NeuralNetwork network = NeuralNetwork.builder()
                .seed(42)
                .input(3)
                .hidden(5, ActivationFactory.create("tanh"))
                .output(2, ActivationFactory.create("softmax"))
                .observer(dashboard)
                .build();
        network.train(INPUTS, TARGETS);
        show(network);

        try {
            ActivationFactory.create("gelu");
        } catch (IllegalArgumentException e) {
            System.out.println("refused: " + e.getMessage());
        }
    }

    private static void securityDemo() {
        System.out.println("\n=== g : security ===");
        SecurityContext security = SecurityContext.getInstance();

        security.authenticate("root", "1234");
        NeuralNetwork network = trainedNetwork();
        System.out.println("root trained the network");

        security.authenticate("user", "1234");
        try {
            show(network);
            try {
                network.train(INPUTS, TARGETS);
            } catch (SecurityException e) {
                System.out.println("user : " + e.getMessage());
            }
        } finally {
            security.clear();
        }

        try {
            network.predict(X);
        } catch (SecurityException e) {
            System.out.println("anonymous : " + e.getMessage());
        }

        try {
            security.authenticate("user", "0000");
        } catch (SecurityException e) {
            System.out.println("wrong password : " + e.getMessage());
        }
    }

    private static void strategyDemo() {
        System.out.println("=== a : strategy ===");
        NeuralNetwork network = trainedNetwork();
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
        NeuralNetwork network = trainedNetwork();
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

    private static void stateDemo() {
        System.out.println("\n=== c : state ===");
        NeuralNetwork network = buildNetwork();
        System.out.println("state: " + network.getStateName());

        try {
            network.predict(X);
        } catch (IllegalStateException e) {
            System.out.println("refused: " + e.getMessage());
        }

        network.fit(INPUTS, TARGETS);
        System.out.println("state: " + network.getStateName() + ", loss = " + network.getLoss());
        for (int i = 0; i < INPUTS.length; i++)
            System.out.println(Arrays.toString(INPUTS[i]) + " -> " + Arrays.toString(network.predict(INPUTS[i]))
                    + " expected " + Arrays.toString(TARGETS[i]));

        try {
            network.train(INPUTS, TARGETS);
        } catch (IllegalStateException e) {
            System.out.println("refused: " + e.getMessage());
        }
    }

    private static void observerDemo() {
        System.out.println("\n=== d : observer ===");
        NeuralNetwork network = buildNetwork();
        Dashboard dashboard = new Dashboard();
        network.subscribe(dashboard);
        network.subscribe(source -> {
            if (source instanceof NeuralNetwork n)
                System.out.println("[lambda] network is now " + n.getStateName());
        });

        network.train(INPUTS, TARGETS);
        dashboard.printStats();
    }

    private static void decoratorDemo() {
        System.out.println("\n=== e : decorator ===");
        Layer hidden = new HiddenLayer(5, new Sigmoid());
        show(trained(buildNetwork(hidden, new OutputLayer(2, new Sigmoid()))));

        hidden = new ScalingDecorator(new HiddenLayer(5, new Sigmoid()), 2);
        show(trained(buildNetwork(hidden, new OutputLayer(2, new Sigmoid()))));

        hidden = new ClippingDecorator(new ScalingDecorator(new HiddenLayer(5, new Sigmoid()), 2), 0, 1);
        show(trained(buildNetwork(hidden, new OutputLayer(2, new Sigmoid()))));

        hidden = new ClippingDecorator(new ScalingDecorator(new HiddenLayer(5, new Sigmoid()), 2), 0, 1);
        Layer output = new ClippingDecorator(new OutputLayer(2, new Sigmoid()), 0.1, 0.9);
        show(trained(buildNetwork(hidden, output)));
    }

    private static NeuralNetwork buildNetwork() {
        return buildNetwork(new HiddenLayer(5, new Sigmoid()), new OutputLayer(2, new Sigmoid()));
    }

    private static NeuralNetwork buildNetwork(Layer hidden, Layer output) {
        return new NeuralNetwork(42)
                .addLayer(new InputLayer(3))
                .addLayer(hidden)
                .addLayer(output);
    }

    private static NeuralNetwork trained(NeuralNetwork network) {
        network.train(INPUTS, TARGETS);
        return network;
    }

    private static NeuralNetwork trainedNetwork() {
        return trained(buildNetwork());
    }

    private static void show(NeuralNetwork network) {
        double[] y = network.predict(X);
        System.out.printf("%-100s y = %s, sum = %.4f%n", network, Arrays.toString(y), Arrays.stream(y).sum());
    }
}
