package doancuoiki.db_cnpm.QuanLyNhaSach.domain.type;

public enum PaymentMethod {
    TRANSFER("transfer"), COD("cod");
    private final String value;

    PaymentMethod(String value) {
        this.value = value;
    }

    public String value() {
        return this.value;
    }

    public static PaymentMethod fromValue(String value) {
        for (PaymentMethod e : PaymentMethod.values()) {
            if (e.value.equalsIgnoreCase(value)) {
                return e;
            }
        }
        return null;
    }
}
