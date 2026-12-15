package care.smith.top.top_phenotypic_query.c2reasoner.constants;

import care.smith.top.model.Constant;
import care.smith.top.model.DataType;
import care.smith.top.model.StringConstant;
import care.smith.top.model.StringValue;
import care.smith.top.model.Value;
import care.smith.top.top_phenotypic_query.c2reasoner.functions.ref_range.Limit;

/**
 * The constant <b>RefUpperLimit</b> is used in reference range functions to restrict the evaluation
 * to the upper limit of the reference range.<br>
 * <b>Return data type:</b> text
 *
 * @author TOP group
 */
public class RefUpperLimit extends ConstantEntity {

  private static final RefUpperLimit INSTANCE = new RefUpperLimit();

  private RefUpperLimit() {
    super(createConstant(), createValue());
  }

  private static Constant createConstant() {
    return new StringConstant()
        .id(Limit.UPPER.getValue())
        .title(Limit.UPPER.getValue())
        .dataType(DataType.STRING);
  }

  private static Value createValue() {
    return new StringValue().value(Limit.UPPER.getValue()).dataType(DataType.STRING);
  }

  public static RefUpperLimit get() {
    return INSTANCE;
  }
}
