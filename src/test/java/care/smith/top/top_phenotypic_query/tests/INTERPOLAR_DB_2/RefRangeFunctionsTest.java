package care.smith.top.top_phenotypic_query.tests.INTERPOLAR_DB_2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import module java.base;

import care.smith.top.model.ItemType;
import care.smith.top.model.Phenotype;
import care.smith.top.model.Value;
import care.smith.top.top_phenotypic_query.c2reasoner.functions.bool.Not;
import care.smith.top.top_phenotypic_query.c2reasoner.functions.ref_range.AllInRefRange;
import care.smith.top.top_phenotypic_query.c2reasoner.functions.ref_range.AllOutOfRefRange;
import care.smith.top.top_phenotypic_query.c2reasoner.functions.ref_range.AtLeastInRefRange;
import care.smith.top.top_phenotypic_query.c2reasoner.functions.ref_range.AtLeastOutOfRefRange;
import care.smith.top.top_phenotypic_query.c2reasoner.functions.ref_range.AtMostInRefRange;
import care.smith.top.top_phenotypic_query.c2reasoner.functions.ref_range.AtMostOutOfRefRange;
import care.smith.top.top_phenotypic_query.c2reasoner.functions.ref_range.Limit;
import care.smith.top.top_phenotypic_query.c2reasoner.functions.ref_range.MaxInRefRange;
import care.smith.top.top_phenotypic_query.c2reasoner.functions.ref_range.MaxOutOfRefRange;
import care.smith.top.top_phenotypic_query.c2reasoner.functions.ref_range.MinInRefRange;
import care.smith.top.top_phenotypic_query.c2reasoner.functions.ref_range.MinOutOfRefRange;
import care.smith.top.top_phenotypic_query.c2reasoner.functions.ref_range.Severities;
import care.smith.top.top_phenotypic_query.c2reasoner.functions.ref_range.Severity;
import care.smith.top.top_phenotypic_query.c2reasoner.functions.set.Exists;
import care.smith.top.top_phenotypic_query.result.ResultSet;
import care.smith.top.top_phenotypic_query.util.Values;
import care.smith.top.top_phenotypic_query.util.builder.Exp;
import care.smith.top.top_phenotypic_query.util.builder.Phe;
import care.smith.top.top_phenotypic_query.util.builder.Que;
import care.smith.top.top_phenotypic_query.util.builder.Res;
import org.junit.jupiter.api.Test;

public class RefRangeFunctionsTest {

  private static final String CONFIG = "config/Interpolar_Adapter_Test.yml";

  private static final Phenotype obs =
      new Phe("obs", "http://loinc.org", "123").itemType(ItemType.OBSERVATION).number().get();

  private static final Phenotype obsNotExists =
      new Phe("obsNotExists").expression(Not.of(Exists.of(obs))).get();

  private static final Phenotype allIn = new Phe("allIn").expression(AllInRefRange.of(obs)).get();
  private static final Phenotype allOut =
      new Phe("allOut").expression(AllOutOfRefRange.of(obs)).get();

  private static final Phenotype atLeastInDefault =
      new Phe("atLeastInDefault").expression(AtLeastInRefRange.of(obs)).get();

  private static final Phenotype atLeastInDefaultE1 =
      new Phe("atLeastInDefaultE1").restriction(atLeastInDefault, Res.of(1)).get();
  private static final Phenotype atLeastInDefaultE0 =
      new Phe("atLeastInDefaultE0").restriction(atLeastInDefault, Res.of(0)).get();
  private static final Phenotype atLeastInDefaultE_2 =
      new Phe("atLeastInDefaultE_2").restriction(atLeastInDefault, Res.of(-2)).get();
  private static final Phenotype atLeastInDefaultE_3 =
      new Phe("atLeastInDefaultE_3").restriction(atLeastInDefault, Res.of(-3)).get();
  private static final Phenotype atLeastInDefaultLe_2 =
      new Phe("atLeastInDefaultLe_2").restriction(atLeastInDefault, Res.le(-2)).get();
  private static final Phenotype atLeastInDefaultE_2_3 =
      new Phe("atLeastInDefaultE_2_3").restriction(atLeastInDefault, Res.of(-2, -3)).get();

  private static final Phenotype atLeastIn2 =
      new Phe("atLeastIn2").expression(AtLeastInRefRange.of(obs, 2)).get();
  private static final Phenotype atLeastOutDefault =
      new Phe("atLeastOutDefault").expression(AtLeastOutOfRefRange.of(obs)).get();
  private static final Phenotype atLeastOut2 =
      new Phe("atLeastOut2").expression(AtLeastOutOfRefRange.of(obs, 2)).get();

  private static final Phenotype atMostIn0 =
      new Phe("atMostIn0").expression(AtMostInRefRange.of(obs, 0)).get();
  private static final Phenotype atMostInDefault =
      new Phe("atMostInDefault").expression(AtMostInRefRange.of(obs)).get();
  private static final Phenotype atMostIn2 =
      new Phe("atMostIn2").expression(AtMostInRefRange.of(obs, 2)).get();
  private static final Phenotype atMostOut0 =
      new Phe("atMostOut0").expression(AtMostOutOfRefRange.of(obs, 0)).get();
  private static final Phenotype atMostOutDefault =
      new Phe("atMostOutDefault").expression(AtMostOutOfRefRange.of(obs)).get();
  private static final Phenotype atMostOut2 =
      new Phe("atMostOut2").expression(AtMostOutOfRefRange.of(obs, 2)).get();

  private static final Phenotype maxIn = new Phe("maxIn").expression(MaxInRefRange.of(obs)).get();
  private static final Phenotype maxOut =
      new Phe("maxOut").expression(MaxOutOfRefRange.of(obs)).get();
  private static final Phenotype minIn = new Phe("minIn").expression(MinInRefRange.of(obs)).get();
  private static final Phenotype minOut =
      new Phe("minOut").expression(MinOutOfRefRange.of(obs)).get();

  private static final Phenotype severityLower =
      new Phe("severityLower").expression(Severity.of(obs, Limit.LOWER, 8, 5)).get();
  private static final Phenotype severityUpper =
      new Phe("severityUpper").expression(Severity.of(obs, Limit.UPPER, 25, 30)).get();

  private static final Phenotype severityUpperE0 =
      new Phe("severityUpperE0").restriction(severityUpper, Res.of(0)).get();
  private static final Phenotype severityUpperE1 =
      new Phe("severityUpperE1").restriction(severityUpper, Res.of(1)).get();
  private static final Phenotype severityUpperE2 =
      new Phe("severityUpperE2").restriction(severityUpper, Res.of(2)).get();
  private static final Phenotype severityUpperE3 =
      new Phe("severityUpperE3").restriction(severityUpper, Res.of(3)).get();
  private static final Phenotype severityUpperLe_2 =
      new Phe("severityUpperLe_2").restriction(severityUpper, Res.le(-2)).get();

  private static final Phenotype severityUpperUnsorted =
      new Phe("severityUpperUnsorted").expression(Severity.of(obs, Limit.UPPER, 30, 25)).get();

  private static final Phenotype allInLower =
      new Phe("allInLower")
          .expression(AllInRefRange.of(Exp.of(obs), Exp.ofConstant(Limit.LOWER.getValue())))
          .get();
  private static final Phenotype allInUpper =
      new Phe("allInUpper")
          .expression(AllInRefRange.of(Exp.of(obs), Exp.ofConstant(Limit.UPPER.getValue())))
          .get();

  private static final Phenotype severitiesLower =
      new Phe("severitiesLower").expression(Severities.of(obs, Limit.LOWER, 8, 5)).get();
  private static final Phenotype severitiesUpper =
      new Phe("severitiesUpper").expression(Severities.of(obs, Limit.UPPER, 25, 30)).get();

  private static final Phenotype severitiesUpperE0 =
      new Phe("severitiesUpperE0").restriction(severitiesUpper, Res.of(0)).get();
  private static final Phenotype severitiesUpperE1 =
      new Phe("severitiesUpperE1").restriction(severitiesUpper, Res.of(1)).get();
  private static final Phenotype severitiesUpperE2 =
      new Phe("severitiesUpperE2").restriction(severitiesUpper, Res.of(2)).get();
  private static final Phenotype severitiesUpperE3 =
      new Phe("severitiesUpperE3").restriction(severitiesUpper, Res.of(3)).get();
  private static final Phenotype severitiesUpperLe_2 =
      new Phe("severitiesUpperLe_2").restriction(severitiesUpper, Res.le(-2)).get();

  private static final Phenotype severitiesUpperUnsorted =
      new Phe("severitiesUpperUnsorted").expression(Severities.of(obs, Limit.UPPER, 30, 25)).get();

  private static final Phenotype maxInUpper =
      new Phe("maxInUpper")
          .expression(MaxInRefRange.of(Exp.of(obs), Exp.ofConstant(Limit.UPPER.getValue())))
          .get();
  private static final Phenotype maxOutUpper =
      new Phe("maxOutUpper")
          .expression(MaxOutOfRefRange.of(Exp.of(obs), Exp.ofConstant(Limit.UPPER.getValue())))
          .get();
  private static final Phenotype minInLower =
      new Phe("minInLower")
          .expression(MinInRefRange.of(Exp.of(obs), Exp.ofConstant(Limit.LOWER.getValue())))
          .get();
  private static final Phenotype minOutLower =
      new Phe("minOutLower")
          .expression(MinOutOfRefRange.of(Exp.of(obs), Exp.ofConstant(Limit.LOWER.getValue())))
          .get();

  private static final Phenotype atLeastIn2Upper =
      new Phe("atLeastIn2Upper")
          .expression(
              AtLeastInRefRange.of(Exp.of(obs), Exp.of(2), Exp.ofConstant(Limit.UPPER.getValue())))
          .get();
  private static final Phenotype atLeastOutLower =
      new Phe("atLeastOutLower")
          .expression(AtLeastOutOfRefRange.of(Exp.of(obs), Exp.ofConstant(Limit.LOWER.getValue())))
          .get();
  private static final Phenotype atMostOut0Lower =
      new Phe("atMostOut0Lower")
          .expression(
              AtMostOutOfRefRange.of(
                  Exp.of(obs), Exp.of(0), Exp.ofConstant(Limit.LOWER.getValue())))
          .get();

  private static final Phenotype allOutLower =
      new Phe("allOutLower")
          .expression(AllOutOfRefRange.of(Exp.of(obs), Exp.ofConstant(Limit.LOWER.getValue())))
          .get();
  private static final Phenotype allOutUpper =
      new Phe("allOutUpper")
          .expression(AllOutOfRefRange.of(Exp.of(obs), Exp.ofConstant(Limit.UPPER.getValue())))
          .get();

  // --- Extremum functions (MaxIn / MaxOut / MinIn / MinOut) with explicit Limit ---
  private static final Phenotype maxInLower =
      new Phe("maxInLower")
          .expression(MaxInRefRange.of(Exp.of(obs), Exp.ofConstant(Limit.LOWER.getValue())))
          .get();
  private static final Phenotype maxOutLower =
      new Phe("maxOutLower")
          .expression(MaxOutOfRefRange.of(Exp.of(obs), Exp.ofConstant(Limit.LOWER.getValue())))
          .get();
  private static final Phenotype minInUpper =
      new Phe("minInUpper")
          .expression(MinInRefRange.of(Exp.of(obs), Exp.ofConstant(Limit.UPPER.getValue())))
          .get();
  private static final Phenotype minOutUpper =
      new Phe("minOutUpper")
          .expression(MinOutOfRefRange.of(Exp.of(obs), Exp.ofConstant(Limit.UPPER.getValue())))
          .get();

  // --- 2- & 3-argument count functions (AtLeast* / AtMost*) with explicit Limit ---
  private static final Phenotype atLeastInUpper =
      new Phe("atLeastInUpper")
          .expression(AtLeastInRefRange.of(Exp.of(obs), Exp.ofConstant(Limit.UPPER.getValue())))
          .get();
  private static final Phenotype atLeastOut2Lower =
      new Phe("atLeastOut2Lower")
          .expression(
              AtLeastOutOfRefRange.of(
                  Exp.of(obs), Exp.of(2), Exp.ofConstant(Limit.LOWER.getValue())))
          .get();
  private static final Phenotype atMostIn0Upper =
      new Phe("atMostIn0Upper")
          .expression(
              AtMostInRefRange.of(Exp.of(obs), Exp.of(0), Exp.ofConstant(Limit.UPPER.getValue())))
          .get();
  private static final Phenotype atMostIn1Upper =
      new Phe("atMostIn1Upper")
          .expression(
              AtMostInRefRange.of(Exp.of(obs), Exp.of(1), Exp.ofConstant(Limit.UPPER.getValue())))
          .get();
  private static final Phenotype atMostOut1Lower =
      new Phe("atMostOut1Lower")
          .expression(
              AtMostOutOfRefRange.of(
                  Exp.of(obs), Exp.of(1), Exp.ofConstant(Limit.LOWER.getValue())))
          .get();

  private static final Phenotype invalidAtLeast =
      new Phe("invalidAtLeast").expression(AtLeastInRefRange.of(obs, 0)).get();
  private static final Phenotype invalidAtMost =
      new Phe("invalidAtMost").expression(AtMostInRefRange.of(obs, -1)).get();

  private static final Phenotype invalidSeverityBoth =
      new Phe("invalidSeverityBoth")
          .expression(
              Severity.of(
                  Exp.of(obs), Exp.ofConstant(Limit.BOTH.getValue()), Exp.of(10), Exp.of(20)))
          .get();

  private static final Phenotype invalidSeveritiesBoth =
      new Phe("invalidSeveritiesBoth")
          .expression(
              Severities.of(
                  Exp.of(obs), Exp.ofConstant(Limit.BOTH.getValue()), Exp.of(10), Exp.of(20)))
          .get();

  @Test
  void allInRefRangeAllReturnValues() throws InstantiationException {
    ResultSet rs = executeQuery(allIn);

    assertResult(rs, "1", allIn, 1);
    assertResult(rs, "2", allIn, 0);
    assertResult(rs, "3", allIn, 0);
    assertResult(rs, "5", allIn, -1);
    assertResult(rs, "6", allIn, -2);
    assertResult(rs, "7", allIn, -3);
    assertResult(rs, "8", allIn, -2);
    assertResult(rs, "9", allIn, 0);
    assertResult(rs, "10", allIn, -2);
    assertResult(rs, "11", allIn, 1);
    assertResult(rs, "12", allIn, 1);
    ResultSet rsLower = executeQuery(allInLower);
    assertResult(rsLower, "3", allInLower, 1); // 12, 15, 25 are all >= 10

    ResultSet rsUpper = executeQuery(allInUpper);
    assertResult(rsUpper, "3", allInUpper, 0); // 25 > 20 -> 0
  }

  @Test
  void allOutOfRefRangeAllReturnValues() throws InstantiationException {
    ResultSet rs = executeQuery(allOut);

    assertResult(rs, "2", allOut, 1);
    assertResult(rs, "1", allOut, 0);
    assertResult(rs, "3", allOut, 0);
    assertResult(rs, "5", allOut, -1);
    assertResult(rs, "6", allOut, -2);
    assertResult(rs, "7", allOut, -3);
    assertResult(rs, "8", allOut, 0);
    assertResult(rs, "9", allOut, -2);
    assertResult(rs, "10", allOut, -2);
    assertResult(rs, "11", allOut, 0);
    assertResult(rs, "12", allOut, 0);
  }

  @Test
  void atLeastInRefRangeAllReturnValues() throws InstantiationException {
    ResultSet rsDefault = executeQuery(atLeastInDefault);
    assertResult(rsDefault, "1", atLeastInDefault, 1);
    assertResult(rsDefault, "3", atLeastInDefault, 1);
    assertResult(rsDefault, "2", atLeastInDefault, 0);
    assertResult(rsDefault, "5", atLeastInDefault, -1);
    assertResult(rsDefault, "6", atLeastInDefault, -2);
    assertResult(rsDefault, "7", atLeastInDefault, -3);
    assertResult(rsDefault, "8", atLeastInDefault, 1);
    assertResult(rsDefault, "10", atLeastInDefault, -2);

    assertResults(
        atLeastInDefault, atLeastInDefaultE1, "1", "3", "4", "8", "11", "12", "13", "15", "23");
    assertResults(atLeastInDefault, atLeastInDefaultE0, "2", "18", "19", "22");
    assertResults(obs, obsNotExists, "5");
    assertResults(atLeastInDefault, atLeastInDefaultE_2, "6", "9", "10", "14", "16", "20", "24");
    assertResults(atLeastInDefault, atLeastInDefaultE_3, "7", "17", "21");
    assertResults(
        atLeastInDefault,
        atLeastInDefaultLe_2,
        "6",
        "9",
        "10",
        "14",
        "16",
        "20",
        "7",
        "17",
        "21",
        "24");
    assertResults(
        atLeastInDefault,
        atLeastInDefaultE_2_3,
        "6",
        "9",
        "10",
        "14",
        "16",
        "20",
        "7",
        "17",
        "21",
        "24");

    ResultSet rs2 = executeQuery(atLeastIn2);
    assertResult(rs2, "1", atLeastIn2, 1);
    assertResult(rs2, "3", atLeastIn2, 1);
    assertResult(rs2, "2", atLeastIn2, 0);
    assertResult(rs2, "5", atLeastIn2, -1);
    assertResult(rs2, "8", atLeastIn2, -2);
  }

  @Test
  void atLeastOutOfRefRangeAllReturnValues() throws InstantiationException {
    ResultSet rsDefault = executeQuery(atLeastOutDefault);
    assertResult(rsDefault, "2", atLeastOutDefault, 1);
    assertResult(rsDefault, "3", atLeastOutDefault, 1);
    assertResult(rsDefault, "1", atLeastOutDefault, 0);
    assertResult(rsDefault, "5", atLeastOutDefault, -1);
    assertResult(rsDefault, "6", atLeastOutDefault, -2);
    assertResult(rsDefault, "7", atLeastOutDefault, -3);
    assertResult(rsDefault, "9", atLeastOutDefault, 1);

    ResultSet rs2 = executeQuery(atLeastOut2);
    assertResult(rs2, "2", atLeastOut2, 1);
    assertResult(rs2, "3", atLeastOut2, 0);
    assertResult(rs2, "5", atLeastOut2, -1);
    assertResult(rs2, "9", atLeastOut2, -2);
  }

  @Test
  void atMostInRefRangeAllReturnValues() throws InstantiationException {
    ResultSet rsDefault = executeQuery(atMostInDefault);
    assertResult(rsDefault, "2", atMostInDefault, 1);
    assertResult(rsDefault, "6", atMostInDefault, 1);
    assertResult(rsDefault, "7", atMostInDefault, 1);
    assertResult(rsDefault, "1", atMostInDefault, 0);
    assertResult(rsDefault, "3", atMostInDefault, 0);
    assertResult(rsDefault, "5", atMostInDefault, -1);
    assertResult(rsDefault, "8", atMostInDefault, -2);
    assertResult(rsDefault, "16", atMostInDefault, -2);
    assertResult(rsDefault, "17", atMostInDefault, -3);

    ResultSet rs0 = executeQuery(atMostIn0);
    assertResult(rs0, "2", atMostIn0, 1);
    assertResult(rs0, "1", atMostIn0, 0);
    assertResult(rs0, "5", atMostIn0, -1);
    assertResult(rs0, "6", atMostIn0, -2);
    assertResult(rs0, "7", atMostIn0, -3);
    assertResult(rs0, "10", atMostIn0, -2);

    ResultSet rs2 = executeQuery(atMostIn2);
    assertResult(rs2, "3", atMostIn2, 1);
    assertResult(rs2, "8", atMostIn2, 1);
    assertResult(rs2, "1", atMostIn2, 0);
  }

  @Test
  void atMostOutOfRefRangeAllReturnValues() throws InstantiationException {
    ResultSet rsDefault = executeQuery(atMostOutDefault);
    assertResult(rsDefault, "1", atMostOutDefault, 1);
    assertResult(rsDefault, "3", atMostOutDefault, 1);
    assertResult(rsDefault, "6", atMostOutDefault, 1);
    assertResult(rsDefault, "7", atMostOutDefault, 1);
    assertResult(rsDefault, "2", atMostOutDefault, 0);
    assertResult(rsDefault, "5", atMostOutDefault, -1);
    assertResult(rsDefault, "16", atMostOutDefault, -2);
    assertResult(rsDefault, "17", atMostOutDefault, -3);

    ResultSet rs0 = executeQuery(atMostOut0);
    assertResult(rs0, "1", atMostOut0, 1);
    assertResult(rs0, "2", atMostOut0, 0);
    assertResult(rs0, "3", atMostOut0, 0);
    assertResult(rs0, "5", atMostOut0, -1);
    assertResult(rs0, "6", atMostOut0, -2);
    assertResult(rs0, "7", atMostOut0, -3);

    ResultSet rs2 = executeQuery(atMostOut2);
    assertResult(rs2, "1", atMostOut2, 1);
    assertResult(rs2, "3", atMostOut2, 1);
    assertResult(rs2, "2", atMostOut2, 0);
  }

  @Test
  void maxInRefRangeAllReturnValues() throws InstantiationException {
    ResultSet rs = executeQuery(maxIn);

    assertResult(rs, "1", maxIn, 1);
    assertResult(rs, "4", maxIn, 1);
    assertResult(rs, "13", maxIn, 1);
    assertResult(rs, "2", maxIn, 0);
    assertResult(rs, "3", maxIn, 0);
    assertResult(rs, "5", maxIn, -1);
    assertResult(rs, "6", maxIn, -2);
    assertResult(rs, "7", maxIn, -3);
    assertResult(rs, "15", maxIn, -3);
  }

  @Test
  void maxOutOfRefRangeAllReturnValues() throws InstantiationException {
    ResultSet rs = executeQuery(maxOut);

    assertResult(rs, "2", maxOut, 1);
    assertResult(rs, "3", maxOut, 1);
    assertResult(rs, "13", maxOut, 1);
    assertResult(rs, "1", maxOut, 0);
    assertResult(rs, "4", maxOut, 0);
    assertResult(rs, "5", maxOut, -1);
    assertResult(rs, "6", maxOut, -2);
    assertResult(rs, "7", maxOut, -3);
    assertResult(rs, "15", maxOut, -3);
  }

  @Test
  void minInRefRangeAllReturnValues() throws InstantiationException {
    ResultSet rs = executeQuery(minIn);

    assertResult(rs, "1", minIn, 1);
    assertResult(rs, "3", minIn, 1);
    assertResult(rs, "15", minIn, 1);
    assertResult(rs, "2", minIn, 0);
    assertResult(rs, "4", minIn, 0);
    assertResult(rs, "5", minIn, -1);
    assertResult(rs, "6", minIn, -2);
    assertResult(rs, "14", minIn, -2);
    assertResult(rs, "7", minIn, -3);
  }

  @Test
  void minOutOfRefRangeAllReturnValues() throws InstantiationException {
    ResultSet rs = executeQuery(minOut);
    assertResult(rs, "2", minOut, 1);
    assertResult(rs, "4", minOut, 1);
    assertResult(rs, "1", minOut, 0);
    assertResult(rs, "3", minOut, 0);
    assertResult(rs, "15", minOut, 0);
    assertResult(rs, "5", minOut, -1);
    assertResult(rs, "6", minOut, -2);
    assertResult(rs, "14", minOut, -2);
    assertResult(rs, "7", minOut, -3);
  }

  @Test
  void severityLowerAllReturnValues() throws InstantiationException {
    ResultSet rs = executeQuery(severityLower);

    assertResult(rs, "1", severityLower, 0); // all >= 10 (incl. 10.0)
    assertResult(
        rs,
        "3",
        severityLower,
        0); // 12, 15, 25 -> all >= 10 (25 is above upper, ignored for LOWER)
    assertResult(rs, "11", severityLower, 0); // unit conversion 0.15 g/L = 15 mg/dL >= 10
    assertResult(
        rs,
        "2",
        severityLower,
        2); // min out-of-range is 5.0 (inclusive >= 5 -> grade 2; 25.0 ignored)
    assertResult(
        rs,
        "18",
        severityLower,
        2); // 9.0 & 8.0 (inclusive >= 8) = grade 1; 7.0 (< 8, >= 5) = grade 2
    assertResult(
        rs,
        "21",
        severityLower,
        3); // 3.0 (< 5 -> grade 3) beats failed conv 7.0 (worst-case grade 2)
    assertResult(rs, "5", severityLower, -1); // no values
    assertResult(rs, "6", severityLower, -2); // missing ref
    assertResult(
        rs,
        "8",
        severityLower,
        -2); // 15.0 (grade 0) + missing ref 18.0 (worst-case grade 1 > 0 -> -2)
    assertResult(rs, "10", severityLower, -2); // missing ref (-2) + failed conv (-3) -> -2
    assertResult(rs, "7", severityLower, -3); // failed conv
    assertResult(
        rs,
        "15",
        severityLower,
        -3); // 10.0 (grade 0) + failed conv 30.0 (worst-case grade 1 > 0 -> -3)
  }

  @Test
  void severityUpperAllReturnValues() throws InstantiationException {
    ResultSet rs = executeQuery(severityUpper);

    assertResult(rs, "1", severityUpper, 0); // all <= 20 (incl. 20.0)
    assertResult(rs, "11", severityUpper, 0); // unit conversion 0.15 g/L = 15 mg/dL <= 20
    assertResult(
        rs,
        "2",
        severityUpper,
        1); // 5.0 & 9.9 ignored for UPPER; 25.0 is inclusive grade 1 (<= 25)
    assertResult(rs, "3", severityUpper, 1); // 25.0 is inclusive grade 1 (<= 25)
    assertResult(rs, "19", severityUpper, 2); // 22.0 & 25.0 = grade 1, 28.0 (> 25, <= 30) = grade 2
    assertResult(
        rs,
        "9",
        severityUpper,
        2); // 30.0 (inclusive grade 2) beats missing ref 15.0 (worst-case grade 1 <= 2)
    assertResult(
        rs,
        "20",
        severityUpper,
        3); // 35.0 (> 30 -> grade 3) beats missing ref 26.0 (worst-case grade 2 <= 3)
    assertResult(rs, "5", severityUpper, -1); // no values
    assertResult(rs, "6", severityUpper, -2); // missing ref
    assertResult(
        rs,
        "8",
        severityUpper,
        -2); // 15.0 (grade 0) + missing ref 18.0 (worst-case grade 1 > 0 -> -2)
    assertResult(rs, "10", severityUpper, -2); // missing ref (-2) + failed conv (-3) -> -2
    assertResult(rs, "7", severityUpper, -3); // failed conv
    assertResult(
        rs,
        "15",
        severityUpper,
        -3); // 10.0 (grade 0) + failed conv 30.0 (worst-case grade 2 > 0 -> -3)

    assertResults(severityUpper, severityUpperE0, "1", "11", "18");
    assertResults(severityUpper, severityUpperE1, "2", "3", "4", "13", "22");
    assertResults(severityUpper, severityUpperE2, "9", "19", "23");
    assertResults(severityUpper, severityUpperE3, "20");
    assertResults(
        severityUpper,
        severityUpperLe_2,
        "6",
        "7",
        "8",
        "10",
        "12",
        "14",
        "15",
        "16",
        "17",
        "21",
        "24");

    // Unsorted thresholds (30, 25) must produce identical results
    ResultSet rsUnsorted = executeQuery(severityUpperUnsorted);
    assertResult(rsUnsorted, "19", severityUpperUnsorted, 2);
    assertResult(rsUnsorted, "20", severityUpperUnsorted, 3);

    assertResult(
        rs,
        "24",
        severityUpper,
        -3); // 26.0 (grade 2) + missing ref 15.0 (worst-case 1 <= 2) + failed conv 35.0 (worst-case
    // 3 > 2) -> -3
  }

  @Test
  void oneSidedReferenceRanges() throws InstantiationException {
    // Encounter 12 has only IN_RANGE one-sided values; Encounter 22 has OUT_OF_RANGE one-sided
    // values
    ResultSet rsAllIn = executeQuery(allIn);
    assertResult(rsAllIn, "12", allIn, 1);
    assertResult(rsAllIn, "22", allIn, 0);

    // Evaluating ONLY lower limit on Encounter 12: 12b has NULL refLowVal and 2.0 < 20.0
    // (cannot infer >= refLowVal) -> -2
    ResultSet rsLower = executeQuery(allInLower);
    assertResult(rsLower, "12", allInLower, -2);
    assertResult(
        rsLower,
        "22",
        allInLower,
        0); // 22a (8.0 < 10.0) is OUT_OF_RANGE, 22b (22.0 >= 20.0) inferred IN_RANGE -> 0

    // Evaluating ONLY upper limit on Encounter 12: 12a has NULL refHighVal and 50.0 > 10.0
    // (cannot infer <= refHighVal) -> -2
    ResultSet rsUpper = executeQuery(allInUpper);
    assertResult(rsUpper, "12", allInUpper, -2);
    assertResult(
        rsUpper,
        "22",
        allInUpper,
        0); // 22b (22.0 > 20.0) is OUT_OF_RANGE, 22a (8.0 <= 10.0) inferred IN_RANGE -> 0
  }

  @Test
  void explicitLimitsAllFunctions() throws InstantiationException {
    // --- 2-argument functions with explicit Limit.LOWER / Limit.UPPER ---
    // Encounter 3: 12.0, 15.0, 25.0 with ref [10..20] -> all >= 10 (LOWER=IN), 25.0 > 20
    // (UPPER=OUT)
    // Encounter 12: 50.0 (ref [10..null]), 2.0 (ref [null..20]) -> one-sided IN_RANGE
    // Encounter 22: 8.0 (ref [10..null]), 22.0 (ref [null..20]) -> one-sided OUT_OF_RANGE

    ResultSet rsAllOutLower = executeQuery(allOutLower);
    assertResult(rsAllOutLower, "3", allOutLower, 0); // all >= 10 -> none out of lower
    assertResult(rsAllOutLower, "2", allOutLower, 0); // 25.0 >= 10 -> in lower -> 0
    assertResult(rsAllOutLower, "12", allOutLower, 0); // 50.0 >= 10 (in lower) -> 0
    assertResult(
        rsAllOutLower,
        "22",
        allOutLower,
        0); // 8.0 < 10 (out), 22b (22.0 >= 20) inferred IN_RANGE -> 0

    ResultSet rsAllOutUpper = executeQuery(allOutUpper);
    assertResult(rsAllOutUpper, "3", allOutUpper, 0); // 12 & 15 <= 20 -> 0
    assertResult(rsAllOutUpper, "12", allOutUpper, 0); // 2.0 <= 20 (in upper) -> 0
    assertResult(
        rsAllOutUpper,
        "22",
        allOutUpper,
        0); // 22.0 > 20 (out), 22a (8.0 <= 10) inferred IN_RANGE -> 0

    // Encounter 3: max=25.0 (in lower [>=10] -> MaxInLower=1, MaxOutLower=0)
    ResultSet rsMaxInLower = executeQuery(maxInLower);
    assertResult(rsMaxInLower, "3", maxInLower, 1);
    assertResult(rsMaxInLower, "12", maxInLower, 1); // max=50.0 >= 10 -> 1
    assertResult(
        rsMaxInLower,
        "22",
        maxInLower,
        1); // max=22.0 >= 20.0 (refHighVal) -> inferred IN_RANGE -> 1

    ResultSet rsMaxOutLower = executeQuery(maxOutLower);
    assertResult(rsMaxOutLower, "3", maxOutLower, 0);
    assertResult(rsMaxOutLower, "12", maxOutLower, 0);
    assertResult(rsMaxOutLower, "22", maxOutLower, 0); // max=22.0 >= 20.0 -> inferred IN_RANGE -> 0

    // Encounter 2: min=5.0 (in upper [<=20] -> MinInUpper=1, MinOutUpper=0)
    ResultSet rsMinInUpper = executeQuery(minInUpper);
    assertResult(rsMinInUpper, "2", minInUpper, 1);
    assertResult(rsMinInUpper, "12", minInUpper, 1); // min=2.0 <= 20 -> 1
    assertResult(
        rsMinInUpper, "22", minInUpper, 1); // min=8.0 <= 10.0 (refLowVal) -> inferred IN_RANGE -> 1

    ResultSet rsMinOutUpper = executeQuery(minOutUpper);
    assertResult(rsMinOutUpper, "2", minOutUpper, 0);
    assertResult(rsMinOutUpper, "12", minOutUpper, 0);
    assertResult(rsMinOutUpper, "22", minOutUpper, 0); // min=8.0 <= 10.0 -> inferred IN_RANGE -> 0

    // Encounter 22 (8.0 [10..null], 22.0 [null..20]):
    // UPPER: 8.0 <= 10.0 -> inferred IN_RANGE (1 hit), 22.0 > 20.0 -> OUT_OF_RANGE (1 miss)
    // LOWER: 8.0 < 10.0 -> OUT_OF_RANGE (1 miss), 22.0 >= 20.0 -> inferred IN_RANGE (1 hit)
    assertResult(executeQuery(atLeastInUpper), "2", atLeastInUpper, 1);
    assertResult(
        executeQuery(atLeastInUpper),
        "22",
        atLeastInUpper,
        1); // 8.0 <= 10.0 -> inferred IN_RANGE -> 1

    assertResult(executeQuery(atLeastOut2Lower), "2", atLeastOut2Lower, 1);
    assertResult(
        executeQuery(atLeastOut2Lower),
        "22",
        atLeastOut2Lower,
        0); // only 1 miss (8.0), 22.0 >= 20.0 is inferred IN_RANGE -> 0

    assertResult(
        executeQuery(atMostIn0Upper),
        "22",
        atMostIn0Upper,
        0); // 8.0 <= 10.0 -> 1 inferred hit > 0 -> 0
    assertResult(executeQuery(atMostIn1Upper), "2", atMostIn1Upper, 0); // 2 values <= 20 > 1 -> 0
    assertResult(
        executeQuery(atMostIn1Upper), "22", atMostIn1Upper, 1); // 1 inferred hit (8.0) <= 1 -> 1

    assertResult(executeQuery(atMostOut1Lower), "2", atMostOut1Lower, 0); // 2 values < 10 > 1 -> 0
    assertResult(
        executeQuery(atMostOut1Lower),
        "22",
        atMostOut1Lower,
        1); // 1 miss (8.0) + 1 inferred hit (22.0 >= 20.0) -> 1 miss <= 1 -> 1

    // --- Explicit Limit -> -2 (Encounter 6 without ref range & Encounter 12 non-inferable
    // one-sided) ---
    assertResult(rsAllOutLower, "6", allOutLower, -2);
    assertResult(rsAllOutUpper, "6", allOutUpper, -2);

    assertResult(
        executeQuery(maxInUpper),
        "12",
        maxInUpper,
        -2); // max=50.0 [10..null] -> cannot infer UPPER -> -2
    assertResult(executeQuery(maxOutUpper), "12", maxOutUpper, -2);
    assertResult(
        executeQuery(minInLower),
        "12",
        minInLower,
        -2); // min=2.0 [null..20] -> cannot infer LOWER -> -2
    assertResult(executeQuery(minOutLower), "12", minOutLower, -2);

    assertResult(
        executeQuery(atLeastIn2Upper),
        "12",
        atLeastIn2Upper,
        -2); // 1 hit (2.0) + 1 unknown (50.0) -> -2
    assertResult(
        executeQuery(atLeastOutLower),
        "12",
        atLeastOutLower,
        -2); // 0 misses + 1 unknown (2.0) -> -2
    assertResult(
        executeQuery(atMostIn1Upper),
        "12",
        atMostIn1Upper,
        -2); // 1 hit (2.0) + 1 unknown (50.0) > 1 -> -2
    assertResult(
        executeQuery(atMostOut0Lower),
        "12",
        atMostOut0Lower,
        -2); // 0 misses + 1 unknown (2.0) > 0 -> -2
  }

  @Test
  void invalidSecondArgumentThrowsException() throws InstantiationException {
    assertThrows(RuntimeException.class, () -> executeQuery(invalidAtLeast));
    assertThrows(RuntimeException.class, () -> executeQuery(invalidAtMost));
    assertThrows(IllegalArgumentException.class, () -> Severity.of(obs, Limit.BOTH, 10, 20));
    assertThrows(RuntimeException.class, () -> executeQuery(invalidSeverityBoth));
    assertThrows(IllegalArgumentException.class, () -> Severities.of(obs, Limit.BOTH, 10, 20));
    assertThrows(RuntimeException.class, () -> executeQuery(invalidSeveritiesBoth));
  }

  @Test
  void severitiesLowerAllReturnValues() throws InstantiationException {
    ResultSet rs = executeQuery(severitiesLower);

    assertResults(rs, "1", severitiesLower, 0); // all in range
    assertResults(rs, "3", severitiesLower, 0); // 12, 15, 25 -> all >= 10 (25 ignored for LOWER)
    assertResults(rs, "11", severitiesLower, 0); // unit conversion 0.15 g/L = 15 mg/dL -> in range
    assertResults(
        rs,
        "2",
        severitiesLower,
        0,
        1,
        2); // 5.0 (grade 2), 9.9 (grade 1), 25.0 (in lower range -> 0)
    assertResults(rs, "18", severitiesLower, 1, 2); // 9.0 & 8.0 (grade 1), 7.0 (grade 2)
    assertResults(rs, "21", severitiesLower, 3, -3); // 3.0 (grade 3) + failed conv (-3)
    assertResults(rs, "5", severitiesLower, -1); // no values
    assertResults(rs, "6", severitiesLower, -2); // missing ref
    assertResults(rs, "8", severitiesLower, 0, -2); // 15.0 (0) + missing ref (-2)
    assertResults(rs, "10", severitiesLower, -2, -3); // missing ref (-2) + failed conv (-3)
    assertResults(rs, "7", severitiesLower, -3); // failed conv
    assertResults(rs, "15", severitiesLower, 0, -3); // 10.0 (0) + failed conv (-3)
  }

  @Test
  void severitiesUpperAllReturnValues() throws InstantiationException {
    ResultSet rs = executeQuery(severitiesUpper);

    assertResults(rs, "1", severitiesUpper, 0); // all in range
    assertResults(rs, "11", severitiesUpper, 0); // unit conversion 0.15 g/L = 15 mg/dL -> in range
    assertResults(
        rs,
        "2",
        severitiesUpper,
        0,
        1); // 5.0 & 9.9 (in upper range -> 0), 25.0 (inclusive grade 1)
    assertResults(rs, "3", severitiesUpper, 0, 1); // 12.0 & 15.0 (0), 25.0 (grade 1)
    assertResults(rs, "19", severitiesUpper, 1, 2); // 22.0 & 25.0 (grade 1), 28.0 (grade 2)
    assertResults(rs, "9", severitiesUpper, 2, -2); // 30.0 (grade 2) + missing ref (-2)
    assertResults(rs, "20", severitiesUpper, 3, -2); // 35.0 (grade 3) + missing ref (-2)
    assertResults(
        rs, "23", severitiesUpper, 0, 1, 2, -2); // 15.0 (0), 22.0 (1), 28.0 (2), null (-2)
    assertResults(rs, "5", severitiesUpper, -1); // no values
    assertResults(rs, "6", severitiesUpper, -2); // missing ref
    assertResults(rs, "8", severitiesUpper, 0, -2); // 15.0 (0) + missing ref (-2)
    assertResults(rs, "10", severitiesUpper, -2, -3); // missing ref (-2) + failed conv (-3)
    assertResults(rs, "7", severitiesUpper, -3); // failed conv
    assertResults(rs, "15", severitiesUpper, 0, -3); // 10.0 (0) + failed conv (-3)

    assertResults(
        severitiesUpper,
        severitiesUpperE0,
        "1",
        "2",
        "3",
        "4",
        "8",
        "11",
        "12",
        "13",
        "15",
        "18",
        "21",
        "22",
        "23");
    assertResults(severitiesUpper, severitiesUpperE1, "2", "3", "4", "13", "19", "22", "23");
    assertResults(severitiesUpper, severitiesUpperE2, "9", "19", "23", "24");
    assertResults(severitiesUpper, severitiesUpperE3, "20");
    assertResults(
        severitiesUpper,
        severitiesUpperLe_2,
        "6",
        "7",
        "8",
        "9",
        "10",
        "12",
        "14",
        "15",
        "16",
        "17",
        "20",
        "21",
        "23",
        "24");

    // Unsorted thresholds (30, 25) must produce identical results
    ResultSet rsUnsorted = executeQuery(severitiesUpperUnsorted);
    assertResults(rsUnsorted, "19", severitiesUpperUnsorted, 1, 2);
    assertResults(rsUnsorted, "23", severitiesUpperUnsorted, 0, 1, 2, -2);

    assertResults(
        rs,
        "24",
        severitiesUpper,
        2,
        -2,
        -3); // 26.0 (grade 2) + missing ref (-2) + failed conv (-3)
  }

  private ResultSet executeQuery(Phenotype target) throws InstantiationException {
    Que q = new Que(CONFIG, obs, target).pro(target);
    return q.executeSqlFromResources(
            "INTERPOLAR_DB_2/db.sql", "INTERPOLAR_DB_2/ref_range_functions.sql")
        .execute();
  }

  private void assertResults(Phenotype phe, Phenotype restr, String... expectedSubjects)
      throws InstantiationException {
    ResultSet rs =
        new Que(CONFIG, obs, phe, restr)
            .inc(restr)
            .executeSqlFromResources(
                "INTERPOLAR_DB_2/db.sql", "INTERPOLAR_DB_2/ref_range_functions.sql")
            .execute();
    assertEquals(Set.of(expectedSubjects), rs.getSubjectIds());
  }

  private void assertResults(ResultSet rs, String subjectId, Phenotype phe, Integer... expected) {
    List<Value> values = rs.getPhenotypes(subjectId).get(phe.getId()).getValues(null);
    Set<Integer> actualSet =
        values.stream().map(v -> Values.getNumberValue(v).intValue()).collect(Collectors.toSet());
    assertEquals(
        Set.of(expected), actualSet, "Mismatch for " + phe.getId() + " on encounter " + subjectId);
  }

  private void assertResult(ResultSet rs, String subjectId, Phenotype phe, int expected) {
    List<Value> values = rs.getPhenotypes(subjectId).get(phe.getId()).getValues(null);
    assertEquals(1, values.size(), "Expected single value for " + phe.getId() + " on " + subjectId);
    assertEquals(
        expected,
        Values.getNumberValue(values.get(0)).intValue(),
        "Mismatch for " + phe.getId() + " on encounter " + subjectId);
  }
}
