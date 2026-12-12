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
    MISSING_REF,
    CONVERSION_NOT_POSSIBLE
  }

  /**
   * Evaluates whether an observation value falls within the specified reference range limit(s).
   *
   * <p>If the requested boundary is missing on a one-sided reference range, the value can still be
   * proven {@link Result#IN_RANGE} via the opposite boundary:
   *
   * <ul>
   *   <li>For {@link Limit#UPPER} with missing {@code refHighVal}: if {@code origVal <= refLowVal},
   *       it must also be {@code <= refHighVal} (assuming {@code refLowVal <= refHighVal}).
   *   <li>For {@link Limit#LOWER} with missing {@code refLowVal}: if {@code origVal >= refHighVal},
   *       it must also be {@code >= refLowVal}.
   * </ul>
   *
   * Otherwise, {@link Result#MISSING_REF} is returned.
   */
  static Result check(
      BigDecimal origVal,
      String origUnit,
      BigDecimal refLowVal,
      String refLowUnit,
      BigDecimal refHighVal,
      String refHighUnit,
      Limit limit) {
    // Neither lower nor upper reference bound is defined
    if (refLowVal == null && refHighVal == null) return Result.MISSING_REF;

    // Mask out the boundary that is not relevant for the requested evaluation direction
    RefRange range =
        new RefRange(
            origVal,
            origUnit,
            (limit == Limit.UPPER) ? null : refLowVal,
            refLowUnit,
            (limit == Limit.LOWER) ? null : refHighVal,
            refHighUnit);

    // One-sided lower-only range evaluated against UPPER: origVal <= refLowVal implies IN_RANGE
    if (limit == Limit.UPPER && refHighVal == null)
      return range.checkOppositeBound(refLowVal, range.getLowUnit(), cmp -> cmp <= 0);

    // One-sided upper-only range evaluated against LOWER: origVal >= refHighVal implies IN_RANGE
    if (limit == Limit.LOWER && refLowVal == null)
      return range.checkOppositeBound(refHighVal, range.getHighUnit(), cmp -> cmp >= 0);

    return range.inRange();
  }

  /**
   * Converts {@code origVal} into {@code boundUnit} and checks whether it satisfies {@code
   * inRangeCondition} against the opposite reference boundary. Returns {@link Result#MISSING_REF}
   * if the condition does not hold (because the requested boundary is unknown).
   */
  private Result checkOppositeBound(
      BigDecimal boundVal, String boundUnit, IntPredicate inRangeCondition) {
    Optional<BigDecimal> converted = toTargetUnit(origVal, origUnit, boundUnit);
    if (converted.isEmpty()) return Result.CONVERSION_NOT_POSSIBLE;
    return inRangeCondition.test(converted.get().compareTo(boundVal))
        ? Result.IN_RANGE
        : Result.MISSING_REF;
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
