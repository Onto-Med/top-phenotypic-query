package care.smith.top.top_phenotypic_query.c2reasoner.functions.ref_range;

import module java.base;

import care.smith.top.model.Expression;
import care.smith.top.model.Phenotype;
import care.smith.top.model.Value;
import care.smith.top.top_phenotypic_query.util.builder.Exp;

/**
 * The function <b>AllOutOfRefRange</b> checks whether all phenotype values (1st argument) fall
 * outside the reference range. The 2nd argument (optional, default: refBothLimits) specifies
 * whether only the lower limit (refLowerLimit), only the upper limit (refUpperLimit), or both
 * limits (refBothLimits) are evaluated.
 *
 * <table class="striped"><caption>Return values:</caption>
 * <tr>
 *   <th><b>Return value</b></th>
 *   <th><b>Description</b></th>
 * </tr>
 * <tr>
 *   <td><b>1</b></td>
 *   <td>All values fall outside the reference range</td>
 * </tr>
 * <tr>
 *   <td><b>0</b></td>
 *   <td>At least one value falls within the reference range</td>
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
 *     &lt;limit&gt;
 *   </td>
 *   <td>
 *     phenotype class<br>
 *     string (refLowerLimit | refUpperLimit | refBothLimits)
 *   </td>
 *   <td>number</td>
 *   <td>
 *     <i>AllOutOfRefRange</i>(Haemoglobin, refUpperLimit)<br>
 *     The function returns '1' if all Haemoglobin values exceed the upper limit of the reference
 *     range.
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
 *     <i>AllOutOfRefRange</i>(Haemoglobin)<br>
 *     The function returns '1' if all Haemoglobin values fall outside the reference range.
 *   </td>
 * </tr>
 * </table>
 *
 * @author TOP group
 */
public class AllOutOfRefRange extends RefRangeFunction {

  private static final AllOutOfRefRange INSTANCE = new AllOutOfRefRange();

  private AllOutOfRefRange() {
    super("allOutOfRefRange", 1, 2);
  }

  public static AllOutOfRefRange get() {
    return INSTANCE;
  }

  public static Expression of(List<Expression> args) {
    return Exp.function(get().getClass().getSimpleName(), args);
  }

  public static Expression of(Expression... args) {
    return of(List.of(args));
  }

  public static Expression of(Phenotype phe) {
    return of(Exp.of(phe));
  }

  @Override
  protected Expression calculate(List<Value> vals, List<Expression> args) {
    RefRangeStats stats = RefRangeStats.evaluate(vals, getLimit(args), (hits, _) -> hits > 0);
    if (stats.validValues() == 0) return Exp.of(-1);
    if (stats.hits() > 0) return Exp.of(0);
    if (stats.missingRefCount() > 0) return Exp.of(-2);
    if (stats.failedConvCount() > 0) return Exp.of(-3);

    return Exp.of(1);
  }
}
