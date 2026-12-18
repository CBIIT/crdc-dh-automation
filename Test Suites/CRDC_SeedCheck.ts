<?xml version="1.0" encoding="UTF-8"?>
<TestSuiteEntity>
   <description>Seed-verification (not a reseed). After ENVIRONMENT_SEED_CHECKLIST.md on the target profile (e.g. CRDC_Dev), run this to confirm Hub fixtures exist. EnableAllPermissions first. Cases are canaries for list-filter rows, institutions, default/CV/3839/3140/ATS/API studies, Explorer 3026, and headers — not the full Regression. Map failures to checklist section 10. Skip EmailNotifications (Gmail). Do not include TC13 (creates studies) or CRDCDH-3138 TC27 (requires a clean CV study).</description>
   <name>CRDC_SeedCheck</name>
   <tag>seed</tag>
   <isRerun>false</isRerun>
   <mailRecipient></mailRecipient>
   <maxConcurrentInstances>1</maxConcurrentInstances>
   <numberOfRerun>0</numberOfRerun>
   <orchestration>CLASSIC</orchestration>
   <pageLoadTimeout>30</pageLoadTimeout>
   <pageLoadTimeoutDefault>true</pageLoadTimeoutDefault>
   <rerunFailedTestCasesOnly>false</rerunFailedTestCasesOnly>
   <rerunImmediately>false</rerunImmediately>
   <testSuiteGuid>fba3c11c-27fd-4ab0-81fd-26bd0eae5f44</testSuiteGuid>
   <testCaseLink>
      <guid>fb1c5ad1-9a2b-43d5-95a2-27f083752b97</guid>
      <isReuseDriver>false</isReuseDriver>
      <isRun>true</isRun>
      <testCaseId>Test Cases/CRDC/SuiteSetup/EnableAllPermissions</testCaseId>
      <usingDataBindingAtTestSuiteLevel>true</usingDataBindingAtTestSuiteLevel>
   </testCaseLink>
   <testCaseLink>
      <guid>41fb9b98-fbd9-463b-b20c-54922c993ebb</guid>
      <isReuseDriver>false</isReuseDriver>
      <isRun>true</isRun>
      <testCaseId>Test Cases/CRDC/AuxiliaryTests/TC08_ManageStudiesListAndFilter</testCaseId>
      <usingDataBindingAtTestSuiteLevel>true</usingDataBindingAtTestSuiteLevel>
   </testCaseLink>
   <testCaseLink>
      <guid>60f6835a-4c3f-406f-b730-6a650fa6e0d8</guid>
      <isReuseDriver>false</isReuseDriver>
      <isRun>true</isRun>
      <testCaseId>Test Cases/CRDC/AuxiliaryTests/TC09_ManageProgramsListAndFilter</testCaseId>
      <usingDataBindingAtTestSuiteLevel>true</usingDataBindingAtTestSuiteLevel>
   </testCaseLink>
   <testCaseLink>
      <guid>c50e4f64-a4e0-4061-9b53-06667674e97d</guid>
      <isReuseDriver>false</isReuseDriver>
      <isRun>true</isRun>
      <testCaseId>Test Cases/CRDC/AuxiliaryTests/CRDCDH-3913/TC01_CRDCDH-3913_ManageStudiesCsvExport</testCaseId>
      <usingDataBindingAtTestSuiteLevel>true</usingDataBindingAtTestSuiteLevel>
   </testCaseLink>
   <testCaseLink>
      <guid>9b6fabde-67dc-4313-8993-c8618e4bda14</guid>
      <isReuseDriver>false</isReuseDriver>
      <isRun>true</isRun>
      <testCaseId>Test Cases/CRDC/AuxiliaryTests/TC10_DataSubmissionsListAndFilter</testCaseId>
      <usingDataBindingAtTestSuiteLevel>true</usingDataBindingAtTestSuiteLevel>
   </testCaseLink>
   <testCaseLink>
      <guid>098d7330-cddc-4ec2-8707-07fce9f1e101</guid>
      <isReuseDriver>false</isReuseDriver>
      <isRun>true</isRun>
      <testCaseId>Test Cases/CRDC/AuxiliaryTests/TC12_SubmissionRequestsListAndFilter</testCaseId>
      <usingDataBindingAtTestSuiteLevel>true</usingDataBindingAtTestSuiteLevel>
   </testCaseLink>
   <testCaseLink>
      <guid>23c4bd88-aa72-4c3d-a1a3-562f42f8e8a0</guid>
      <isReuseDriver>false</isReuseDriver>
      <isRun>true</isRun>
      <testCaseId>Test Cases/CRDC/AuxiliaryTests/TC04_PaginationVerification</testCaseId>
      <usingDataBindingAtTestSuiteLevel>true</usingDataBindingAtTestSuiteLevel>
   </testCaseLink>
   <testCaseLink>
      <guid>9a00e744-62cf-454a-922e-e47fe2044983</guid>
      <isReuseDriver>false</isReuseDriver>
      <isRun>true</isRun>
      <testCaseId>Test Cases/CRDC/Pbac/TC09_CRDC-PbacCheckedPermissions-Submitter</testCaseId>
      <usingDataBindingAtTestSuiteLevel>true</usingDataBindingAtTestSuiteLevel>
   </testCaseLink>
   <testCaseLink>
      <guid>1ae7bf77-ac8e-406d-a766-3f2cb0cdea99</guid>
      <isReuseDriver>false</isReuseDriver>
      <isRun>true</isRun>
      <testCaseId>Test Cases/CRDC/SubmissionRequest/CRDCDH-332/TC01_CRDC_Submission_Request-AllFields</testCaseId>
      <usingDataBindingAtTestSuiteLevel>true</usingDataBindingAtTestSuiteLevel>
   </testCaseLink>
   <testCaseLink>
      <guid>ac70ef91-91d5-4375-ad24-672afb6a03f4</guid>
      <isReuseDriver>false</isReuseDriver>
      <isRun>true</isRun>
      <testCaseId>Test Cases/CRDC/DataSubmissions/GC/CRDCDH-697/TC01_CRDC-VerifyDataSubmissionHeaders</testCaseId>
      <usingDataBindingAtTestSuiteLevel>true</usingDataBindingAtTestSuiteLevel>
   </testCaseLink>
   <testCaseLink>
      <guid>7ad95cc9-a8db-4ecc-b1f1-66eefe60c3ef</guid>
      <isReuseDriver>false</isReuseDriver>
      <isRun>true</isRun>
      <testCaseId>Test Cases/CRDC/DataSubmissions/ICDC/CRDCDH-699-ICDC/TC36_CRDC-699-RequiredRelatedPropertyMissingICDC</testCaseId>
      <usingDataBindingAtTestSuiteLevel>true</usingDataBindingAtTestSuiteLevel>
   </testCaseLink>
   <testCaseLink>
      <guid>657b2b6e-a7a7-475c-af5d-fe227b7ab789</guid>
      <isReuseDriver>false</isReuseDriver>
      <isRun>true</isRun>
      <testCaseId>Test Cases/CRDC/DataSubmissions/CTDC/CRDCDH-699-CTDC/TC101_CRDC-699-VerifyValidationResultsLongFormErrorsCTDC</testCaseId>
      <usingDataBindingAtTestSuiteLevel>true</usingDataBindingAtTestSuiteLevel>
   </testCaseLink>
   <testCaseLink>
      <guid>9884f176-e445-4d73-893c-ec2f25123a1a</guid>
      <isReuseDriver>false</isReuseDriver>
      <isRun>true</isRun>
      <testCaseId>Test Cases/CRDC/DataSubmissions/GC/CRDCDH-3026/TC201_VerifyDataExplorerMetadataView</testCaseId>
      <usingDataBindingAtTestSuiteLevel>true</usingDataBindingAtTestSuiteLevel>
   </testCaseLink>
   <testCaseLink>
      <guid>1b87851d-862d-4b14-94ff-49bca640c715</guid>
      <isReuseDriver>false</isReuseDriver>
      <isRun>true</isRun>
      <testCaseId>Test Cases/CRDC/DataSubmissions/GC/CRDCDH-3026/TC202_VerifyDataExplorerStudyListVsMongo</testCaseId>
      <usingDataBindingAtTestSuiteLevel>true</usingDataBindingAtTestSuiteLevel>
   </testCaseLink>
   <testCaseLink>
      <guid>3264cf06-417e-4f5e-9a83-a3c8ca8f9ccf</guid>
      <isReuseDriver>false</isReuseDriver>
      <isRun>true</isRun>
      <testCaseId>Test Cases/CRDC/DataSubmissions/GC/CRDCDH-3140/TC01_CRDCDH-3140_ValidDbGaPMatch</testCaseId>
      <usingDataBindingAtTestSuiteLevel>true</usingDataBindingAtTestSuiteLevel>
   </testCaseLink>
   <testCaseLink>
      <guid>c1939933-4b56-47fa-8136-924fc0c636bf</guid>
      <isReuseDriver>false</isReuseDriver>
      <isRun>true</isRun>
      <testCaseId>Test Cases/CRDC/DataSubmissions/GC/CRDCDH-3140/TC02_CRDCDH-3140_ValidDbGaPWithSuffix</testCaseId>
      <usingDataBindingAtTestSuiteLevel>true</usingDataBindingAtTestSuiteLevel>
   </testCaseLink>
   <testCaseLink>
      <guid>3f864b48-ae2c-4bbd-980d-c6cecf7f4f5b</guid>
      <isReuseDriver>false</isReuseDriver>
      <isRun>true</isRun>
      <testCaseId>Test Cases/CRDC/DataSubmissions/GC/CRDCDH-3140/TC03_CRDCDH-3140_MismatchDbGaPID</testCaseId>
      <usingDataBindingAtTestSuiteLevel>true</usingDataBindingAtTestSuiteLevel>
   </testCaseLink>
   <testCaseLink>
      <guid>85b8deff-538e-4a92-8bef-43d14eaa20fb</guid>
      <isReuseDriver>false</isReuseDriver>
      <isRun>true</isRun>
      <testCaseId>Test Cases/CRDC/DataSubmissions/GC/CRDCDH-3839/TC01_CRDCDH-3839_SRF-AutoPopulate-ProgramStudy</testCaseId>
      <usingDataBindingAtTestSuiteLevel>true</usingDataBindingAtTestSuiteLevel>
   </testCaseLink>
   <testCaseLink>
      <guid>c1ed1dfd-115b-455b-bc56-04524bee384c</guid>
      <isReuseDriver>false</isReuseDriver>
      <isRun>true</isRun>
      <testCaseId>Test Cases/CRDC/DataSubmissions/ICDC/CRDCDH-3839/TC02_CRDCDH-3839_SRF-AutoPopulate-ProgramStudy</testCaseId>
      <usingDataBindingAtTestSuiteLevel>true</usingDataBindingAtTestSuiteLevel>
   </testCaseLink>
   <testCaseLink>
      <guid>4db0fb56-a359-46ef-80af-6c8cb02697e0</guid>
      <isReuseDriver>false</isReuseDriver>
      <isRun>true</isRun>
      <testCaseId>Test Cases/CRDC/DataSubmissions/CTDC/CRDCDH-3839/TC03_CRDCDH-3839_SRF-AutoPopulate-ProgramStudy</testCaseId>
      <usingDataBindingAtTestSuiteLevel>true</usingDataBindingAtTestSuiteLevel>
   </testCaseLink>
   <testCaseLink>
      <guid>cf9956fb-7255-4bf3-afac-0c365a4580e5</guid>
      <isReuseDriver>false</isReuseDriver>
      <isRun>true</isRun>
      <testCaseId>Test Cases/CRDC/API/CRDCDH-1526/TC01_CreateSubmissionAndUpload</testCaseId>
      <usingDataBindingAtTestSuiteLevel>true</usingDataBindingAtTestSuiteLevel>
   </testCaseLink>
   <testCaseLink>
      <guid>4c2b6f0e-5489-46d2-8b45-269d610ca6d8</guid>
      <isReuseDriver>false</isReuseDriver>
      <isRun>true</isRun>
      <testCaseId>Test Cases/CRDC/API/CRDCDH-1551/TC01_DownloadCliAndConfig</testCaseId>
      <usingDataBindingAtTestSuiteLevel>true</usingDataBindingAtTestSuiteLevel>
   </testCaseLink>
   <testCaseLink>
      <guid>85230a12-a8f1-44fd-b256-b34632c0b8ed</guid>
      <isReuseDriver>false</isReuseDriver>
      <isRun>true</isRun>
      <testCaseId>Test Cases/CRDC/API/CRDCDH-1551/TC02_GetSubmissionNodes</testCaseId>
      <usingDataBindingAtTestSuiteLevel>true</usingDataBindingAtTestSuiteLevel>
   </testCaseLink>
   <testCaseLink>
      <guid>7bf223b6-0be3-4608-b432-53e6c0678de3</guid>
      <isReuseDriver>false</isReuseDriver>
      <isRun>true</isRun>
      <testCaseId>Test Cases/CRDC/DataSubmissions/GC/CRDCDH-1163/TC17_CRDC-1163-DCPValidationAfterSubmissionSubmittedDataFiles</testCaseId>
      <usingDataBindingAtTestSuiteLevel>true</usingDataBindingAtTestSuiteLevel>
   </testCaseLink>
   <testCaseLink>
      <guid>21d00ab5-3d39-459e-8001-7223009d4be4</guid>
      <isReuseDriver>false</isReuseDriver>
      <isRun>true</isRun>
      <testCaseId>Test Cases/CRDC/DataSubmissions/GC/CRDCDH-1051/TC25_CRDC-VerifyDcpCrossValidation</testCaseId>
      <usingDataBindingAtTestSuiteLevel>true</usingDataBindingAtTestSuiteLevel>
   </testCaseLink>
   <testCaseLink>
      <guid>d53a189e-042a-4015-bd75-04b7934a4192</guid>
      <isReuseDriver>false</isReuseDriver>
      <isRun>true</isRun>
      <testCaseId>Test Cases/CRDC/DataSubmissions/ICDC/CRDCDH-1051-ICDC/TC39_CRDC-VerifyCrossValidationICDC</testCaseId>
      <usingDataBindingAtTestSuiteLevel>true</usingDataBindingAtTestSuiteLevel>
   </testCaseLink>
   <testCaseLink>
      <guid>8831fd43-d93c-4fc2-9a46-46806be006d8</guid>
      <isReuseDriver>false</isReuseDriver>
      <isRun>true</isRun>
      <testCaseId>Test Cases/CRDC/DataSubmissions/CTDC/CRDCDH-1051-CTDC/TC38_CRDC-VerifyCrossValidationCTDC</testCaseId>
      <usingDataBindingAtTestSuiteLevel>true</usingDataBindingAtTestSuiteLevel>
   </testCaseLink>
</TestSuiteEntity>
