package by.ipprpo.library.model;

public class Reader {
    private final String id;
    private final String name;

    public Reader(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() { return id; }
    public String getName() { return name; }
}
