package care.smith.top.top_phenotypic_query.c2reasoner.functions.ref_range;

import module java.base;

import care.smith.top.model.DataType;
import care.smith.top.model.Expression;
import care.smith.top.model.Phenotype;
import care.smith.top.model.Value;
import care.smith.top.top_phenotypic_query.c2reasoner.Exceptions;
import care.smith.top.top_phenotypic_query.util.Expressions;
import care.smith.top.top_phenotypic_query.util.builder.Exp;

/**
 * The function <b>AtMostOutOfRefRange</b> checks whether at most a specified number of phenotype
 * values (1st argument) fall outside the reference range. The optional number argument (default: 1)
 * specifies the maximum number of values allowed outside the reference range. The optional limit
 * argument (default: refBothLimits) specifies whether only the lower limit (refLowerLimit), only
 * the upper limit (refUpperLimit), or both limits (refBothLimits) are evaluated.
 *
 * <table class="striped"><caption>Return values:</caption>
 * <tr>
 *   <th><b>Return value</b></th>
 *   <th><b>Description</b></th>
 * </tr>
 * <tr>
 *   <td><b>1</b></td>
 *   <td>At most the specified maximum number of values outside the reference range</td>
 * </tr>
 * <tr>
 *   <td><b>0</b></td>
 *   <td>More than the specified maximum number of values outside the reference range</td>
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
 *     number (&ge; 0)<br>
 *     string (refLowerLimit | refUpperLimit | refBothLimits)
 *   </td>
 *   <td>number</td>
 *   <td>
 *     <i>AtMostOutOfRefRange</i>(Haemoglobin, 3, refUpperLimit)<br>
 *     The function returns '1' if at most three Haemoglobin values exceed the upper limit of the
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
 *     number (&ge; 0)
 *   </td>
 *   <td>number</td>
 *   <td>
 *     <i>AtMostOutOfRefRange</i>(Haemoglobin, 3)<br>
 *     The function returns '1' if at most three Haemoglobin values fall outside the reference range.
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
 *     <i>AtMostOutOfRefRange</i>(Haemoglobin, refUpperLimit)<br>
 *     The function returns '1' if at most one Haemoglobin value exceeds the upper limit of the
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
 *     <i>AtMostOutOfRefRange</i>(Haemoglobin)<br>
 *     The function returns '1' if at most one Haemoglobin value falls outside the reference range.
 *   </td>
 * </tr>
 * </table>
 *
 * @author TOP group
 */
public class AtMostOutOfRefRange extends RefRangeFunction {

  private static final AtMostOutOfRefRange INSTANCE = new AtMostOutOfRefRange();

  private AtMostOutOfRefRange() {
    super("atMostOutOfRefRange", 1, 3);
  }

  public static AtMostOutOfRefRange get() {
    return INSTANCE;
  }

  public static Expression of(List<Expression> args) {
    return Exp.function(get().getClass().getSimpleName(), args);
  }

  public static Expression of(Expression... args) {
    return of(List.of(args));
  }

  public static Expression of(Phenotype phe, Number numVals) {
    return of(Exp.of(phe), Exp.of(numVals));
  }

  public static Expression of(Phenotype phe) {
    return of(Exp.of(phe));
  }

  @Override
  protected Expression calculate(List<Value> vals, List<Expression> args) {
    int num =
        (args.size() > 1 && Expressions.getDataType(args.get(1)) == DataType.NUMBER)
            ? Exceptions.checkArgumentValue(
                    getFunction(),
                    n -> n.compareTo(BigDecimal.ZERO) >= 0,
                    "must be >= 0",
                    args.get(1))
                .intValue()
            : 1;

    RefRangeStats stats = RefRangeStats.evaluate(vals, getLimit(args), (_, misses) -> misses > num);

    if (stats.validValues() == 0) return Exp.of(-1);
    if (stats.misses() > num) return Exp.of(0);
    if (stats.misses() + stats.unknowns() <= num) return Exp.of(1);
    if (stats.missingRefCount() > 0) return Exp.of(-2);
    return Exp.of(-3);
  }
}
