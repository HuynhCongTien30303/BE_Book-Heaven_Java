package doancuoiki.db_cnpm.QuanLyNhaSach.domain.type;

public enum ValueType {
    VALUE("value"), PERCENT("percent");

    private final String value;

    ValueType(String value) {
        this.value = value;
    }

    public String value() {
        return this.value;
    }

    public static ValueType fromValue(String value) {
        for (ValueType e : ValueType.values()) {
            if (e.value.equalsIgnoreCase(value)) {
                return e;
            }
        }
        return null;
    }
}
