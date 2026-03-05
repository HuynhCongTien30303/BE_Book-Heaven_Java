package doancuoiki.db_cnpm.QuanLyNhaSach.domain.type;

public enum InventoryHistoryType {
    IN("in"), OUT("out");

    private final String value;

    InventoryHistoryType(String value) {
        this.value = value;
    }

    public String value() {
        return this.value;
    }

    public static InventoryHistoryType fromValue(String value) {
        for (InventoryHistoryType e : InventoryHistoryType.values()) {
            if (e.value.equalsIgnoreCase(value)) {
                return e;
            }
        }
        return null;
    }
}
