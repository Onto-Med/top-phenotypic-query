package care.smith.top.top_phenotypic_query.c2reasoner.functions.ref_range;

import module java.base;

import care.smith.top.model.Expression;
import care.smith.top.model.Phenotype;
import care.smith.top.model.Value;
import care.smith.top.top_phenotypic_query.util.builder.Exp;

/**
 * The function <b>MaxInRefRange</b> checks whether the maximum phenotype value (1st argument) falls
 * within its reference range.
 *
 * <table class="striped"><caption>Return values:</caption>
 * <tr>
 *   <th><b>Return value</b></th>
 *   <th><b>Description</b></th>
 * </tr>
 * <tr>
 *   <td><b>1</b></td>
 *   <td>The maximum value falls within the reference range</td>
 * </tr>
 * <tr>
 *   <td><b>0</b></td>
 *   <td>The maximum value falls outside the reference range</td>
 * </tr>
 * <tr>
 *   <td><b>-1</b></td>
 *   <td>Missing values</td>
 * </tr>
 * <tr>
 *   <td><b>-2</b></td>
 *   <td>Missing reference ranges</td>
 * </tr>
 * <tr>
 *   <td><b>-3</b></td>
 *   <td>Failed unit conversion</td>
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
 *     &lt;phe&gt;
 *   </td>
 *   <td>
 *     phenotype class
 *   </td>
 *   <td>number</td>
 *   <td>
 *     <i>MaxInRefRange</i>(Haemoglobin)<br>
 *     The function returns '1' if the highest Haemoglobin value falls within the reference range.
 *   </td>
 * </tr>
 * </table>
 *
 * @author TOP group
 */
public class MaxInRefRange extends RefRangeFunction {

  private static final MaxInRefRange INSTANCE = new MaxInRefRange();

  private MaxInRefRange() {
    super("maxInRefRange", 1, 1);
  }

  public static MaxInRefRange get() {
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
    return RefRangeStats.evaluateExtremum(vals, true);
  }
}
