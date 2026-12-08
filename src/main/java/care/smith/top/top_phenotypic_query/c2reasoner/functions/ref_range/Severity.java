package care.smith.top.top_phenotypic_query.c2reasoner.functions.ref_range;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import care.smith.top.model.Expression;
import care.smith.top.model.Phenotype;
import care.smith.top.model.Value;
import care.smith.top.top_phenotypic_query.util.Expressions;
import care.smith.top.top_phenotypic_query.util.Values;
import care.smith.top.top_phenotypic_query.util.builder.Exp;
import org.apache.commons.lang3.ObjectUtils;

/**
 * The function <b>Severity</b> determines the maximum severity level of phenotype values (1st
 * argument) that fall outside the reference range. The 2nd argument specifies whether only the
 * lower limit (refLowerLimit) or only the upper limit (refUpperLimit) is evaluated (refBothLimits
 * is not allowed). One or more threshold values (3rd argument onwards) define increasing severity
 * levels. Reference range boundaries and threshold values are inclusive for the lower severity
 * level.
 *
 * <table class="striped"><caption>Return values:</caption>
 * <tr>
 *   <th><b>Return value</b></th>
 *   <th><b>Description</b></th>
 * </tr>
 * <tr>
 *   <td><b>0</b></td>
 *   <td>All values fall within the reference range</td>
 * </tr>
 * <tr>
 *   <td><b>1 .. n+1</b></td>
 *   <td>Highest severity level reached across all values outside the reference range (based on the n specified thresholds)</td>
 * </tr>
 * <tr>
 *   <td><b>-1</b></td>
 *   <td>No values available</td>
 * </tr>
 * <tr>
 *   <td><b>-2</b></td>
 *   <td>Undecidable due to at least one missing reference range</td>
 * </tr>
 * <tr>
 *   <td><b>-3</b></td>
 *   <td>Undecidable due to at least one failed unit conversion</td>
 * </tr>
 * </table>
 *
 * <table class="striped"><caption>Arguments:</caption>
 * <tr>
 *   <th><b>Arguments</b></th>
 *   <th><b>Argument data types</b></th>
 *   <th><b>Return data type</b></th>
 *   <th><b>Example</b></th>
 * </tr>
 * <tr>
 *   <td>
 *     &lt;phe&gt;<br>
 *     &lt;limit&gt;<br>
 *     &lt;threshold1&gt;<br>
 *     [&lt;threshold2&gt; ...]
 *   </td>
 *   <td>
 *     phenotype class<br>
 *     string (refLowerLimit)<br>
 *     number<br>
 *     [number ...]
 *   </td>
 *   <td>number</td>
 *   <td>
 *     <i>Severity</i>(Haemoglobin, refLowerLimit, 10, 8)<br>
 *     Returns '0' if all Haemoglobin values are within the lower reference limit; otherwise, based
 *     on the lowest out-of-range Haemoglobin value, returns '1' if it is &ge; 10, '2' if it is
 *     &lt; 10 and &ge; 8, and '3' if it is &lt; 8.
 *   </td>
 * </tr>
 * <tr>
 *   <td>
 *     &lt;phe&gt;<br>
 *     &lt;limit&gt;<br>
 *     &lt;threshold1&gt;<br>
 *     [&lt;threshold2&gt; ...]
 *   </td>
 *   <td>
 *     phenotype class<br>
 *     string (refUpperLimit)<br>
 *     number<br>
 *     [number ...]
 *   </td>
 *   <td>number</td>
 *   <td>
 *     <i>Severity</i>(Haemoglobin, refUpperLimit, 18, 20)<br>
 *     Returns '0' if all Haemoglobin values are within the upper reference limit; otherwise, based
 *     on the highest out-of-range Haemoglobin value, returns '1' if it is &le; 18, '2' if it is
 *     &gt; 18 and &le; 20, and '3' if it is &gt; 20.
 *   </td>
 * </tr>
 * </table>
 *
 * @author TOP group
 */
public class Severity extends RefRangeFunction {

  private static final Severity INSTANCE = new Severity();

  private Severity() {
    super("severity", 3);
  }

  public static Severity get() {
    return INSTANCE;
  }

  public static Expression of(List<Expression> args) {
    return Exp.function(get().getClass().getSimpleName(), args);
  }

  public static Expression of(Expression... args) {
    return of(List.of(args));
  }

  public static Expression of(Phenotype phe, Limit limit, Number... limits) {
    // Evaluating both reference limits simultaneously is not meaningful for directional severity
    if (limit == Limit.BOTH)
      throw new IllegalArgumentException(
          "Limit must be '" + Limit.LOWER.getValue() + "' or '" + Limit.UPPER.getValue() + "'");
    List<Expression> args = new ArrayList<>();
    args.add(Exp.of(phe));
    args.add(Exp.ofConstant(limit.getValue()));
    for (Number l : limits) args.add(Exp.of(l));
    return of(args);
  }

  @Override
  protected Expression calculate(List<Value> vals, List<Expression> args) {
    // Ensure that only a single direction (lower or upper limit) is specified
    Limit limType = getLimit(args);
    if (limType == Limit.BOTH)
      throw new IllegalArgumentException(
          "Limit must be '" + Limit.LOWER.getValue() + "' or '" + Limit.UPPER.getValue() + "'");

    // Sort thresholds from mildest to most severe so checkSeverity can iterate backwards:
    // ascending for upper limits (e.g., 18, 20) and descending for lower limits (e.g., 10, 8)
    List<BigDecimal> limits = new ArrayList<>();
    for (int i = 2; i < args.size(); i++) limits.add(Expressions.getNumberValue(args.get(i)));
    limits.sort(limType == Limit.UPPER ? null : Collections.reverseOrder());

    return Exp.of(evaluate(vals, limType, limits));
  }

  static int evaluate(List<Value> vals, Limit limType, List<BigDecimal> limits) {
    // Tracks the most extreme normalised value among observations that cannot be verified
    // (either due to a missing reference range or a failed unit conversion)
    BigDecimal invalidExtremeVal = null;

    // Tracks the highest confirmed severity level across all verifiable observations (0 = normal)
    int maxSeverity = 0;

    int validValues = 0;
    boolean hasMissingRef = false;

    for (Value v : vals) {
      // analysisVal is already normalised to the phenotype's target unit for threshold comparison;
      // origVal is kept in its original unit for exact comparison against the observation's ref
      // range
      BigDecimal analysisVal = Values.getNumberValue(v);
      BigDecimal origVal = Values.getFieldNumberValue(v, "origVal");
      if (analysisVal == null || origVal == null) continue;
      validValues++;

      BigDecimal refLowVal = Values.getFieldNumberValue(v, "refLowVal");
      BigDecimal refHighVal = Values.getFieldNumberValue(v, "refHighVal");

      // Check whether the required reference limit exists for the chosen direction
      boolean refExists =
          (limType == Limit.LOWER && refLowVal != null)
              || (limType == Limit.UPPER && refHighVal != null);

      if (!refExists) {
        hasMissingRef = true;
        invalidExtremeVal = updateExtreme(invalidExtremeVal, analysisVal, limType);
        continue;
      }

      String origUnit = Values.getFieldStringValue(v, "origUnit");
      String refLowUnit = Values.getFieldStringValue(v, "refLowUnit");
      String refHighUnit = Values.getFieldStringValue(v, "refHighUnit");

      // Evaluate the observation against its own reference range (inclusive boundaries)
      RefRange.Result res =
          RefRange.check(
              origVal, origUnit, refLowVal, refLowUnit, refHighVal, refHighUnit, limType);

      if (res == RefRange.Result.NOT_IN_RANGE) {
        // Only out-of-range values can elevate the severity above 0
        int severity = checkSeverity(analysisVal, limType, limits);
        if (severity > maxSeverity) maxSeverity = severity;
      } else if (res == RefRange.Result.CONVERSION_NOT_POSSIBLE) {
        // Unit conversion failed; record this value as potentially problematic
        invalidExtremeVal = updateExtreme(invalidExtremeVal, analysisVal, limType);
      }
      // Note: If res == RefRange.Result.IN_RANGE, the observation contributes severity 0 (normal)
    }

    // No usable phenotype values were present at all
    if (validValues == 0) return -1;

    // If at least one observation could not be checked against its reference range, verify whether
    // its worst-case severity (assuming it were out of range) could exceed the confirmed
    // maxSeverity.
    // If not, the confirmed maxSeverity is already final; otherwise, the result is undecidable.
    if (invalidExtremeVal != null
        && checkSeverity(invalidExtremeVal, limType, limits) > maxSeverity)
      return hasMissingRef ? -2 : -3;

    return maxSeverity;
  }

  /**
   * Updates the most extreme candidate value in the direction of higher severity (maximum for upper
   * limits, minimum for lower limits).
   */
  private static BigDecimal updateExtreme(BigDecimal current, BigDecimal candidate, Limit limType) {
    return (limType == Limit.UPPER)
        ? ObjectUtils.max(current, candidate)
        : ObjectUtils.min(current, candidate);
  }

  /**
   * Determines the severity grade (1 .. limits.size() + 1) for a value already known (or assumed)
   * to be outside the reference range. Thresholds are inclusive for the milder severity grade.
   */
  private static int checkSeverity(BigDecimal analysisVal, Limit limType, List<BigDecimal> limits) {
    for (int i = limits.size() - 1; i >= 0; i--) {
      if ((limType == Limit.UPPER && analysisVal.compareTo(limits.get(i)) > 0)
          || (limType == Limit.LOWER && analysisVal.compareTo(limits.get(i)) < 0)) {
        return i + 2;
      }
    }
    return 1;
  }
}
