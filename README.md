# Réseau de neurones : Design Patterns et AOP

Modélisation orientée objet d'un réseau de neurones en Java 23, avec les design patterns demandés (Strategy, Adapter, State, Observer, Decorator), deux aspects AspectJ (journalisation et sécurité) et deux améliorations (Builder et Factory).

## Lancer le projet

```bash
mvn compile exec:exec
```

Les aspects sont tissés à la compilation par le plugin AspectJ (version 1.9.25.1). `exec:exec` lance un JVM séparé avec `-Djava.util.logging.config.file=logging.properties`.

## Structure

| Package | Contenu |
| --- | --- |
| `model` | `NeuralNetwork`, `Layer` (+ `InputLayer`, `HiddenLayer`, `OutputLayer`), `Neuron`, `Connection`, les états |
| `activation` | `ActivationFunction` et ses implémentations, `ActivationFactory` |
| `activation.legacy` | l'ancienne interface et ses adaptateurs |
| `observer` | `Observable`, `Observer`, `Dashboard` |
| `decorator` | `LayerDecorator`, `ScalingDecorator`, `ClippingDecorator` |
| `aspect` | `LoggingAspect`, `AuthorizationAspect` |
| `security` | `SecuredByAspect`, `SecurityContext` |

## Diagramme de classes

![Diagramme de classes](diagram.png)

- `NeuralNetwork` compose au moins 2 `Layer`. `Layer` compose des `Neuron` et se spécialise en `InputLayer`, `HiddenLayer` et `OutputLayer`.
- Chaque `Neuron` a un biais, une `ActivationFunction` et des `Connection` entrantes et sortantes. Une `Connection` relie un neurone source à un neurone destination avec un poids entre 0 et 1.
- `ActivationFunction` (<<Strategy>>) est réalisée par `Identity`, `Sigmoid`, `Tanh`, `ReLU`, `SoftMax` et par les deux adaptateurs de `LegacyActivation` (<<Adaptee>>).
- `NeuralNetwork` référence son `NetworkState` (<<State>>) et implémente `Observable`. `Dashboard` implémente `Observer`.
- `LayerDecorator` (<<Decorator>>) hérite de `Layer` et enveloppe un `Layer`.
- `LoggingAspect` et `AuthorizationAspect` sont tissés dans `NeuralNetwork`. `AuthorizationAspect` utilise `SecuredByAspect` et `SecurityContext` (<<Singleton>>).
- `NetworkBuilder` (<<Builder>>) et `ActivationFactory` (<<Factory>>) sont les améliorations.

## Le modèle

Un neurone calcule `S = Σ XiWi + b` puis applique sa fonction d'activation :

```java
public double weightedSum() {
    double sum = bias;
    for (Connection c : incoming)
        sum += c.getSource().getOutput() * c.getWeight();
    return sum;
}
```

Le poids d'une connexion est contrôlé :

```java
public void setWeight(double weight) {
    if (weight < 0 || weight > 1)
        throw new IllegalArgumentException("weight must be between 0 and 1, got " + weight);
    this.weight = weight;
}
```

Chaque couche ajoutée est entièrement connectée à la précédente. Le réseau de la figure 11.1 (3-5-2) :

```java
NeuralNetwork network = new NeuralNetwork(42)
        .addLayer(new InputLayer(3))
        .addLayer(new HiddenLayer(5, new Sigmoid()))
        .addLayer(new OutputLayer(2, new Sigmoid()));
```

## a. Strategy : les fonctions d'activation

Chaque fonction est encapsulée derrière la même interface. La version vectorielle permet à `SoftMax` de travailler sur toute la couche.

```java
public interface ActivationFunction {
    double apply(double x);

    default double[] apply(double[] xs) {
        return Arrays.stream(xs).map(this::apply).toArray();
    }

    String name();
}
```

Chaque neurone garde sa propre fonction, interchangeable à l'exécution, pour une couche entière ou un seul neurone :

```java
output.setActivation(new SoftMax());
hidden.setActivation(new Tanh());
hidden.getNeurons().getFirst().setActivation(new ReLU());
```

## b. Adapter : l'ancienne fonction d'activation

L'ancienne interface a d'autres noms de méthodes et travaille en `float` :

```java
public interface LegacyActivation {
    float compute(float input);
    String getLabel();
}
```

Adaptateur objet (il contient l'ancienne fonction) :

```java
public class LegacyActivationAdapter implements ActivationFunction {
    private final LegacyActivation legacy;

    @Override
    public double apply(double x) {
        return legacy.compute((float) x);
    }
}
```

Adaptateur de classe (il hérite de l'ancienne fonction) :

```java
public class LegacyStepAdapter extends LegacyStep implements ActivationFunction {
    @Override
    public double apply(double x) {
        return super.compute((float) x);
    }
}
```

## c. State : Construction, Training, Trained

Par défaut, un état refuse tout. Chaque état ne redéfinit que ce qu'il autorise.

```java
public interface NetworkState {
    default void train(NeuralNetwork network, double[][] inputs, double[][] targets) {
        throw new IllegalStateException("cannot train while in state " + name());
    }

    default double[] predict(NeuralNetwork network, double[] input) {
        throw new IllegalStateException("cannot predict while in state " + name() + ", the network must be trained first");
    }

    String name();
}
```

```java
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
}
```

`TrainedState` est le seul état qui autorise `predict`. Les états sont dans le même package que `NeuralNetwork`, ce qui permet de garder `forward`, `runTraining` et `setState` en visibilité package : on ne peut pas contourner `predict`.

L'énoncé parle d'un passage vers l'état « exécution » avec `fit`. Ici `fit` fait la même chose que `train`.

## d. Observer : le tableau de bord

`NeuralNetwork` implémente `Observable` et notifie ses observateurs à chaque changement d'état (variante pull : l'observateur reçoit la source).

```java
void setState(NetworkState state) {
    this.state = state;
    notifyObservers();
}

@Override
public void notifyObservers() {
    for (Observer observer : observers)
        observer.update(this);
}
```

```java
public class Dashboard implements Observer {
    @Override
    public void update(Observable source) {
        if (source instanceof NeuralNetwork neuralNetwork) {
            network = neuralNetwork;
            history.add(network.getStateName());
            System.out.println("[dashboard] new state : " + network.getStateName());
        }
    }
}
```

## e. Decorator : des fonctionnalités en plus sur une couche

Le décorateur hérite de `Layer` et enveloppe un `Layer`. Il partage les neurones de la couche enveloppée, et `getBase()` permet au réseau de retrouver la vraie couche (entrée ou sortie).

```java
public abstract class LayerDecorator extends Layer {
    protected final Layer layer;

    protected LayerDecorator(Layer layer) {
        super(Objects.requireNonNull(layer));
        this.layer = layer;
    }
}
```

```java
public class ScalingDecorator extends LayerDecorator {
    @Override
    public void propagate() {
        layer.propagate();
        for (Neuron neuron : neurons)
            neuron.setOutput(neuron.getOutput() * factor);
    }
}
```

Les décorateurs se combinent :

```java
Layer hidden = new ClippingDecorator(new ScalingDecorator(new HiddenLayer(5, new Sigmoid()), 2), 0, 1);
```

## f. Aspect de journalisation

Toutes les méthodes sont journalisées. Les appels d'entrée (ceux venant de `Main`) sont en `INFO`, les appels imbriqués en `FINE`, pour éviter des millions de lignes pendant l'entraînement.

```java
@Pointcut("execution(* nazih.youssef..*(..)) && !within(nazih.youssef.aspect..*) && !within(nazih.youssef.security..*) && !cflow(execution(String *.toString()))")
public void allMethods() {
}

@Around("allMethods() && !cflowbelow(applicationMethods())")
public Object traceEntry(ProceedingJoinPoint point) throws Throwable {
    return trace(point, Level.INFO);
}

@Around("allMethods() && cflowbelow(applicationMethods())")
public Object traceNested(ProceedingJoinPoint point) throws Throwable {
    return trace(point, Level.FINE);
}
```

Pour voir aussi les appels imbriqués, mettre `nazih.youssef.aspect.LoggingAspect.level=FINE` dans `logging.properties` (à réserver à de petits essais). Le package `security` n'est pas journalisé pour ne jamais écrire de mot de passe.

## g. Aspect de sécurité

Les méthodes sensibles portent les rôles autorisés :

```java
@SecuredByAspect(roles = "ADMIN")
public void train(double[][] inputs, double[][] targets) { ... }

@SecuredByAspect(roles = {"USER", "ADMIN"})
public double[] predict(double[] input) { ... }
```

```java
@Aspect
@DeclarePrecedence("AuthorizationAspect, LoggingAspect")
public class AuthorizationAspect {
    @Around(value = "execution(* *(..)) && @annotation(rule)", argNames = "point,rule")
    public Object authorize(ProceedingJoinPoint point, SecuredByAspect rule) throws Throwable {
        for (String role : rule.roles()) {
            if (security.hasRole(role))
                return point.proceed();
        }
        throw new SecurityException("Access denied: " + point.getSignature().getName());
    }
}
```

`SecurityContext` est un Singleton. Utilisateurs de démonstration : `user` (USER) et `root` (USER, ADMIN), mot de passe `1234`.

## 4. Améliorations : Builder et Factory

Builder imbriqué dans `NeuralNetwork` :

```java
NeuralNetwork network = NeuralNetwork.builder()
        .seed(42)
        .input(3)
        .hidden(5, ActivationFactory.create("tanh"))
        .output(2, ActivationFactory.create("softmax"))
        .observer(dashboard)
        .build();
```

Factory avec un registre préchargé :

```java
private static final Map<String, ActivationFunction> REGISTRY = Map.of(
        "IDENTITY", new Identity(),
        "SIGMOID", new Sigmoid(),
        "TANH", new Tanh(),
        "RELU", new ReLU(),
        "SOFTMAX", new SoftMax(),
        "STEP", new LegacyActivationAdapter(new LegacyStep())
);
```

## Tests et résultats

Strategy (même réseau, même entrée, fonctions changées) :

```
HiddenLayer(5, Sigmoid), OutputLayer(2, Sigmoid)    y = [0.6211, 0.4217], sum = 1.0428
HiddenLayer(5, Sigmoid), OutputLayer(2, SoftMax)    y = [0.6922, 0.3078], sum = 1.0000
HiddenLayer(5, Tanh), OutputLayer(2, SoftMax)       y = [0.7720, 0.2280], sum = 1.0000
HiddenLayer(5, ReLU/Tanh), OutputLayer(2, SoftMax)  y = [0.7784, 0.2216], sum = 1.0000
```

Adapter :

```
HiddenLayer(5, LegacyStep[adapter])        y = [0.9254, 0.0746]
HiddenLayer(5, LegacyStep[class adapter])  y = [0.9254, 0.0746]
```

State :

```
state: Construction
refused: cannot predict while in state Construction, the network must be trained first
state: Trained, loss = 0.3647
refused: cannot train while in state Trained
```

Observer :

```
[dashboard] new state : Training
[dashboard] new state : Trained
[dashboard] transitions : 2 [Training, Trained]
[dashboard] connections : 25
```

Decorator :

```
HiddenLayer(5, Sigmoid) scaled x2.0                        y = [0.7296, 0.3475]
HiddenLayer(5, Sigmoid) scaled x2.0 clipped to [0.0, 1.0]  y = [0.5893, 0.3667]
```

Journalisation :

```
[INFO] Before NeuralNetwork.fit(..) [[[1.0, 0.0, 0.0], [0.0, 0.0, 1.0], ...], [[1.0, 0.0], ...]]
[INFO] After NeuralNetwork.fit(..) (365718 us)
```

Sécurité :

```
root trained the network
user : Access denied: train
anonymous : Access denied: predict
wrong password : Invalid demo credentials
```

Builder et Factory :

```
HiddenLayer(5, Tanh), OutputLayer(2, SoftMax)  y = [0.9607, 0.0393], sum = 1.0000
refused: unknown activation function : gelu
```

## Remarques

- L'énoncé écrit la sigmoïde `1 / (1 - e^-x)`. La formule correcte, utilisée ici, est `1 / (1 + e^-x)`.
- L'entraînement est une recherche aléatoire simple : on modifie un poids ou un biais et on garde la modification si l'erreur baisse. Les poids restent entre 0 et 1.
- Les aspects ne sont tissés que par Maven. Lancer `Main` directement depuis l'IDE avec `javac` n'active pas les aspects.
