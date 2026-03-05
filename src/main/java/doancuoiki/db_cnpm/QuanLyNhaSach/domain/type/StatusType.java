package doancuoiki.db_cnpm.QuanLyNhaSach.domain.type;

public enum StatusType {
    WAIT_CONFIRM("wait_confirm"),RETURN("returned"), COMPLETE("completed"), PROCESSING("processing"), CANCEL("cancelled");

    private final String value;

    StatusType(String value) {
        this.value = value;
    }

    public String value() {
        return this.value;
    }

    public static StatusType fromValue(String value) {
        for (StatusType e : StatusType.values()) {
            if (e.value.equalsIgnoreCase(value)) {
                return e;
            }
        }
        return null;
    }
}
