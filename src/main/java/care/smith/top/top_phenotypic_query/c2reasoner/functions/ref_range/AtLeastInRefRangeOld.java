package care.smith.top.top_phenotypic_query.c2reasoner.functions.ref_range;

import module java.base;

import care.smith.top.model.DataType;
import care.smith.top.model.Expression;
import care.smith.top.model.ExpressionFunction.NotationEnum;
import care.smith.top.model.Phenotype;
import care.smith.top.model.Value;
import care.smith.top.top_phenotypic_query.c2reasoner.C2R;
import care.smith.top.top_phenotypic_query.c2reasoner.Exceptions;
import care.smith.top.top_phenotypic_query.c2reasoner.functions.FunctionEntity;
import care.smith.top.top_phenotypic_query.ucum.UnitConverter;
import care.smith.top.top_phenotypic_query.util.Values;
import care.smith.top.top_phenotypic_query.util.builder.Exp;

/**
 * The function <b>AtLeastInRefRange</b> checks whether phenotype values (1st argument) fall within
 * the reference range. The 2nd argument (optional, >= 1, default: 1) specifies the minimum number
 * of values that must fall within the reference range.
 *
 * <table class="striped"><caption>Return values:</caption>
 * <tr>
 *   <th><b>Return value</b></th>
 *   <th><b>Description</b></th>
 * </tr>
 * <tr>
 *   <td><b>1</b></td>
 *   <td>At least the specified minimum number of values within the reference range</td>
 * </tr>
 * <tr>
 *   <td><b>0</b></td>
 *   <td>Less than the specified minimum number of values within the reference range</td>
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
 *   <td>Failed units conversion</td>
 * </tr>
 * </table>
 *
 * <table class="striped"><caption>Arguments:</caption>
 * <tr>
 *   <th><b>Arguments</b></th>
 *   <th><b>Arguments data types</b></th>
 *   <th><b>Return data type</b></th>
 *   <th><b>Example</b></th>
 * </tr>
 * <tr>
 *   <td>
 *     &lt;phe&gt;<br>
 *     &lt;num&gt;
 *   </td>
 *   <td>
 *     phenotype class<br>
 *     number (>= 1)
 *   </td>
 *   <td>number</td>
 *   <td>
 *     <i>AtLeastInRefRange</i>(Haemoglobin, 3)<br>
 *     The function returns '1' if at least three Haemoglobin values fall within the reference range.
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
 *     <i>AtLeastInRefRange</i>(Haemoglobin)<br>
 *     The function returns '1' if at least one Haemoglobin value falls within the reference range.
 *   </td>
 * </tr>
 * </table>
 *
 * @author TOP group
 */
public class AtLeastInRefRangeOld extends FunctionEntity {

  private static final AtLeastInRefRangeOld INSTANCE = new AtLeastInRefRangeOld();

  private AtLeastInRefRangeOld() {
    super("atLeastInRefRange", NotationEnum.PREFIX, 1, 2);
  }

  public static AtLeastInRefRangeOld get() {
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

  @Override
  public Expression calculate(List<Expression> args, C2R c2r) {
    Exceptions.checkArgumentsNumber(getFunction(), args);
    args = c2r.calculateCheckValues(args);
    if (args == null) return Exp.of(-1);
    Exceptions.checkArgumentsType(getFunction(), DataType.NUMBER, args);

    List<Value> vals = args.get(0).getValues();
    int num =
        (args.size() > 1)
            ? Exceptions.checkArgumentValue(
                    getFunction(),
                    n -> n.compareTo(BigDecimal.ONE) >= 0,
                    "must be >= 1",
                    args.get(1))
                .intValue()
            : 1;

    int validValues = 0;
    int hits = 0;
    int missingRefCount = 0;
    int failedConvCount = 0;

    for (Value v : vals) {
      BigDecimal origVal = Values.getFieldNumberValue(v, "origVal");
      if (origVal == null) continue;
      validValues++;

      BigDecimal refLowVal = Values.getFieldNumberValue(v, "refLowVal");
      BigDecimal refHighVal = Values.getFieldNumberValue(v, "refHighVal");
      if (refLowVal == null && refHighVal == null) {
        missingRefCount++;
        continue;
      }

      String origUnit = Values.getFieldStringValue(v, "origUnit");
      String refLowUnit = Values.getFieldStringValue(v, "refLowUnit");
      String refHighUnit = Values.getFieldStringValue(v, "refHighUnit");

      Result res =
          new RefRange(origVal, origUnit, refLowVal, refLowUnit, refHighVal, refHighUnit).inRange();

      switch (res) {
        case IN_RANGE -> {
          if (++hits >= num) return Exp.of(1);
        }
        case CONVERSION_NOT_POSSIBLE -> failedConvCount++;
        case NOT_IN_RANGE -> {}
      }
    }

    if (validValues < num) return Exp.of(-1);

    int unknowns = missingRefCount + failedConvCount;
    if (hits + unknowns < num) return Exp.of(0);

    if (missingRefCount > 0) return Exp.of(-2);
    if (failedConvCount > 0) return Exp.of(-3);

    return Exp.of(0);
  }

  private record RefRange(
      BigDecimal origVal,
      String origUnit,
      BigDecimal refLowVal,
      String refLowUnit,
      BigDecimal refHighVal,
      String refHighUnit) {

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

  private enum Result {
    IN_RANGE,
    NOT_IN_RANGE,
    CONVERSION_NOT_POSSIBLE
  }
}
