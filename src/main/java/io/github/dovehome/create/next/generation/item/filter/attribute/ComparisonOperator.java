package io.github.dovehome.create.next.generation.item.filter.attribute;

public enum ComparisonOperator {
    AT_LEAST("at_least", ">="),
    EXACTLY("exactly", "="),
    AT_MOST("at_most", "<=");

    private final String serializedName;
    private final String symbol;

    ComparisonOperator(String serializedName, String symbol) {
        this.serializedName = serializedName;
        this.symbol = symbol;
    }

    public boolean test(int actual, int expected) {
        return switch (this) {
            case AT_LEAST -> actual >= expected;
            case EXACTLY -> actual == expected;
            case AT_MOST -> actual <= expected;
        };
    }

    public String getSerializedName() {
        return serializedName;
    }

    public String getSymbol() {
        return symbol;
    }

    public static ComparisonOperator bySerializedName(String value) {
        for (ComparisonOperator operator : values()) {
            if (operator.serializedName.equals(value)) {
                return operator;
            }
        }
        return EXACTLY;
    }
}