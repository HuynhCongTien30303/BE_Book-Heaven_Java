package doancuoiki.db_cnpm.QuanLyNhaSach.domain.type;

public enum PromotionType {
    VALUE("value"), PERCENT("percent");

    private final String value;

    PromotionType(String value) {
        this.value = value;
    }

    public String value() {
        return this.value;
    }

    public static PromotionType fromValue(String value) {
        for (PromotionType e : PromotionType.values()) {
            if (e.value.equalsIgnoreCase(value)) {
                return e;
            }
        }
        return null;
    }
}
