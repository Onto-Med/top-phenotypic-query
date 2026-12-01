package care.smith.top.top_phenotypic_query.c2reasoner.functions.ref_range;

import module java.base;

import care.smith.top.model.Expression;
import care.smith.top.model.Value;
import care.smith.top.top_phenotypic_query.util.Values;
import care.smith.top.top_phenotypic_query.util.builder.Exp;

record RefRangeStats(
    int validValues, int hits, int misses, int missingRefCount, int failedConvCount) {

  @FunctionalInterface
  interface StopCondition {
    boolean shouldStop(int hits, int misses);
  }

  int unknowns() {
    return missingRefCount + failedConvCount;
  }

  static RefRangeStats evaluate(List<Value> vals, Limit limit) {
    return evaluate(vals, limit, null);
  }

  static RefRangeStats evaluate(List<Value> vals, Limit limit, StopCondition stopCondition) {
    int validValues = 0;
    int hits = 0;
    int misses = 0;
    int missingRefCount = 0;
    int failedConvCount = 0;

    for (Value v : vals) {
      BigDecimal origVal = Values.getFieldNumberValue(v, "origVal");
      if (origVal == null) continue;
      validValues++;

      BigDecimal refLowVal = Values.getFieldNumberValue(v, "refLowVal");
      BigDecimal refHighVal = Values.getFieldNumberValue(v, "refHighVal");

      boolean missingRef =
          switch (limit) {
            case BOTH -> refLowVal == null && refHighVal == null;
            case LOWER -> refLowVal == null;
            case UPPER -> refHighVal == null;
          };

      if (missingRef) {
        missingRefCount++;
        continue;
      }

      String origUnit = Values.getFieldStringValue(v, "origUnit");
      String refLowUnit = Values.getFieldStringValue(v, "refLowUnit");
      String refHighUnit = Values.getFieldStringValue(v, "refHighUnit");

      switch (RefRange.check(
          origVal, origUnit, refLowVal, refLowUnit, refHighVal, refHighUnit, limit)) {
        case IN_RANGE -> hits++;
        case NOT_IN_RANGE -> misses++;
        case CONVERSION_NOT_POSSIBLE -> failedConvCount++;
      }

      if (stopCondition != null && stopCondition.shouldStop(hits, misses)) break;
    }

    return new RefRangeStats(validValues, hits, misses, missingRefCount, failedConvCount);
  }

  static Expression evaluateExtremum(
      List<Value> vals, boolean findMax, boolean checkInRange, Limit limit) {
    BigDecimal extremum = null;
    List<Value> candidates = new ArrayList<>();

    for (Value v : vals) {
      BigDecimal normVal = Values.getNumberValue(v);
      if (normVal == null || Values.getFieldNumberValue(v, "origVal") == null) continue;

      int cmp = (extremum == null) ? 1 : normVal.compareTo(extremum);
      if (extremum == null || (findMax ? cmp > 0 : cmp < 0)) {
        extremum = normVal;
        candidates.clear();
        candidates.add(v);
      } else if (cmp == 0) {
        candidates.add(v);
      }
    }

    if (candidates.isEmpty()) return Exp.of(-1);

    RefRangeStats stats = evaluate(candidates, limit);
    if ((checkInRange ? stats.hits() : stats.misses()) > 0) return Exp.of(1);
    if (stats.missingRefCount() > 0) return Exp.of(-2);
    if (stats.failedConvCount() > 0) return Exp.of(-3);
    return Exp.of(0);
  }
}
