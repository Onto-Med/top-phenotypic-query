package care.smith.top.top_phenotypic_query.tests.INTERPOLAR_DB_2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import module java.base;

import care.smith.top.model.ItemType;
import care.smith.top.model.Phenotype;
import care.smith.top.model.Value;
import care.smith.top.top_phenotypic_query.c2reasoner.functions.ref_range.AllInRefRange;
import care.smith.top.top_phenotypic_query.c2reasoner.functions.ref_range.AllOutOfRefRange;
import care.smith.top.top_phenotypic_query.c2reasoner.functions.ref_range.AtLeastInRefRange;
import care.smith.top.top_phenotypic_query.c2reasoner.functions.ref_range.AtLeastOutOfRefRange;
import care.smith.top.top_phenotypic_query.c2reasoner.functions.ref_range.AtMostInRefRange;
import care.smith.top.top_phenotypic_query.c2reasoner.functions.ref_range.AtMostOutOfRefRange;
import care.smith.top.top_phenotypic_query.c2reasoner.functions.ref_range.MaxInRefRange;
import care.smith.top.top_phenotypic_query.c2reasoner.functions.ref_range.MaxOutOfRefRange;
import care.smith.top.top_phenotypic_query.c2reasoner.functions.ref_range.MinInRefRange;
import care.smith.top.top_phenotypic_query.c2reasoner.functions.ref_range.MinOutOfRefRange;
import care.smith.top.top_phenotypic_query.result.ResultSet;
import care.smith.top.top_phenotypic_query.util.Values;
import care.smith.top.top_phenotypic_query.util.builder.Phe;
import care.smith.top.top_phenotypic_query.util.builder.Que;
import org.junit.jupiter.api.Test;

public class RefRangeFunctionsTest {

  private static final String CONFIG = "config/Interpolar_Adapter_Test.yml";

  private static final Phenotype obs =
      new Phe("obs", "http://loinc.org", "123").itemType(ItemType.OBSERVATION).number().get();

  private static final Phenotype allIn = new Phe("allIn").expression(AllInRefRange.of(obs)).get();
  private static final Phenotype allOut =
      new Phe("allOut").expression(AllOutOfRefRange.of(obs)).get();

  private static final Phenotype atLeastInDefault =
      new Phe("atLeastInDefault").expression(AtLeastInRefRange.of(obs)).get();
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
  void invalidSecondArgumentThrowsException() throws InstantiationException {
    Phenotype invalidAtLeast =
        new Phe("invalidAtLeast").expression(AtLeastInRefRange.of(obs, 0)).get();
    Phenotype invalidAtMost =
        new Phe("invalidAtMost").expression(AtMostInRefRange.of(obs, -1)).get();
    assertThrows(RuntimeException.class, () -> executeQuery(invalidAtLeast));
    assertThrows(RuntimeException.class, () -> executeQuery(invalidAtMost));
  }

  private ResultSet executeQuery(Phenotype target) throws InstantiationException {
    Que q = new Que(CONFIG, obs, target).pro(target);
    return q.executeSqlFromResources(
            "INTERPOLAR_DB_2/db.sql", "INTERPOLAR_DB_2/ref_range_functions.sql")
        .execute();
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
