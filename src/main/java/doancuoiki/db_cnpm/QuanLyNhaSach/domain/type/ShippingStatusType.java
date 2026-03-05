package doancuoiki.db_cnpm.QuanLyNhaSach.domain.type;

public enum ShippingStatusType {
    WAIT_CONFIRM("wait_confirm"),RETURN("returned"), COMPLETE("completed"), SHIPPING("shipping"), PROCESSING("processing"), CANCEL("canceled"), PAYMENTED("payment_completed");

    private final String value;

    ShippingStatusType(String value) {
        this.value = value;
    }

    public String value() {
        return this.value;
    }

    public static ShippingStatusType fromValue(String value) {
        for (ShippingStatusType e : ShippingStatusType.values()) {
            if (e.value.equalsIgnoreCase(value)) {
                return e;
            }
        }
        return null;
    }
}
