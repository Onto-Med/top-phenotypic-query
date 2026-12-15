package care.smith.top.top_phenotypic_query.c2reasoner.functions.ref_range;

import module java.base;

import care.smith.top.model.Expression;
import care.smith.top.model.Phenotype;
import care.smith.top.model.Value;
import care.smith.top.top_phenotypic_query.util.builder.Exp;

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
public class Severity extends Severities {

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
    Limit limType = getLimit(args);
    List<BigDecimal> limits = getSortedLimits(args, limType);
    return Exp.of(evaluate(vals, limType, limits));
  }

  /**
   * Reduces the full evaluation result from {@link Severities#evaluateAll} to the single maximum
   * severity grade or the corresponding error code (-1, -2, -3).
   */
  static int evaluate(List<Value> vals, Limit limType, List<BigDecimal> limits) {
    EvaluationResult res = evaluateAll(vals, limType, limits);
    Set<Integer> sevs = res.severities();

    // No usable phenotype values were present at all
    if (sevs.contains(-1)) return -1;

    // Determine the highest confirmed severity level across all verifiable observations
    // (0 if all verifiable values are in range, or 1..n+1 for confirmed out-of-range values)
    int maxSeverity = Collections.max(sevs);

    // Check whether an observation with a missing reference range (-2) could, in the worst case
    // (assuming it were outside its unknown reference range), achieve a higher severity than
    // maxSeverity. Checked before -3 so missing reference ranges take precedence when both
    // error types could independently affect the final result.
    if (res.missingRefExtremeVal() != null
        && checkSeverity(res.missingRefExtremeVal(), limType, limits) > maxSeverity) {
      return -2;
    }

    // Check whether an observation with a failed unit conversion (-3) could, in the worst case,
    // achieve a higher severity than maxSeverity. If an observation with -2 had a benign value
    // (worst-case severity <= maxSeverity) while an observation with -3 had a critical value
    // (worst-case severity > maxSeverity), this accurately reports -3 instead of -2.
    if (res.failedConvExtremeVal() != null
        && checkSeverity(res.failedConvExtremeVal(), limType, limits) > maxSeverity) {
      return -3;
    }

    // All unverified observations (if any) could not surpass maxSeverity even in the worst case,
    // so maxSeverity is guaranteed to be the final result.
    return maxSeverity;
  }
}
