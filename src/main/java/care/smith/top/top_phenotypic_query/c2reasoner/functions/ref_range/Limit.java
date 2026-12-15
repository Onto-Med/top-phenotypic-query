package care.smith.top.top_phenotypic_query.c2reasoner.functions.ref_range;

public enum Limit {
  LOWER("refLowerLimit"),
  UPPER("refUpperLimit"),
  BOTH("refBothLimits");

  private final String value;

  Limit(String value) {
    this.value = value;
  }

  public String getValue() {
    return value;
  }

  public static Limit fromValue(String value) {
    for (Limit l : Limit.values()) if (l.value.equals(value)) return l;
    throw new IllegalArgumentException("Unexpected value '" + value + "'");
  }
}
