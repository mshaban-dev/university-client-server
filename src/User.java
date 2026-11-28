import java.io.Serializable;

// Shared base for anyone the system knows about.
public abstract class User implements Serializable {
    private static final long serialVersionUID = 1L;

    protected final String id;
    protected final String name;

    public User(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() { return id; }
    public String getName() { return name; }

    public abstract String getRole();
}
