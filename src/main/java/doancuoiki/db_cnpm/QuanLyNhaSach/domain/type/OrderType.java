package doancuoiki.db_cnpm.QuanLyNhaSach.domain.type;

public enum OrderType {
    RETURN("return"), SALE("sale");

    private final String value;

    OrderType(String value) {
        this.value = value;
    }

    public String value() {
        return this.value;
    }

    public static OrderType fromValue(String value) {
        for (OrderType e : OrderType.values()) {
            if (e.value.equalsIgnoreCase(value)) {
                return e;
            }
        }
        return null;
    }
}
