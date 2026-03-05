package doancuoiki.db_cnpm.QuanLyNhaSach.domain.type;

public enum ActionType {
    IMPORT("import"), EXPORT("export"), SALE("sale"), RETURN_SALE("return_sale"), RETURN_IMPORT("return_import"), CANCEL_SALE("cancel_sale");

    private final String value;

    ActionType(String value) {
        this.value = value;
    }

    public String value() {
        return this.value;
    }

    public static ActionType fromValue(String value) {
        for (ActionType e : ActionType.values()) {
            if (e.value.equalsIgnoreCase(value)) {
                return e;
            }
        }
        return null;
    }
}
