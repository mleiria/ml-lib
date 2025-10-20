package pt.mleiria.dto;

import java.util.function.BiConsumer;
import java.util.function.Supplier;

public class GenericBuilder<T> {

    private final Supplier<T> supplier;

    private GenericBuilder(Supplier<T> supplier) {
        this.supplier = supplier;
    }

    public static <T> GenericBuilder<T> of(Supplier<T> supplier) {
        return new GenericBuilder<>(supplier);
    }

    public <P> GenericBuilder<T> with(BiConsumer<T, P> consumer, P value) {
        return new GenericBuilder<>(() -> {
            T t = supplier.get();
            consumer.accept(t, value);
            return t;
        });
    }

    public T build() {
        return supplier.get();
    }
}
