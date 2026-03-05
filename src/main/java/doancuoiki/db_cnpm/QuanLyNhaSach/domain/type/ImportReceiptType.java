package doancuoiki.db_cnpm.QuanLyNhaSach.domain.type;

public enum ImportReceiptType {
    RETURN("return"), IMPORT("import");

    private final String value;

    ImportReceiptType(String value) {
        this.value = value;
    }

    public String value() {
        return this.value;
    }

    public static ImportReceiptType fromValue(String value) {
        for (ImportReceiptType e : ImportReceiptType.values()) {
            if (e.value.equalsIgnoreCase(value)) {
                return e;
            }
        }
        return null;
    }
}
