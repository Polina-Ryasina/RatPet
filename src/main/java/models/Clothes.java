package models;

public enum Clothes {

    NONE(" "),
    SKIRT("skirt"),
    TSHIRT("tshirt"),
    SOCK("sock"),
    HAT("hat");

    private final String value;

    Clothes(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static Clothes fromValue(String value) {
        for (Clothes clothes : values()) {
            if (clothes.value.equals(value)) {
                return clothes;
            }
        }
        return NONE;
    }

}
