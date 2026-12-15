INSERT INTO db2dataprocessor_out.v_patient_last_version (pat_id, pat_birthdate, pat_gender)
VALUES ('1', '1990-01-01', 'male');

INSERT INTO db2dataprocessor_out.v_encounter_last_version (
  enc_id, enc_patient_ref, enc_class_code, enc_period_start,
  enc_period_end, enc_type_code, enc_age_at_admission
)
VALUES
  ('1',  'Patient/1', 'IMP', '2023-01-01', '2023-01-10', 'einrichtungskontakt', 33),
  ('2',  'Patient/1', 'IMP', '2023-02-01', '2023-02-10', 'einrichtungskontakt', 33),
  ('3',  'Patient/1', 'IMP', '2023-03-01', '2023-03-10', 'einrichtungskontakt', 33),
  ('4',  'Patient/1', 'IMP', '2023-04-01', '2023-04-10', 'einrichtungskontakt', 33),
  ('5',  'Patient/1', 'IMP', '2023-05-01', '2023-05-10', 'einrichtungskontakt', 33),
  ('6',  'Patient/1', 'IMP', '2023-06-01', '2023-06-10', 'einrichtungskontakt', 33),
  ('7',  'Patient/1', 'IMP', '2023-07-01', '2023-07-10', 'einrichtungskontakt', 33),
  ('8',  'Patient/1', 'IMP', '2023-08-01', '2023-08-10', 'einrichtungskontakt', 33),
  ('9',  'Patient/1', 'IMP', '2023-09-01', '2023-09-10', 'einrichtungskontakt', 33),
  ('10', 'Patient/1', 'IMP', '2023-10-01', '2023-10-10', 'einrichtungskontakt', 33),
  ('11', 'Patient/1', 'IMP', '2023-11-01', '2023-11-10', 'einrichtungskontakt', 33),
  ('12', 'Patient/1', 'IMP', '2023-12-01', '2023-12-10', 'einrichtungskontakt', 33),
  ('13', 'Patient/1', 'IMP', '2024-01-01', '2024-01-10', 'einrichtungskontakt', 33),
  ('14', 'Patient/1', 'IMP', '2024-02-01', '2024-02-10', 'einrichtungskontakt', 33),
  ('15', 'Patient/1', 'IMP', '2024-03-01', '2024-03-10', 'einrichtungskontakt', 33),
  ('16', 'Patient/1', 'IMP', '2024-04-01', '2024-04-10', 'einrichtungskontakt', 33),
  ('17', 'Patient/1', 'IMP', '2024-05-01', '2024-05-10', 'einrichtungskontakt', 33),
  ('18', 'Patient/1', 'IMP', '2024-06-01', '2024-06-10', 'einrichtungskontakt', 33),
  ('19', 'Patient/1', 'IMP', '2024-07-01', '2024-07-10', 'einrichtungskontakt', 33),
  ('20', 'Patient/1', 'IMP', '2024-08-01', '2024-08-10', 'einrichtungskontakt', 33),
  ('21', 'Patient/1', 'IMP', '2024-09-01', '2024-09-10', 'einrichtungskontakt', 33),
  ('22', 'Patient/1', 'IMP', '2024-10-01', '2024-10-10', 'einrichtungskontakt', 33),
  ('23', 'Patient/1', 'IMP', '2024-10-01', '2024-10-10', 'einrichtungskontakt', 33),
  ('24', 'Patient/1', 'IMP', '2024-12-01', '2024-12-10', 'einrichtungskontakt', 33);
  
  

INSERT INTO db2dataprocessor_out.v_observation_last_version (
  obs_id, obs_encounter_calculated_ref, obs_patient_ref, analysis_loinc_code,
  obs_effectivedatetime, analysis_value, analysis_unit, analysis_value_status,
  obs_referencerange_low_value, obs_referencerange_low_code,
  obs_referencerange_high_value, obs_referencerange_high_code,
  obs_referencerange_type_code, obs_valuequantity_value, obs_valuequantity_code
)
VALUES
  -- Encounter 1: All 3 values IN_RANGE (incl. exact lower=10 & upper=20 boundaries)
  ('1a', 'Encounter/1', 'Patient/1', '123', '2023-01-02', 10.0, 'mg/dL', 'already_reference_unit', 10.0, 'mg/dL', 20.0, 'mg/dL', 'normal', 10.0, 'mg/dL'),
  ('1b', 'Encounter/1', 'Patient/1', '123', '2023-01-03', 15.0, 'mg/dL', 'already_reference_unit', 10.0, 'mg/dL', 20.0, 'mg/dL', 'normal', 15.0, 'mg/dL'),
  ('1c', 'Encounter/1', 'Patient/1', '123', '2023-01-04', 20.0, 'mg/dL', 'already_reference_unit', 10.0, 'mg/dL', 20.0, 'mg/dL', 'normal', 20.0, 'mg/dL'),

  -- Encounter 2: All 3 values OUT_OF_RANGE (below low=10 and above high=20)
  ('2a', 'Encounter/2', 'Patient/1', '123', '2023-02-02',  5.0, 'mg/dL', 'already_reference_unit', 10.0, 'mg/dL', 20.0, 'mg/dL', 'normal',  5.0, 'mg/dL'),
  ('2b', 'Encounter/2', 'Patient/1', '123', '2023-02-03',  9.9, 'mg/dL', 'already_reference_unit', 10.0, 'mg/dL', 20.0, 'mg/dL', 'normal',  9.9, 'mg/dL'),
  ('2c', 'Encounter/2', 'Patient/1', '123', '2023-02-04', 25.0, 'mg/dL', 'already_reference_unit', 10.0, 'mg/dL', 20.0, 'mg/dL', 'normal', 25.0, 'mg/dL'),

  -- Encounter 3: Mixed (2 IN_RANGE, 1 OUT_OF_RANGE [25 -> max is out, min is in])
  ('3a', 'Encounter/3', 'Patient/1', '123', '2023-03-02', 12.0, 'mg/dL', 'already_reference_unit', 10.0, 'mg/dL', 20.0, 'mg/dL', 'normal', 12.0, 'mg/dL'),
  ('3b', 'Encounter/3', 'Patient/1', '123', '2023-03-03', 15.0, 'mg/dL', 'already_reference_unit', 10.0, 'mg/dL', 20.0, 'mg/dL', 'normal', 15.0, 'mg/dL'),
  ('3c', 'Encounter/3', 'Patient/1', '123', '2023-03-04', 25.0, 'mg/dL', 'already_reference_unit', 10.0, 'mg/dL', 20.0, 'mg/dL', 'normal', 25.0, 'mg/dL'),

  -- Encounter 4: Mixed with varying ref ranges (5.0 is OUT [<5], 6.0 is IN [<=6 -> max is in, min is out])
  ('4a', 'Encounter/4', 'Patient/1', '123', '2023-04-02',  5.0, 'mg/dL', 'already_reference_unit',  1.0, 'mg/dL',  4.9, 'mg/dL', 'normal',  5.0, 'mg/dL'),
  ('4b', 'Encounter/4', 'Patient/1', '123', '2023-04-03',  6.0, 'mg/dL', 'already_reference_unit',  1.0, 'mg/dL',  6.0, 'mg/dL', 'normal',  6.0, 'mg/dL'),

  -- Encounter 5: No observations at all -> returns -1
  -- (no rows for Encounter/5)

  -- Encounter 6: Single observation WITHOUT reference range -> returns -2
  ('6a', 'Encounter/6', 'Patient/1', '123', '2023-06-02', 15.0, 'mg/dL', 'already_reference_unit', NULL, NULL, NULL, NULL, NULL, 15.0, 'mg/dL'),

  -- Encounter 7: Single observation WITH incompatible unit (orig='kg', ref='mg/dL') -> returns -3
  ('7a', 'Encounter/7', 'Patient/1', '123', '2023-07-02', 15.0, 'mg/dL', 'already_reference_unit', 10.0, 'mg/dL', 20.0, 'mg/dL', 'normal', 15.0, 'kg'),

  -- Encounter 8: 1 IN_RANGE + 1 MISSING_REF -> AtLeastIn(1)=1, AllIn=-2, AtLeastIn(2)=-2, AtMostIn(1)=-2, AtMostIn(2)=1
  ('8a', 'Encounter/8', 'Patient/1', '123', '2023-08-02', 15.0, 'mg/dL', 'already_reference_unit', 10.0, 'mg/dL', 20.0, 'mg/dL', 'normal', 15.0, 'mg/dL'),
  ('8b', 'Encounter/8', 'Patient/1', '123', '2023-08-03', 18.0, 'mg/dL', 'already_reference_unit', NULL, NULL, NULL, NULL, NULL, 18.0, 'mg/dL'),

  -- Encounter 9: 1 MISSING_REF + 1 OUT_OF_RANGE -> AllIn=0 (miss beats -2), AtLeastOut(1)=1, AllOut=-2
  ('9a', 'Encounter/9', 'Patient/1', '123', '2023-09-02', 15.0, 'mg/dL', 'already_reference_unit', NULL, NULL, NULL, NULL, NULL, 15.0, 'mg/dL'),
  ('9b', 'Encounter/9', 'Patient/1', '123', '2023-09-03', 30.0, 'mg/dL', 'already_reference_unit', 10.0, 'mg/dL', 20.0, 'mg/dL', 'normal', 30.0, 'mg/dL'),

  -- Encounter 10: 1 FAILED_CONV + 1 MISSING_REF -> priority check (-2 beats -3)
  ('10a', 'Encounter/10', 'Patient/1', '123', '2023-10-02', 15.0, 'mg/dL', 'already_reference_unit', 10.0, 'mg/dL', 20.0, 'mg/dL', 'normal', 15.0, 'kg'),
  ('10b', 'Encounter/10', 'Patient/1', '123', '2023-10-03', 16.0, 'mg/dL', 'already_reference_unit', NULL, NULL, NULL, NULL, NULL, 16.0, 'mg/dL'),

  -- Encounter 11: Unit conversion in RefRange (orig=0.15 g/L = 15 mg/dL, ref=10..20 mg/dL -> IN_RANGE)
  ('11a', 'Encounter/11', 'Patient/1', '123', '2023-11-02', 15.0, 'mg/dL', 'converted', 10.0, 'mg/dL', 20.0, 'mg/dL', 'normal', 0.15, 'g/L'),

  -- Encounter 12: One-sided reference ranges (low-only >= 10, high-only <= 20 -> both IN_RANGE;
  -- opposite-direction checks cannot be inferred because 50.0 > 10 and 2.0 < 20 -> -2)
  ('12a', 'Encounter/12', 'Patient/1', '123', '2023-12-02', 50.0, 'mg/dL', 'already_reference_unit', 10.0, 'mg/dL', NULL, NULL, 'normal', 50.0, 'mg/dL'),
  ('12b', 'Encounter/12', 'Patient/1', '123', '2023-12-03',  2.0, 'mg/dL', 'already_reference_unit', NULL, NULL, 20.0, 'mg/dL', 'normal',  2.0, 'mg/dL'),

  -- Encounter 13: Tie at Max (both 20.0: one IN_RANGE [10..20], one OUT_OF_RANGE [10..15] -> MaxIn=1 AND MaxOut=1)
  ('13a', 'Encounter/13', 'Patient/1', '123', '2024-01-02', 20.0, 'mg/dL', 'already_reference_unit', 10.0, 'mg/dL', 20.0, 'mg/dL', 'normal', 20.0, 'mg/dL'),
  ('13b', 'Encounter/13', 'Patient/1', '123', '2024-01-03', 20.0, 'mg/dL', 'already_reference_unit', 10.0, 'mg/dL', 15.0, 'mg/dL', 'normal', 20.0, 'mg/dL'),

  -- Encounter 14: Tie at Min (both 5.0: one MISSING_REF, one FAILED_CONV -> MinIn=-2, MinOut=-2)
  ('14a', 'Encounter/14', 'Patient/1', '123', '2024-02-02',  5.0, 'mg/dL', 'already_reference_unit', NULL, NULL, NULL, NULL, NULL,  5.0, 'mg/dL'),
  ('14b', 'Encounter/14', 'Patient/1', '123', '2024-02-03',  5.0, 'mg/dL', 'already_reference_unit',  1.0, 'mg/dL', 10.0, 'mg/dL', 'normal',  5.0, 'kg'),

  -- Encounter 15: Single FAILED_CONV at Max -> MaxIn=-3, MaxOut=-3
  ('15a', 'Encounter/15', 'Patient/1', '123', '2024-03-02', 10.0, 'mg/dL', 'already_reference_unit',  1.0, 'mg/dL', 20.0, 'mg/dL', 'normal', 10.0, 'mg/dL'),
  ('15b', 'Encounter/15', 'Patient/1', '123', '2024-03-03', 30.0, 'mg/dL', 'already_reference_unit',  1.0, 'mg/dL', 20.0, 'mg/dL', 'normal', 30.0, 'kg'),

  -- Encounter 16: 2 values WITHOUT reference range (tests AtMost...(default=1) -> -2)
  ('16a', 'Encounter/16', 'Patient/1', '123', '2024-04-02', 12.0, 'mg/dL', 'already_reference_unit', NULL, NULL, NULL, NULL, NULL, 12.0, 'mg/dL'),
  ('16b', 'Encounter/16', 'Patient/1', '123', '2024-04-03', 14.0, 'mg/dL', 'already_reference_unit', NULL, NULL, NULL, NULL, NULL, 14.0, 'mg/dL'),

  -- Encounter 17: 2 values WITH failed unit conversion (tests AtMost...(default=1) -> -3)
  ('17a', 'Encounter/17', 'Patient/1', '123', '2024-05-02', 12.0, 'mg/dL', 'already_reference_unit', 10.0, 'mg/dL', 20.0, 'mg/dL', 'normal', 12.0, 'kg'),
  ('17b', 'Encounter/17', 'Patient/1', '123', '2024-05-03', 14.0, 'mg/dL', 'already_reference_unit', 10.0, 'mg/dL', 20.0, 'mg/dL', 'normal', 14.0, 'kg'),
 
  -- Encounter 18: Severity LOWER grades 1 & 2 (ref=10..20, thresholds=8, 5 -> 9.0=grade 1, 8.0=grade 1 [inclusive], 7.0=grade 2)
  ('18a', 'Encounter/18', 'Patient/1', '123', '2024-06-02',  9.0, 'mg/dL', 'already_reference_unit', 10.0, 'mg/dL', 20.0, 'mg/dL', 'normal',  9.0, 'mg/dL'),
  ('18b', 'Encounter/18', 'Patient/1', '123', '2024-06-03',  8.0, 'mg/dL', 'already_reference_unit', 10.0, 'mg/dL', 20.0, 'mg/dL', 'normal',  8.0, 'mg/dL'),
  ('18c', 'Encounter/18', 'Patient/1', '123', '2024-06-04',  7.0, 'mg/dL', 'already_reference_unit', 10.0, 'mg/dL', 20.0, 'mg/dL', 'normal',  7.0, 'mg/dL'),

  -- Encounter 19: Severity UPPER grades 1 & 2 (ref=10..20, thresholds=25, 30 -> 22.0=grade 1, 25.0=grade 1 [inclusive], 28.0=grade 2)
  ('19a', 'Encounter/19', 'Patient/1', '123', '2024-07-02', 22.0, 'mg/dL', 'already_reference_unit', 10.0, 'mg/dL', 20.0, 'mg/dL', 'normal', 22.0, 'mg/dL'),
  ('19b', 'Encounter/19', 'Patient/1', '123', '2024-07-03', 25.0, 'mg/dL', 'already_reference_unit', 10.0, 'mg/dL', 20.0, 'mg/dL', 'normal', 25.0, 'mg/dL'),
  ('19c', 'Encounter/19', 'Patient/1', '123', '2024-07-04', 28.0, 'mg/dL', 'already_reference_unit', 10.0, 'mg/dL', 20.0, 'mg/dL', 'normal', 28.0, 'mg/dL'),

  -- Encounter 20: Severity UPPER decidable despite MISSING_REF (35.0=grade 3 [>30], 26.0 with NULL ref has worst-case grade 2 <= 3 -> returns 3)
  ('20a', 'Encounter/20', 'Patient/1', '123', '2024-08-02', 35.0, 'mg/dL', 'already_reference_unit', 10.0, 'mg/dL', 20.0, 'mg/dL', 'normal', 35.0, 'mg/dL'),
  ('20b', 'Encounter/20', 'Patient/1', '123', '2024-08-03', 26.0, 'mg/dL', 'already_reference_unit', NULL, NULL, NULL, NULL, NULL, 26.0, 'mg/dL'),

  -- Encounter 21: Severity LOWER decidable despite FAILED_CONV (3.0=grade 3 [<5], 7.0 with 'kg' has worst-case grade 2 <= 3 -> returns 3)
  ('21a', 'Encounter/21', 'Patient/1', '123', '2024-09-02',  3.0, 'mg/dL', 'already_reference_unit', 10.0, 'mg/dL', 20.0, 'mg/dL', 'normal',  3.0, 'mg/dL'),
  ('21b', 'Encounter/21', 'Patient/1', '123', '2024-09-03',  7.0, 'mg/dL', 'already_reference_unit', 10.0, 'mg/dL', 20.0, 'mg/dL', 'normal',  7.0, 'kg'),

  -- Encounter 22: One-sided reference ranges with OUT_OF_RANGE values (8.0 < 10 -> OUT for LOWER,
  -- inferred IN_RANGE for UPPER [8.0 <= 10]; 22.0 > 20 -> OUT for UPPER, inferred IN_RANGE for LOWER [22.0 >= 20])
  ('22a', 'Encounter/22', 'Patient/1', '123', '2024-10-02',  8.0, 'mg/dL', 'already_reference_unit', 10.0, 'mg/dL', NULL, NULL, 'normal',  8.0, 'mg/dL'),
  ('22b', 'Encounter/22', 'Patient/1', '123', '2024-10-03', 22.0, 'mg/dL', 'already_reference_unit', NULL, NULL, 20.0, 'mg/dL', 'normal', 22.0, 'mg/dL'),
  
    -- Encounter 23: Severities mixed case (0=IN_RANGE [15.0], grade 1 [22.0], grade 2 [28.0], missing ref [-2])
  ('23a', 'Encounter/23', 'Patient/1', '123', '2024-11-02', 15.0, 'mg/dL', 'already_reference_unit', 10.0, 'mg/dL', 20.0, 'mg/dL', 'normal', 15.0, 'mg/dL'),
  ('23b', 'Encounter/23', 'Patient/1', '123', '2024-11-03', 22.0, 'mg/dL', 'already_reference_unit', 10.0, 'mg/dL', 20.0, 'mg/dL', 'normal', 22.0, 'mg/dL'),
  ('23c', 'Encounter/23', 'Patient/1', '123', '2024-11-04', 28.0, 'mg/dL', 'already_reference_unit', 10.0, 'mg/dL', 20.0, 'mg/dL', 'normal', 28.0, 'mg/dL'),
  ('23d', 'Encounter/23', 'Patient/1', '123', '2024-11-05', 18.0, 'mg/dL', 'already_reference_unit', NULL, NULL, NULL, NULL, NULL, 18.0, 'mg/dL'),
  
  -- In INSERT INTO db2dataprocessor_out.v_observation_last_version ergänzt:
  -- Encounter 24: Severity UPPER mixed errors (-2 benign + -3 critical vs. confirmed grade 2):
  -- 26.0 (ref=10..20) -> confirmed grade 2 (> 25, <= 30)
  -- 15.0 (NULL ref, -2) -> worst-case grade 1 (<= 25, harmless since <= 2)
  -- 35.0 ('kg', -3) -> worst-case grade 3 (> 30, exceeds 2 -> must report -3, not -2)
  ('24a', 'Encounter/24', 'Patient/1', '123', '2024-12-02', 26.0, 'mg/dL', 'already_reference_unit', 10.0, 'mg/dL', 20.0, 'mg/dL', 'normal', 26.0, 'mg/dL'),
  ('24b', 'Encounter/24', 'Patient/1', '123', '2024-12-03', 15.0, 'mg/dL', 'already_reference_unit', NULL, NULL, NULL, NULL, NULL, 15.0, 'mg/dL'),
  ('24c', 'Encounter/24', 'Patient/1', '123', '2024-12-04', 35.0, 'mg/dL', 'already_reference_unit', 10.0, 'mg/dL', 20.0, 'mg/dL', 'normal', 35.0, 'kg');
  
  
  
