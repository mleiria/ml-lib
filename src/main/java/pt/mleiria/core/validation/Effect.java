package pt.mleiria.core.validation;

/**
 * Could use instead the Consumer<T> interface
 * @param <T>
 */
public interface Effect<T> {

    void apply(T t);
}
