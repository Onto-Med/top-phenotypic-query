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
 * The function <b>AtLeastOutOfRefRange</b> checks whether phenotype values (1st argument) fall
 * outside the reference range. The optional number argument (default: 1) specifies the minimum
 * number of values that must fall outside the reference range. The optional limit argument
 * (default: refBothLimits) specifies whether only the lower limit (refLowerLimit), only the upper
 * limit (refUpperLimit), or both limits (refBothLimits) are evaluated.
 *
 * <table class="striped"><caption>Return values:</caption>
 * <tr>
 *   <th><b>Return value</b></th>
 *   <th><b>Description</b></th>
 * </tr>
 * <tr>
 *   <td><b>1</b></td>
 *   <td>At least the specified minimum number of values outside the reference range</td>
 * </tr>
 * <tr>
 *   <td><b>0</b></td>
 *   <td>Fewer than the specified minimum number of values outside the reference range</td>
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
 *     &lt;num&gt;<br>
 *     &lt;limit&gt;
 *   </td>
 *   <td>
 *     phenotype class<br>
 *     number (&ge; 1)<br>
 *     string (refLowerLimit | refUpperLimit | refBothLimits)
 *   </td>
 *   <td>number</td>
 *   <td>
 *     <i>AtLeastOutOfRefRange</i>(Haemoglobin, 3, refUpperLimit)<br>
 *     The function returns '1' if at least three Haemoglobin values exceed the upper limit of the
 *     reference range.
 *   </td>
 * </tr>
 * <tr>
 *   <td>
 *     &lt;phe&gt;<br>
 *     &lt;num&gt;
 *   </td>
 *   <td>
 *     phenotype class<br>
 *     number (&ge; 1)
 *   </td>
 *   <td>number</td>
 *   <td>
 *     <i>AtLeastOutOfRefRange</i>(Haemoglobin, 3)<br>
 *     The function returns '1' if at least three Haemoglobin values fall outside the reference range.
 *   </td>
 * </tr>
 * <tr>
 *   <td>
 *     &lt;phe&gt;<br>
 *     &lt;limit&gt;
 *   </td>
 *   <td>
 *     phenotype class<br>
 *     string (refLowerLimit | refUpperLimit | refBothLimits)
 *   </td>
 *   <td>number</td>
 *   <td>
 *     <i>AtLeastOutOfRefRange</i>(Haemoglobin, refUpperLimit)<br>
 *     The function returns '1' if at least one Haemoglobin value exceeds the upper limit of the
 *     reference range.
 *   </td>
 * </tr>
 * <tr>
 *   <td>
 *     &lt;phe&gt;
 *   </td>
 *   <td>
 *     phenotype class
 *   </td>
 *   <td>number</td>
 *   <td>
 *     <i>AtLeastOutOfRefRange</i>(Haemoglobin)<br>
 *     The function returns '1' if at least one Haemoglobin value falls outside the reference range.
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
    return of(
        Stream.concat(
                Stream.of(Exp.of(phe), Exp.ofConstant(limit.getValue())),
                Arrays.stream(limits).map(Exp::of))
            .toList());
  }

  @Override
  protected Expression calculate(List<Value> vals, List<Expression> args) {
    Limit limType = getLimit(args);
    List<BigDecimal> limits =
        args.subList(2, args.size()).stream().map(a -> Expressions.getNumberValue(a)).toList();
    return Exp.of(evaluate(vals, limType, limits));
  }

  static int evaluate(List<Value> vals, Limit limType, List<BigDecimal> limits) {
    BigDecimal validMaxAnalysisVal = null;
    BigDecimal invalidMaxAnalysisVal = null;
    int maxSeverity = 0;

    int validValues = 0;
    int hits = 0;
    int misses = 0;
    int missingRefCount = 0;
    int failedConvCount = 0;

    for (Value v : vals) {
      BigDecimal analysisVal = Values.getNumberValue(v);
      BigDecimal origVal = Values.getFieldNumberValue(v, "origVal");
      if (analysisVal == null || origVal == null) continue;
      validValues++;

      BigDecimal refLowVal = Values.getFieldNumberValue(v, "refLowVal");
      BigDecimal refHighVal = Values.getFieldNumberValue(v, "refHighVal");

      boolean refExists =
          (limType == Limit.LOWER && refLowVal != null)
              || (limType == Limit.UPPER && refHighVal != null);

      if (!refExists) {
        missingRefCount++;
        invalidMaxAnalysisVal = ObjectUtils.max(invalidMaxAnalysisVal, analysisVal);
        continue;
      }

      String origUnit = Values.getFieldStringValue(v, "origUnit");
      String refLowUnit = Values.getFieldStringValue(v, "refLowUnit");
      String refHighUnit = Values.getFieldStringValue(v, "refHighUnit");

      switch (RefRange.check(
          origVal, origUnit, refLowVal, refLowUnit, refHighVal, refHighUnit, limType)) {
        case IN_RANGE -> hits++;
        case NOT_IN_RANGE -> {
          misses++;
          int severity = checkSeverity(analysisVal, limType, limits);
          if (severity > maxSeverity) {
            maxSeverity = severity;
            validMaxAnalysisVal = analysisVal;
          } else if (severity == maxSeverity)
            validMaxAnalysisVal = ObjectUtils.max(validMaxAnalysisVal, analysisVal);
        }
        case CONVERSION_NOT_POSSIBLE -> {
          failedConvCount++;
          invalidMaxAnalysisVal = ObjectUtils.max(invalidMaxAnalysisVal, analysisVal);
        }
      }
    }

    return -1;
  }

  private static int checkSeverity(BigDecimal analysisVal, Limit limType, List<BigDecimal> limits) {
    for (int i = limits.size() - 1; i >= 0; i--) {
      if ((limType == Limit.UPPER && analysisVal.compareTo(limits.get(i)) > 0)
          || (limType == Limit.LOWER && analysisVal.compareTo(limits.get(i)) < 0)) return i + 2;
    }
    return 1;
  }
}
