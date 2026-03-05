package doancuoiki.db_cnpm.QuanLyNhaSach.domain.type;

public enum BussinessValue {
    NO("0"), YES("1");

    private final String value;

    BussinessValue(String value) {
        this.value = value;
    }

    public String value() {
        return this.value;
    }

    public static BussinessValue fromValue(String value) {
        for (BussinessValue e : BussinessValue.values()) {
            if (e.value.equalsIgnoreCase(value)) {
                return e;
            }
        }
        return null;
    }
}
