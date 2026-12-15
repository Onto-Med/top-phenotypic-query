package care.smith.top.top_phenotypic_query.c2reasoner.functions.ref_range;

import module java.base;

import care.smith.top.model.Expression;
import care.smith.top.model.Phenotype;
import care.smith.top.model.Value;
import care.smith.top.top_phenotypic_query.util.Expressions;
import care.smith.top.top_phenotypic_query.util.Values;
import care.smith.top.top_phenotypic_query.util.builder.Exp;
import org.apache.commons.lang3.ObjectUtils;

/**
 * The function <b>Severities</b> determines all distinct severity levels of phenotype values (1st
 * argument) across all observations. The 2nd argument specifies whether only the lower limit
 * (refLowerLimit) or only the upper limit (refUpperLimit) is evaluated (refBothLimits is not
 * allowed). One or more threshold values (3rd argument onwards) define increasing severity levels.
 * Reference range boundaries and threshold values are inclusive for the lower severity level.
 *
 * <table class="striped"><caption>Return values:</caption>
 * <tr>
 *   <th><b>Return value</b></th>
 *   <th><b>Description</b></th>
 * </tr>
 * <tr>
 *   <td><b>0</b></td>
 *   <td>At least one value falls within the reference range</td>
 * </tr>
 * <tr>
 *   <td><b>1 .. n+1</b></td>
 *   <td>Distinct severity levels reached across all values outside the reference range (based on the n specified thresholds)</td>
 * </tr>
 * <tr>
 *   <td><b>-1</b></td>
 *   <td>No values available (returned as a single-element list)</td>
 * </tr>
 * <tr>
 *   <td><b>-2</b></td>
 *   <td>At least one observation has a missing reference range</td>
 * </tr>
 * <tr>
 *   <td><b>-3</b></td>
 *   <td>At least one observation failed unit conversion</td>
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
 *   <td>list of numbers</td>
 *   <td>
 *     <i>Severities</i>(Haemoglobin, refLowerLimit, 10, 8)<br>
 *     Returns all distinct severity levels found across all Haemoglobin values: '0' for values
 *     within the lower reference limit, '1' for out-of-range values &ge; 10, '2' for values &lt; 10
 *     and &ge; 8, '3' for values &lt; 8, '-2' if a reference limit is missing, and '-3' if unit
 *     conversion fails (or only '-1' if no values are available).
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
 *   <td>list of numbers</td>
 *   <td>
 *     <i>Severities</i>(Haemoglobin, refUpperLimit, 18, 20)<br>
 *     Returns all distinct severity levels found across all Haemoglobin values: '0' for values
 *     within the upper reference limit, '1' for out-of-range values &le; 18, '2' for values &gt; 18
 *     and &le; 20, '3' for values &gt; 20, '-2' if a reference limit is missing, and '-3' if unit
 *     conversion fails (or only '-1' if no values are available).
 *   </td>
 * </tr>
 * </table>
 *
 * @author TOP group
 */
public class Severities extends RefRangeFunction {

  private static final Severities INSTANCE = new Severities();

  /**
   * Holds all distinct severity levels (including error codes -1, -2, -3) alongside the most
   * extreme normalised values tracked separately for unverified observations:
   *
   * <ul>
   *   <li>{@code missingRefExtremeVal}: most extreme value among observations lacking a required
   *       reference range ({@code -2}).
   *   <li>{@code failedConvExtremeVal}: most extreme value among observations whose unit conversion
   *       failed ({@code -3}).
   * </ul>
   *
   * Separating these two extremes allows {@link Severity} to determine the exact cause if an
   * unverified observation could potentially exceed the highest confirmed severity level.
   */
  protected record EvaluationResult(
      Set<Integer> severities, BigDecimal missingRefExtremeVal, BigDecimal failedConvExtremeVal) {}

  private Severities() {
    super("severities", 3);
  }

  protected Severities(String name, int minArgs) {
    super(name, minArgs);
  }

  public static Severities get() {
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
    Limit limType = getLimit(args);
    List<BigDecimal> limits = getSortedLimits(args, limType);
    return Exp.of(evaluateAll(vals, limType, limits).severities().toArray(Number[]::new));
  }

  /**
   * Evaluates all phenotype values against their respective reference ranges and collects all
   * distinct severity levels as well as error codes (-1, -2, -3). Also tracks the most extreme
   * unverified values separately for missing reference ranges and failed unit conversions so
   * subclasses like {@link Severity} can resolve ambiguity accurately.
   */
  protected static EvaluationResult evaluateAll(
      List<Value> vals, Limit limType, List<BigDecimal> limits) {
    Set<Integer> severities = new HashSet<>();

    // Track the most extreme normalised value per error category independently:
    // - missingRefExtremeVal for observations with a missing reference range (-2)
    // - failedConvExtremeVal for observations with a failed unit conversion (-3)
    BigDecimal missingRefExtremeVal = null;
    BigDecimal failedConvExtremeVal = null;
    int validValues = 0;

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
      String origUnit = Values.getFieldStringValue(v, "origUnit");
      String refLowUnit = Values.getFieldStringValue(v, "refLowUnit");
      String refHighUnit = Values.getFieldStringValue(v, "refHighUnit");

      // Evaluate the observation against its own reference range (including one-sided inference)
      RefRange.Result res =
          RefRange.check(
              origVal, origUnit, refLowVal, refLowUnit, refHighVal, refHighUnit, limType);

      if (res == RefRange.Result.IN_RANGE) {
        severities.add(0);
      } else if (res == RefRange.Result.NOT_IN_RANGE) {
        severities.add(checkSeverity(analysisVal, limType, limits));
      } else if (res == RefRange.Result.MISSING_REF) {
        // Required reference bound is missing and could not be inferred from the opposite bound
        severities.add(-2);
        missingRefExtremeVal = updateExtreme(missingRefExtremeVal, analysisVal, limType);
      } else if (res == RefRange.Result.CONVERSION_NOT_POSSIBLE) {
        // Unit conversion between measurement value and reference range failed
        severities.add(-3);
        failedConvExtremeVal = updateExtreme(failedConvExtremeVal, analysisVal, limType);
      }
    }

    // No usable phenotype values were present at all
    if (validValues == 0) return new EvaluationResult(Set.of(-1), null, null);

    return new EvaluationResult(severities, missingRefExtremeVal, failedConvExtremeVal);
  }

  /**
   * Validates that only a single direction (lower or upper limit) is specified and sorts thresholds
   * from mildest to most severe: ascending for upper limits (e.g., 18, 20) and descending for lower
   * limits (e.g., 10, 8).
   */
  protected static List<BigDecimal> getSortedLimits(List<Expression> args, Limit limType) {
    if (limType == Limit.BOTH)
      throw new IllegalArgumentException(
          "Limit must be '" + Limit.LOWER.getValue() + "' or '" + Limit.UPPER.getValue() + "'");

    List<BigDecimal> limits = new ArrayList<>();
    for (int i = 2; i < args.size(); i++) limits.add(Expressions.getNumberValue(args.get(i)));
    limits.sort(limType == Limit.UPPER ? null : Collections.reverseOrder());
    return limits;
  }

  /**
   * Updates the most extreme candidate value in the direction of higher severity (maximum for upper
   * limits, minimum for lower limits).
   */
  protected static BigDecimal updateExtreme(
      BigDecimal current, BigDecimal candidate, Limit limType) {
    return (limType == Limit.UPPER)
        ? ObjectUtils.max(current, candidate)
        : ObjectUtils.min(current, candidate);
  }

  /**
   * Determines the severity grade (1 .. limits.size() + 1) for a value already known (or assumed)
   * to be outside the reference range. Thresholds are inclusive for the milder severity grade.
   */
  protected static int checkSeverity(
      BigDecimal analysisVal, Limit limType, List<BigDecimal> limits) {
    for (int i = limits.size() - 1; i >= 0; i--) {
      if ((limType == Limit.UPPER && analysisVal.compareTo(limits.get(i)) > 0)
          || (limType == Limit.LOWER && analysisVal.compareTo(limits.get(i)) < 0)) {
        return i + 2;
      }
    }
    return 1;
  }
}
