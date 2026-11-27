package nazih.youssef.decorator;

import java.util.Objects;

import nazih.youssef.model.Layer;

public abstract class LayerDecorator extends Layer {
    protected final Layer layer;

    protected LayerDecorator(Layer layer) {
        super(Objects.requireNonNull(layer));
        this.layer = layer;
    }

    @Override
    public abstract void propagate();

    @Override
    public String getType() {
        return layer.getType();
    }

    @Override
    public Layer getBase() {
        return layer.getBase();
    }
}
