package rescue.io;

import java.util.ArrayList;
import java.util.List;

public class LoadResult<T> {
    private final List<T> items = new ArrayList<>();
    private final List<String> errors = new ArrayList<>();

    void addItem(T item) { items.add(item); }
    void addError(String error) { errors.add(error); }

    public List<T> getItems() { return items; }
    public List<String> getErrors() { return errors; }
}
