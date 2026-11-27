package nazih.youssef.observer;

@FunctionalInterface
public interface Observer {
    void update(Observable source);
}
