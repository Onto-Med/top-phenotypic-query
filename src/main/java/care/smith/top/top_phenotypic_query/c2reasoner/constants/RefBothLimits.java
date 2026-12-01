package care.smith.top.top_phenotypic_query.c2reasoner.constants;

import care.smith.top.model.Constant;
import care.smith.top.model.DataType;
import care.smith.top.model.StringConstant;
import care.smith.top.model.StringValue;
import care.smith.top.model.Value;
import care.smith.top.top_phenotypic_query.c2reasoner.functions.ref_range.Limit;

/**
 * The constant <b>RefBothLimits</b> is used in reference range functions to apply the evaluation to
 * both limits of the reference range (optional).<br>
 * <b>Return data type:</b> text
 *
 * @author TOP group
 */
public class RefBothLimits extends ConstantEntity {

  private static final RefBothLimits INSTANCE = new RefBothLimits();

  private RefBothLimits() {
    super(createConstant(), createValue());
  }

  private static Constant createConstant() {
    return new StringConstant()
        .id(Limit.BOTH.getValue())
        .title(Limit.BOTH.getValue())
        .dataType(DataType.STRING);
  }

  private static Value createValue() {
    return new StringValue().value(Limit.BOTH.getValue()).dataType(DataType.STRING);
  }

  public static RefBothLimits get() {
    return INSTANCE;
  }
}
