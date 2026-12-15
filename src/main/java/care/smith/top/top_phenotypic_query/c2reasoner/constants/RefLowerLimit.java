package care.smith.top.top_phenotypic_query.c2reasoner.constants;

import care.smith.top.model.Constant;
import care.smith.top.model.DataType;
import care.smith.top.model.StringConstant;
import care.smith.top.model.StringValue;
import care.smith.top.model.Value;
import care.smith.top.top_phenotypic_query.c2reasoner.functions.ref_range.Limit;

/**
 * The constant <b>RefLowerLimit</b> is used in reference range functions to restrict the evaluation
 * to the lower limit of the reference range.<br>
 * <b>Return data type:</b> text
 *
 * @author TOP group
 */
public class RefLowerLimit extends ConstantEntity {

  private static final RefLowerLimit INSTANCE = new RefLowerLimit();

  private RefLowerLimit() {
    super(createConstant(), createValue());
  }

  private static Constant createConstant() {
    return new StringConstant()
        .id(Limit.LOWER.getValue())
        .title(Limit.LOWER.getValue())
        .dataType(DataType.STRING);
  }

  private static Value createValue() {
    return new StringValue().value(Limit.LOWER.getValue()).dataType(DataType.STRING);
  }

  public static RefLowerLimit get() {
    return INSTANCE;
  }
}
