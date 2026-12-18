import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class InMemoryRepository<T> implements Repository<T> {
    private final Map<String, T> storage = new LinkedHashMap<>();

    @Override
    public void add(String id, T item) {
        storage.put(id, item);
    }

    @Override
    public boolean remove(String id) {
        return storage.remove(id) != null;
    }

    @Override
    public T findById(String id) {
        return storage.get(id);
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public boolean exists(String id) {
        return storage.containsKey(id);
    }
}