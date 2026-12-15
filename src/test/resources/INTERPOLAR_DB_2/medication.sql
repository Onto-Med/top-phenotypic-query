INSERT INTO db2dataprocessor_out.v_patient_last_version (pat_id, pat_birthdate, pat_gender)
VALUES ('HOSP-0011', '2001-01-01', 'male'),
       ('HOSP-0012', '2001-01-01', 'female'),
       ('HOSP-0013', '1951-01-01', 'male'),
       ('HOSP-0014', '1951-01-01', 'female'),
       ('HOSP-0015', '1951-01-01', 'male'),

       ('HOSP-0021', '2002-01-01', 'male'),
       ('HOSP-0022', '2002-01-01', 'female'),
       ('HOSP-0023', '1952-01-01', 'male'),
       ('HOSP-0024', '1952-01-01', 'female'),
       ('HOSP-0025', '1952-01-01', 'male'),

       ('HOSP-0031', '2003-01-01', 'male'),
       ('HOSP-0032', '2003-01-01', 'female'),
       ('HOSP-0033', '1953-01-01', 'male'),
       ('HOSP-0034', '1953-01-01', 'female'),
       ('HOSP-0035', '1953-01-01', 'male'),

       ('HOSP-0004', '1940-01-03', 'male');

INSERT INTO db2dataprocessor_out.v_encounter_last_version (enc_id, enc_patient_ref, enc_class_code, enc_period_start,
                              enc_period_end, enc_age_at_admission)
VALUES ('HOSP-0011-E-1', 'Patient/HOSP-0011', 'IMP', '2017-01-01', '2017-02-01', 18),
       ('HOSP-0012-E-1', 'Patient/HOSP-0012', 'IMP', '2017-01-01', '2017-02-01', 18),
       ('HOSP-0013-E-1', 'Patient/HOSP-0013', 'IMP', '2017-01-01', '2017-02-01', 18),
       ('HOSP-0014-E-1', 'Patient/HOSP-0014', 'IMP', '2017-01-01', '2017-02-01', 18),
       ('HOSP-0015-E-1', 'Patient/HOSP-0015', 'IMP', '2017-01-01', '2017-02-01', 18),
       ('HOSP-0021-E-1', 'Patient/HOSP-0021', 'IMP', '2017-01-01', '2017-02-01', 18),
       ('HOSP-0022-E-1', 'Patient/HOSP-0022', 'IMP', '2017-01-01', '2017-02-01', 18),
       ('HOSP-0023-E-1', 'Patient/HOSP-0023', 'IMP', '2017-01-01', '2017-02-01', 18),
       ('HOSP-0024-E-1', 'Patient/HOSP-0024', 'IMP', '2017-01-01', '2017-02-01', 18),
       ('HOSP-0025-E-1', 'Patient/HOSP-0025', 'IMP', '2017-01-01', '2017-02-01', 18),
       ('HOSP-0031-E-1', 'Patient/HOSP-0031', 'IMP', '2017-01-01', '2017-02-01', 18),
       ('HOSP-0032-E-1', 'Patient/HOSP-0032', 'IMP', '2017-01-01', '2017-02-01', 18),
       ('HOSP-0033-E-1', 'Patient/HOSP-0033', 'IMP', '2017-01-01', '2017-02-01', 18),
       ('HOSP-0034-E-1', 'Patient/HOSP-0034', 'IMP', '2017-01-01', '2017-02-01', 18),
       ('HOSP-0035-E-1', 'Patient/HOSP-0035', 'IMP', '2017-01-01', '2017-02-01', 18),
       ('HOSP-0004-E-1', 'Patient/HOSP-0004', 'IMP', '2017-01-01', '2017-02-01', 18);

INSERT INTO db2dataprocessor_out.v_medicationadministration_last_version (medadm_id, medadm_encounter_calculated_ref, medadm_patient_ref,
                                             medadm_effectivedatetime, medadm_effectiveperiod_start, medadm_effectiveperiod_end,
                                                             medadm_medication_system, medadm_medication_code)
VALUES ('HOSP-0011-E-1-MA-1', 'Encounter/HOSP-0011-E-1', 'Patient/HOSP-0011', '2020-01-01', null, null, 'http://fhir.de/CodeSystem/bfarm/atc', 'atc1'),
       ('HOSP-0012-E-1-MA-1', 'Encounter/HOSP-0012-E-1', 'Patient/HOSP-0012', '2020-01-01', null, null, 'http://fhir.de/CodeSystem/bfarm/atc', 'atc1'),
       ('HOSP-0013-E-1-MA-1', 'Encounter/HOSP-0013-E-1', 'Patient/HOSP-0013', '2020-01-01', null, null, 'http://fhir.de/CodeSystem/bfarm/atc', 'atc1'),
       ('HOSP-0014-E-1-MA-1', 'Encounter/HOSP-0014-E-1', 'Patient/HOSP-0014', '2020-01-01', null, null, 'http://fhir.de/CodeSystem/bfarm/atc', 'atc1'),
       ('HOSP-0015-E-1-MA-1', 'Encounter/HOSP-0015-E-1', 'Patient/HOSP-0015', '2019-01-01', null, null, 'http://fhir.de/CodeSystem/bfarm/atc', 'atc1'),
       ('HOSP-0004-E-1-MA-1', 'Encounter/HOSP-0004-E-1', 'Patient/HOSP-0004', '2021-01-01', null, null, 'http://fhir.de/CodeSystem/bfarm/atc', 'atc2');

INSERT INTO db2dataprocessor_out.v_medicationrequest_last_version (medreq_id, medreq_encounter_calculated_ref, medreq_patient_ref,
                                      medreq_authoredon, medreq_medication_system, medreq_medication_code)
VALUES ('HOSP-0021-E-1-MR-1', 'Encounter/HOSP-0021-E-1', 'Patient/HOSP-0021', '2020-01-01', 'http://fhir.de/CodeSystem/bfarm/atc', 'atc1'),
       ('HOSP-0022-E-1-MR-1', 'Encounter/HOSP-0022-E-1', 'Patient/HOSP-0022', '2020-01-01', 'http://fhir.de/CodeSystem/bfarm/atc', 'atc1'),
       ('HOSP-0023-E-1-MR-1', 'Encounter/HOSP-0023-E-1', 'Patient/HOSP-0023', '2020-01-01', 'http://fhir.de/CodeSystem/bfarm/atc', 'atc1'),
       ('HOSP-0024-E-1-MR-1', 'Encounter/HOSP-0024-E-1', 'Patient/HOSP-0024', '2020-01-01', 'http://fhir.de/CodeSystem/bfarm/atc', 'atc1'),
       ('HOSP-0025-E-1-MR-1', 'Encounter/HOSP-0025-E-1', 'Patient/HOSP-0025', '2019-01-01', 'http://fhir.de/CodeSystem/bfarm/atc', 'atc1');

INSERT INTO db2dataprocessor_out.v_medicationstatement_last_version (medstat_id, medstat_encounter_calculated_ref, medstat_patient_ref,
            medstat_effectivedatetime, medstat_effectiveperiod_start, medstat_effectiveperiod_end, medstat_medication_system, medstat_medication_code)
VALUES ('HOSP-0031-E-1-MS-1', 'Encounter/HOSP-0031-E-1', 'Patient/HOSP-0031', '2020-01-01', null, null, 'http://fhir.de/CodeSystem/bfarm/atc', 'atc1'),
       ('HOSP-0032-E-1-MS-1', 'Encounter/HOSP-0032-E-1', 'Patient/HOSP-0032', '2020-01-01', null, null, 'http://fhir.de/CodeSystem/bfarm/atc', 'atc1'),
       ('HOSP-0033-E-1-MS-1', 'Encounter/HOSP-0033-E-1', 'Patient/HOSP-0033', '2020-01-01', null, null, 'http://fhir.de/CodeSystem/bfarm/atc', 'atc1'),
       ('HOSP-0034-E-1-MS-1', 'Encounter/HOSP-0034-E-1', 'Patient/HOSP-0034', '2020-01-01', null, null, 'http://fhir.de/CodeSystem/bfarm/atc', 'atc1'),
       ('HOSP-0035-E-1-MS-1', 'Encounter/HOSP-0035-E-1', 'Patient/HOSP-0035', '2019-01-01', null, null, 'http://fhir.de/CodeSystem/bfarm/atc', 'atc1');
       
UPDATE db2dataprocessor_out.v_medicationadministration_last_version
SET medadm_medication_system = NULL,
    medadm_medication_code = NULL,
    medadm_medicationcodeableconcept_system = 'http://fhir.de/CodeSystem/bfarm/atc',
    medadm_medicationcodeableconcept_code = 'atc1'
WHERE medadm_encounter_calculated_ref = 'Encounter/HOSP-0013-E-1';

UPDATE db2dataprocessor_out.v_medicationrequest_last_version
SET medreq_medication_system = 'urn:other',
    medreq_medication_code = '',
    medreq_medicationcodeableconcept_system = 'http://fhir.de/CodeSystem/bfarm/atc',
    medreq_medicationcodeableconcept_code = 'atc1'
WHERE medreq_encounter_calculated_ref = 'Encounter/HOSP-0023-E-1';

UPDATE db2dataprocessor_out.v_medicationstatement_last_version
SET medstat_medication_system = NULL,
    medstat_medication_code = 'different',
    medstat_medicationcodeableconcept_system = 'http://fhir.de/CodeSystem/bfarm/atc',
    medstat_medicationcodeableconcept_code = 'atc1'
WHERE medstat_encounter_calculated_ref = 'Encounter/HOSP-0033-E-1';

-- A complete enriched pair takes precedence over a matching direct pair.
UPDATE db2dataprocessor_out.v_medicationadministration_last_version
SET medadm_effectivedatetime = '2020-06-01',
    medadm_medicationcodeableconcept_system = 'http://fhir.de/CodeSystem/bfarm/atc',
    medadm_medicationcodeableconcept_code = 'atc1'
WHERE medadm_encounter_calculated_ref = 'Encounter/HOSP-0004-E-1';

-- A direct code cannot borrow the system from an incomplete enriched pair.
INSERT INTO db2dataprocessor_out.v_medicationadministration_last_version (
    medadm_id, medadm_encounter_calculated_ref, medadm_patient_ref, medadm_effectivedatetime,
    medadm_medication_system, medadm_medicationcodeableconcept_code)
VALUES ('HOSP-0004-E-1-MA-2', 'Encounter/HOSP-0004-E-1', 'Patient/HOSP-0004', '2020-06-01',
        'http://fhir.de/CodeSystem/bfarm/atc', 'atc1');