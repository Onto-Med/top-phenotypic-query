package care.smith.top.top_phenotypic_query.c2reasoner.functions.ref_range;

import module java.base;

import care.smith.top.model.DataType;
import care.smith.top.model.Expression;
import care.smith.top.model.ExpressionFunction.NotationEnum;
import care.smith.top.model.Value;
import care.smith.top.top_phenotypic_query.c2reasoner.C2R;
import care.smith.top.top_phenotypic_query.c2reasoner.Exceptions;
import care.smith.top.top_phenotypic_query.c2reasoner.functions.FunctionEntity;
import care.smith.top.top_phenotypic_query.util.Expressions;
import care.smith.top.top_phenotypic_query.util.builder.Exp;

abstract class RefRangeFunction extends FunctionEntity {

  protected RefRangeFunction(String id, int minArgs, int maxArgs) {
    super(id, NotationEnum.PREFIX, minArgs, maxArgs);
  }

  protected RefRangeFunction(String id, int minArgs) {
    super(id, NotationEnum.PREFIX);
    minArgumentNumber(minArgs);
  }

  @Override
  public Expression calculate(List<Expression> args, C2R c2r) {
    Exceptions.checkArgumentsNumber(getFunction(), args);
    args = c2r.calculateCheckValues(args);
    if (args == null) return Exp.of(-1);

    Integer maxArgNum = getFunction().getMaxArgumentNumber();

    Exceptions.checkArgumentType(getFunction(), DataType.NUMBER, args.get(0));
    if (args.size() == 2) {
      if (Objects.equals(maxArgNum, 2))
        Exceptions.checkArgumentType(getFunction(), DataType.STRING, args.get(1));
      else
        Exceptions.checkArgumentTypes(getFunction(), args.get(1), DataType.NUMBER, DataType.STRING);
    } else if (args.size() >= 3) {
      if (Objects.equals(maxArgNum, 3)) {
        Exceptions.checkArgumentType(getFunction(), DataType.NUMBER, args.get(1));
        Exceptions.checkArgumentType(getFunction(), DataType.STRING, args.get(2));
      } else {
        Exceptions.checkArgumentType(getFunction(), DataType.STRING, args.get(1));
        Exceptions.checkArgumentsType(getFunction(), DataType.NUMBER, args.subList(2, args.size()));
      }
    }

    return calculate(args.get(0).getValues(), args);
  }

  protected Limit getLimit(List<Expression> args) {
    if (getFunction().getMaxArgumentNumber() == null)
      return Limit.fromValue(Expressions.getStringValue(args.get(1)));

    return (args.size() > 1 && Expressions.getDataType(args.getLast()) == DataType.STRING)
        ? Limit.fromValue(Expressions.getStringValue(args.getLast()))
        : Limit.BOTH;
  }

  protected int getNum(List<Expression> args, BigDecimal min) {
    return (args.size() > 1 && Expressions.getDataType(args.get(1)) == DataType.NUMBER)
        ? Exceptions.checkArgumentValue(
                getFunction(),
                n -> n.compareTo(min) >= 0,
                "must be >= " + min.toPlainString(),
                args.get(1))
            .intValue()
        : 1;
  }

  protected abstract Expression calculate(List<Value> vals, List<Expression> args);
}
