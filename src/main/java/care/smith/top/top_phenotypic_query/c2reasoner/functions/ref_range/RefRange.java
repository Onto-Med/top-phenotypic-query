package care.smith.top.top_phenotypic_query.c2reasoner.functions.ref_range;

import module java.base;

import care.smith.top.top_phenotypic_query.ucum.UnitConverter;

record RefRange(
    BigDecimal origVal,
    String origUnit,
    BigDecimal refLowVal,
    String refLowUnit,
    BigDecimal refHighVal,
    String refHighUnit) {

  enum Result {
    IN_RANGE,
    NOT_IN_RANGE,
    CONVERSION_NOT_POSSIBLE
  }

  static Result check(
      BigDecimal origVal,
      String origUnit,
      BigDecimal refLowVal,
      String refLowUnit,
      BigDecimal refHighVal,
      String refHighUnit,
      Limit limit) {
    BigDecimal effectiveLow = (limit == Limit.UPPER) ? null : refLowVal;
    BigDecimal effectiveHigh = (limit == Limit.LOWER) ? null : refHighVal;
    return new RefRange(origVal, origUnit, effectiveLow, refLowUnit, effectiveHigh, refHighUnit)
        .inRange();
  }

  private String getLowUnit() {
    return (refLowUnit != null) ? refLowUnit : refHighUnit;
  }

  private String getHighUnit() {
    return (refHighUnit != null) ? refHighUnit : refLowUnit;
  }

  private Result inRange() {
    String lowUnit = getLowUnit();
    String highUnit = getHighUnit();
    Optional<BigDecimal> valInLowUnit = null;

    if (refLowVal != null) {
      valInLowUnit = toTargetUnit(origVal, origUnit, lowUnit);
      if (valInLowUnit.isEmpty()) return Result.CONVERSION_NOT_POSSIBLE;
      if (valInLowUnit.get().compareTo(refLowVal) < 0) return Result.NOT_IN_RANGE;
    }

    if (refHighVal != null) {
      Optional<BigDecimal> valInHighUnit =
          (valInLowUnit != null && UnitConverter.equals(lowUnit, highUnit))
              ? valInLowUnit
              : toTargetUnit(origVal, origUnit, highUnit);
      if (valInHighUnit.isEmpty()) return Result.CONVERSION_NOT_POSSIBLE;
      if (valInHighUnit.get().compareTo(refHighVal) > 0) return Result.NOT_IN_RANGE;
    }

    return Result.IN_RANGE;
  }

  private static Optional<BigDecimal> toTargetUnit(
      BigDecimal value, String sourceUnit, String targetUnit) {
    if (sourceUnit == null || targetUnit == null || UnitConverter.equals(sourceUnit, targetUnit))
      return Optional.of(value);
    return UnitConverter.get().convert(value, sourceUnit, targetUnit);
  }
}
