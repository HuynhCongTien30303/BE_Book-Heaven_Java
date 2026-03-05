package doancuoiki.db_cnpm.QuanLyNhaSach.domain.type;

public enum NotificationType {
    CREATE_ORDER("create:order"), UPDATE_ORDER("update:order"), CANCEL_ORDER("cancel:order"),;

    private final String value;

    NotificationType(String value) {
        this.value = value;
    }

    public String value() {
        return this.value;
    }

    public static NotificationType fromValue(String value) {
        for (NotificationType e : NotificationType.values()) {
            if (e.value.equalsIgnoreCase(value)) {
                return e;
            }
        }
        return null;
    }
}
