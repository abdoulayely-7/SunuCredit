package valueObject;

import java.util.Objects;

public final class DocumentGarantie {
    private final String type;

    public DocumentGarantie(String type) {
        Objects.requireNonNull(type, "Type de garantie obligatoire");
        String t = type.trim();
        if (t.isEmpty())
            throw new IllegalArgumentException("Type de garantie vide");
        this.type = t;
    }

    public String getType() {
        return type;
    }

    @Override
    public String toString() {
        return type;
    }
}
