package care.smith.top.top_phenotypic_query.c2reasoner.functions.ref_range;

import module java.base;

import care.smith.top.model.DataType;
import care.smith.top.model.Expression;
import care.smith.top.model.ExpressionFunction.NotationEnum;
import care.smith.top.model.Value;
import care.smith.top.top_phenotypic_query.c2reasoner.C2R;
import care.smith.top.top_phenotypic_query.c2reasoner.Exceptions;
import care.smith.top.top_phenotypic_query.c2reasoner.functions.FunctionEntity;
import care.smith.top.top_phenotypic_query.util.builder.Exp;

abstract class RefRangeFunction extends FunctionEntity {

  protected RefRangeFunction(String id, int minArgs, int maxArgs) {
    super(id, NotationEnum.PREFIX, minArgs, maxArgs);
  }

  @Override
  public Expression calculate(List<Expression> args, C2R c2r) {
    Exceptions.checkArgumentsNumber(getFunction(), args);
    args = c2r.calculateCheckValues(args);
    if (args == null) return Exp.of(-1);
    Exceptions.checkArgumentsType(getFunction(), DataType.NUMBER, args);

    return calculate(args.get(0).getValues(), args);
  }

  protected abstract Expression calculate(List<Value> vals, List<Expression> args);
}
