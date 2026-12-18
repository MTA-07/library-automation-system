import java.util.List;

public interface Repository<T> {
    void add(String id, T item);
    boolean remove(String id);
    T findById(String id);
    List<T> findAll();
    boolean exists(String id);
}
