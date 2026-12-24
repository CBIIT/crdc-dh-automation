# CRDC email notification verification

Katalon UI tests live under `Test Cases/CRDC/NotificationEmails/`: **SR/** (submit, cancel, reject, approve, inquire, reopen, conditional approve, pending cleared), **DS/** (create/submit through complete, config change, PV request), **Miscellaneous/** (Request Access and similar), and **VerifyNotificationEmails** in the parent folder. Test case numbers are per folder (DS TC01–TC08, SR TC01–TC16, and so on).

This is a **two-step pipeline**. Katalon only drives the UI and writes expected rows. Python only judges Gmail later. Neither talks to the other at runtime.

## 1. Catalog (source of truth)

`InputFiles/CRDC/PBACPermissions.xlsx` → sheet **Permissions**, the email-notification rows (`Submission Request Emails`, `Data Submission Emails`, and Miscellaneous Request Access / Account Disabled). Katalon sees it as Data File `CRDC/Pbac/Permissions`.

Catalog columns on those rows: **Trigger**, **Expected email subject**, **Name in body**, **Expected body contains**. Other permission rows leave them blank. Recipient is not on this sheet; each `logEmails` call passes `toRole` (To:), each `logBccEmails` call passes `bccRole` (Bcc), and each `logCcEmails` call passes `ccRole` (Cc). `logEmailsMustNotArrive` / `logBccEmailsMustNotArrive` use the same catalog subject lookup with Recipient kind **MustNot** / **MustNotBcc** (Gmail judge Passes when a successful search finds that mail absent; API errors Fail).

One PBAC checkbox that sends more than one template packs Triggers, subjects, and body snippets with ` | ` (same token count). `logEmails` matches one token and uses the subject and body snippet at the same index. Every logged Trigger has a unique **Expected body contains** snippet. Other permission rows leave the email columns blank; a blank snippet means Verify does not require extra body text (Name-in-body still applies).

| Trigger | Name in body | Typical `toRole` on the test |
|---|---|---|
| SR Submit | FALSE | Submitter (or User if that account owns the SR) |
| SR Available for Review | TRUE | Fedlead |
| SR Reject / SR Approve / SR Inquire (packed on **When review decision made**) | TRUE | Submitter (or User) |
| SR Cancel / SR Restore (packed on **When canceled/restored**) | TRUE | Submitter (or User) |
| SR Reopen | TRUE | Submitter (or User) |
| SR Conditional Model (**Pending on model update**) | TRUE | Submitter (or User) |
| SR Conditional dbGaP (**Pending on dbGaPID**) | TRUE | Submitter (or User) |
| SR Conditional Image (**Pending on image de-identification**) | TRUE | Submitter (or User) |
| SR Pending Cleared (**When conditionally approved**) | TRUE | Submitter (or User) |
| DS Create | TRUE | Dcp |
| DS Submit | TRUE | Submitter |
| DS Cancel | TRUE | Submitter |
| DS Withdraw | TRUE | Dcp |
| DS Release | TRUE | Dcp |
| DS Reject | TRUE | Submitter |
| DS Complete | TRUE | Submitter |
| DS Config Change | FALSE | AlternateSubmitter (To); prior Submitter Cc |
| DS PV Request | FALSE | Dcp (Cc Fedlead, Admin) |
| Request Access | TRUE | Admin |
| Account Disabled | TRUE | Admin, Fedlead, Dcp, Submitter, User (one case, five rows) |

Tests do not hardcode expected subjects or body snippets. Fill Trigger on a Permissions email row to include it in `logEmails`. Leave Trigger blank on the `access:request` permission row (the Request Access button). Do not add extra Permissions rows for extra templates; pack tokens on the existing checkbox row, or fill Trigger / subject / **Expected body contains** on the matching existing row. Packed examples: **When review decision made** (`SR Reject | SR Approve | SR Inquire`) and **When canceled/restored** (`SR Cancel | SR Restore`). Conditional-approve bodies live on the three `pending_*` rows; the cleared template lives on **When conditionally approved**. One mail goes To: the Submitter (optional BCC). Unique study titles keep Gmail rows apart when the subject is the same as `SR Approve`. Clean approve uses `look forward to supporting your study` so a pending-condition Decision mail cannot Pass an `SR Approve` row.

SR and DS cases call `logBccEmails(..., 'FedleadBcc')` after each `logEmails` except **SR Available for Review** (To: Fedlead; **DcpBcc** and **AdminBcc** are still logged), **DS Create**, and **DS PV Request** (Fedlead and Admin are **Cc**, via `logCcEmails` `FedleadCc` / `AdminCc`; no Bcc on those). They also call `logBccEmails(..., 'DcpBcc')` after those same actions, plus Available for Review, except **DS Create**, **DS Withdraw**, **DS Release**, and **DS PV Request** (DCP is already To on those). **DS Config Change** logs To on the new submitter (`AlternateSubmitterEmail`, QA option 2), `SubmitterCc` on the prior automation submitter, plus Fedlead, DCP, and Admin Bcc. **DS PV Request** logs Fedlead and Admin **Cc** only (same `FedleadCc` / `AdminCc` as DS Create). They call `logBccEmails(..., 'AdminBcc')` after every SR/DS trigger we log except **DS Create** and **DS PV Request** (AdminCc instead), including Available for Review, Withdraw, Release, and Config Change. **Request Access** and **Account Disabled** stay To-only. `pbac.fedlead@gmail.com`, `vincentnihtestfour@gmail.com`, and `pbacmaster@gmail.com` already have all SR/DS notification checkboxes on (manual CRDC setup; tests do not call `EnableAllPermissions` on these users).

## 2. TC01 — Submitter submits an SR

Each SR script runs the steps itself and keeps the values for `logEmails` in variables:

1. `SubmissionRequest.startSubmissionRequest()`, then `fillSubmissionRequestAllSections(...)`.
2. `srId = SubmissionRequest.getApplicationIdFromUrl()` (application UUID) and `studyName = SubmissionRequest.lastEnteredStudyTitle` (unique study title), read while still on the form URL.
3. `WebUIUtils.waitUntilEnabledOrStop(Submit-Btn, 30, 'SR Submit')`, then `SubmissionRequest.clickSubmitButton()`.

Only then:

`logEmails('SR Submit', 'Submitter', srId, studyName, 'Submitter')`

`logBccEmails('SR Submit', 'Submitter', srId, studyName, 'FedleadBcc')`

`logBccEmails('SR Submit', 'Submitter', srId, studyName, 'DcpBcc')`
`logBccEmails('SR Submit', 'Submitter', srId, studyName, 'AdminBcc')`

`logEmails('SR Available for Review', 'Submitter', srId, studyName, 'Fedlead')`

`logBccEmails('SR Available for Review', 'Submitter', srId, studyName, 'DcpBcc')`
`logBccEmails('SR Available for Review', 'Submitter', srId, studyName, 'AdminBcc')`

If Submit never enables, the case **stops** and **no checklist rows** are written. Submit sends two To: mails, so this case calls `logEmails` twice. Available for Review is To: Fedlead (no Fedlead Bcc) and Bcc: DCP and Admin.

## 3. TC02 — Submitter creates and submits a DS

Each DS script runs the steps itself and keeps the values for `logEmails` in variables:

1. `clickTab` Data Submissions, `DataSubmissions.createDataSubmission('New', 'Metadata Only', 'GC', 'ATS - AutoTest-Study')`, open the DS, wait for the loading icon to go.
2. `dsId = DataSubmissions.getSubmissionIdFromUploadActivityUrl()` (submission UUID) and `dsName = DataSubmissions.expectedSubmissionName` (DS display name).
3. `Pbac.prepareUniqueMetadataAndUpload(program.tsv)`, `DataSubmissions.clickValidateButton()`, then `DataSubmissions.submitDataSubmission()` (Submit only after it is enabled or stop, Yes, wait until status is Submitted or stop).

Only then:

`logEmails('DS Create', 'Submitter', dsId, dsName, 'Dcp')` then `logCcEmails('DS Create', 'Submitter', dsId, dsName, 'FedleadCc')` then `logCcEmails('DS Create', 'Submitter', dsId, dsName, 'AdminCc')`

`logEmails('DS Submit', 'Submitter', dsId, dsName, 'Submitter')` then `logBccEmails('DS Submit', 'Submitter', dsId, dsName, 'FedleadBcc')` then `logBccEmails('DS Submit', 'Submitter', dsId, dsName, 'DcpBcc')` then `logBccEmails('DS Submit', 'Submitter', dsId, dsName, 'AdminBcc')`

Same rule: fail before log. No DcpBcc on Create (DCP is already To). CRDCDH-2614: Create is To DCP, Cc Fedlead and Admin, no Bcc. Submit still uses Bcc.

## 4. TC03 — Submitter cancels a DS

TC02 steps 1–2, then `DataSubmissions.cancelDataSubmission()` (Cancel only after it is enabled or stop, Yes, wait until status is Canceled or stop). No upload or submit.

Only then:

`logEmails('DS Cancel', 'Submitter', dsId, dsName, 'Submitter')`

`logBccEmails('DS Cancel', 'Submitter', dsId, dsName, 'FedleadBcc')`

`logBccEmails('DS Cancel', 'Submitter', dsId, dsName, 'DcpBcc')`
`logBccEmails('DS Cancel', 'Submitter', dsId, dsName, 'AdminBcc')`

To is the Submitter. Creating still sends the DCP create mail; this case does not log `DS Create`.

## 5. TC04 — Submitter withdraws a DS

TC02 steps 1–3, then `DataSubmissions.withdrawDataSubmission()` (Withdraw only after it is enabled or stop, Yes, wait until status is Withdrawn or stop).

Only then:

`logEmails('DS Withdraw', 'Submitter', dsId, dsName, 'Dcp')`

`logBccEmails('DS Withdraw', 'Submitter', dsId, dsName, 'FedleadBcc')`

`logBccEmails('DS Withdraw', 'Submitter', dsId, dsName, 'AdminBcc')`

To is DCP. No DcpBcc (DCP is already To). AdminBcc is logged. Submit still sends create/submit mail; this case does not log `DS Create` or `DS Submit`.

## 6. TC05 — DCP releases a DS

TC02 steps 1–3 as Submitter → `Login.switchUser('Dcp')` → `DataSubmissions.releaseDataSubmission(dsId)` (open the DS, wait until status is Submitted, `clickCrossValidateButton`, `clickTab` Release, `clickTab` Yes, wait until status is Released).

Only then:

`logEmails('DS Release', 'Dcp', dsId, dsName, 'Dcp')`

`logBccEmails('DS Release', 'Dcp', dsId, dsName, 'FedleadBcc')`

`logBccEmails('DS Release', 'Dcp', dsId, dsName, 'AdminBcc')`

To is DCP. No DcpBcc (DCP is already To). AdminBcc is logged. Submit still sends create/submit mail; this case does not log `DS Create` or `DS Submit`.

## 7. TC06 — DCP rejects a DS

TC02 steps 1–3 as Submitter → `Login.switchUser('Dcp')` → `DataSubmissions.rejectDataSubmission(dsId)` (open the DS, wait until status is Submitted, `clickTab` Reject, comment `Rejecting`, Confirm to Reject, wait until status is Rejected).

Only then:

`logEmails('DS Reject', 'Dcp', dsId, dsName, 'Submitter')`

`logBccEmails('DS Reject', 'Dcp', dsId, dsName, 'FedleadBcc')`

`logBccEmails('DS Reject', 'Dcp', dsId, dsName, 'DcpBcc')`
`logBccEmails('DS Reject', 'Dcp', dsId, dsName, 'AdminBcc')`

To is the Submitter. Submit still sends create/submit mail; this case does not log `DS Create` or `DS Submit`.

## 8. DS TC06 — DCP completes a DS

TC02 steps 1–3 as Submitter → `Login.switchUser('Dcp')` → `DataSubmissions.releaseDataSubmission(dsId)` → `DataSubmissions.completeDataSubmission()` (`clickTab` Complete, `clickTab` Yes, wait until status is Completed).

Only then:

`logEmails('DS Complete', 'Dcp', dsId, dsName, 'Submitter')`

`logBccEmails('DS Complete', 'Dcp', dsId, dsName, 'FedleadBcc')`

`logBccEmails('DS Complete', 'Dcp', dsId, dsName, 'DcpBcc')`
`logBccEmails('DS Complete', 'Dcp', dsId, dsName, 'AdminBcc')`

To is the Submitter. Submit and Release still send mail; this case does not log `DS Create`, `DS Submit`, or `DS Release`.

## 9. DS TC07 — DCP changes submitter (config change)

Submitter creates one DS → `Login.switchUser('Dcp')` → open upload activity → `DataSubmissions.updateSubmitterName()`.

Only then:

`logEmails('DS Config Change', 'Dcp', dsId, dsName, 'AlternateSubmitter')`

`logCcEmails('DS Config Change', 'Dcp', dsId, dsName, 'SubmitterCc')`

`logBccEmails('DS Config Change', 'Dcp', dsId, dsName, 'FedleadBcc')`

`logBccEmails('DS Config Change', 'Dcp', dsId, dsName, 'DcpBcc')`
`logBccEmails('DS Config Change', 'Dcp', dsId, dsName, 'AdminBcc')`

To is the newly assigned submitter (`AlternateSubmitterEmail` on **CRDC_QA**, must match `SubmitterDd-Option-2`). Cc is the prior submitter (`SubmitterEmail`). Create may still send DCP create mail; this case does not log `DS Create`.

## 10. DS TC08 — Submitter requests a new PV

Submitter creates one DS, uploads metadata (`TC09_SubmitterRquestNew-PV`), validates, then `DataSubmissions.requestNewPermissibleValue(...)`.

Only then:

`logEmails('DS PV Request', 'Submitter', dsId, dsName, 'Dcp')`

`logCcEmails('DS PV Request', 'Submitter', dsId, dsName, 'FedleadCc')`
`logCcEmails('DS PV Request', 'Submitter', dsId, dsName, 'AdminCc')`

To is DCP. Fedlead and Admin are Cc (not Bcc). No DcpCc (DCP is already To).

## 11. Miscellaneous TC01 — User requests access

Login User → `Pbac.submitAccessRequest()` (Profile → Request Access, Institution `AutoTest-Institution`, study `AutoTest-Study`, unique Additional Info, native Submit). Stops if the dialog does not close.

Only then:

`logEmails('Request Access', 'User', created.id, created.name, 'Admin')`

To is Admin. Entity type is **Misc**. `created.id` and `created.name` are the Additional Info token. Admin’s Request Access email checkbox is already on by default; this case does not turn permissions on. Request Access stays To-only (no `logBccEmails`).

## 12. TC09 — Submitter cancels and restores an In Progress SR

TC01 steps 1–2, then `SubmissionRequest.cancelSubmissionRequestButton()`, then `SubmissionRequest.restoreSubmissionRequest(studyName)` (list, Status Canceled plus study, Restore icon, reason, Confirm). Does **not** Submit.

Only then:

`logEmails('SR Cancel', 'Submitter', srId, studyName, 'Submitter')`

`logBccEmails('SR Cancel', 'Submitter', srId, studyName, 'FedleadBcc')`

`logBccEmails('SR Cancel', 'Submitter', srId, studyName, 'DcpBcc')`
`logBccEmails('SR Cancel', 'Submitter', srId, studyName, 'AdminBcc')`

`logEmails('SR Restore', 'Submitter', srId, studyName, 'Submitter')`

`logBccEmails('SR Restore', 'Submitter', srId, studyName, 'FedleadBcc')`

`logBccEmails('SR Restore', 'Submitter', srId, studyName, 'DcpBcc')`
`logBccEmails('SR Restore', 'Submitter', srId, studyName, 'AdminBcc')`

To is the Submitter (`toRole`). Cancel and Restore share one PBAC checkbox; this case logs both packed tokens.

## 13. TC10 — Fedlead rejects an SR

TC01 steps 1–3 as Submitter → `Login.switchUser('Fedlead')` → `SubmissionRequest.rejectSubmissionRequest(studyName)`.

Only then:

`logEmails('SR Reject', 'Fedlead', srId, studyName, 'Submitter')`

`logBccEmails('SR Reject', 'Fedlead', srId, studyName, 'FedleadBcc')`

`logBccEmails('SR Reject', 'Fedlead', srId, studyName, 'DcpBcc')`
`logBccEmails('SR Reject', 'Fedlead', srId, studyName, 'AdminBcc')`

To is the Submitter. `logBccEmails` writes **Recipient kind** = Bcc rows for `FedleadBccEmail`, `DcpBccEmail`, and `AdminBccEmail` (CRDC_QA only). Verify searches each mailbox; the address must not be in To or Cc. Submit still sends TC01 mail; this case does not log `SR Submit`.

## 14. TC11 — Fedlead approves and reopens an SR

TC01 steps 1–3 as Submitter → `Login.switchUser('Fedlead')` → `SubmissionRequest.approveSubmissionRequest(studyName)` (no pending-condition checkboxes) → `logEmails('SR Approve', ...)` → `SubmissionRequest.reopenApprovedSubmissionRequest(studyName)` (list, Status Approved plus study, Reopen, Confirm without changing Owner).

Then:

`logEmails('SR Approve', 'Fedlead', srId, studyName, 'Submitter')`

`logBccEmails('SR Approve', 'Fedlead', srId, studyName, 'FedleadBcc')`

`logBccEmails('SR Approve', 'Fedlead', srId, studyName, 'DcpBcc')`
`logBccEmails('SR Approve', 'Fedlead', srId, studyName, 'AdminBcc')`

`logEmails('SR Reopen', 'Fedlead', srId, studyName, 'Submitter')`

`logBccEmails('SR Reopen', 'Fedlead', srId, studyName, 'FedleadBcc')`

`logBccEmails('SR Reopen', 'Fedlead', srId, studyName, 'DcpBcc')`
`logBccEmails('SR Reopen', 'Fedlead', srId, studyName, 'AdminBcc')`

Approve is logged before Reopen so a missing Reopen button still leaves the approve checklist rows. To is the Submitter for both. Approve and Reopen are separate PBAC checkboxes; this case logs both. Inquire Resume does not send the reopen mail. Submit mail is not logged here.

## 15. TC05 — Fedlead Return request to user (inquire mail must not arrive)

TC01 steps 1–3 as Submitter → `Login.switchUser('Fedlead')` → `SubmissionRequest.inquireSubmissionRequest(studyName)` (CRDCDH-4007 confirm-only Return request to user).

Only then:

`logEmailsMustNotArrive('SR Inquire', 'Fedlead', srId, studyName, 'Submitter')`

`logBccEmailsMustNotArrive('SR Inquire', 'Fedlead', srId, studyName, 'FedleadBcc')`

`logBccEmailsMustNotArrive('SR Inquire', 'Fedlead', srId, studyName, 'DcpBcc')`
`logBccEmailsMustNotArrive('SR Inquire', 'Fedlead', srId, studyName, 'AdminBcc')`

Recipient kind is **MustNot** (To mailbox) and **MustNotBcc** (Fedlead/DCP/Admin inboxes). Verify Passes when `CRDC Submission Request: Additional Information Needed` plus the unique study Name is **absent**. Catalog still has the SR Inquire token for subject lookup. Submit mail is not logged here.

## 16. TC13 — Conditional approve (data model) and clear pending

TC01 steps 1–3 as Submitter (Open access so dbGaP/GPA do not fire) → `Login.switchUser('Fedlead')` → `SubmissionRequest.approveSubmissionRequestWithModelChangePending(studyName)` (Approve dialog, check Require Data Model changes, comment, Confirm) → `logEmails('SR Conditional Model', ...)` → `Login.switchUser('Admin')` → `ManageStudies.navigateToManageStudies()` → `editExistingStudy(studyName, [pendingConditions: [false]])`.

Then:

`logEmails('SR Conditional Model', 'Fedlead', srId, studyName, 'Submitter')`

`logBccEmails('SR Conditional Model', 'Fedlead', srId, studyName, 'FedleadBcc')`

`logBccEmails('SR Conditional Model', 'Fedlead', srId, studyName, 'DcpBcc')`
`logBccEmails('SR Conditional Model', 'Fedlead', srId, studyName, 'AdminBcc')`

`logEmails('SR Pending Cleared', 'Admin', srId, studyName, 'Submitter')`

`logBccEmails('SR Pending Cleared', 'Admin', srId, studyName, 'FedleadBcc')`

`logBccEmails('SR Pending Cleared', 'Admin', srId, studyName, 'DcpBcc')`
`logBccEmails('SR Pending Cleared', 'Admin', srId, studyName, 'AdminBcc')`

Model pending is logged before the Admin clear so a missing study-edit still leaves the model checklist rows. To is the Submitter for both. Catalog rows **Pending on model update** and **When conditionally approved**. Same Decision subject as `SR Approve`; unique study title keeps Gmail rows apart. Do not log `SR Approve` for this study. TC11 stays a clean approve. Submit mail is not logged here.

## 17. TC14 — Fedlead conditionally approves an SR (missing dbGaP)

TC01 steps 1–3 as Submitter with `fillSubmissionRequestAllSections(..., 'Controlled', 'No', ...)` → `Login.switchUser('Fedlead')` → `SubmissionRequest.approveSubmissionRequest(studyName)` (no pending-condition checkboxes).

Only then:

`logEmails('SR Conditional dbGaP', 'Fedlead', srId, studyName, 'Submitter')`

`logBccEmails('SR Conditional dbGaP', 'Fedlead', srId, studyName, 'FedleadBcc')`

`logBccEmails('SR Conditional dbGaP', 'Fedlead', srId, studyName, 'DcpBcc')`
`logBccEmails('SR Conditional dbGaP', 'Fedlead', srId, studyName, 'AdminBcc')`

To is the Submitter. Catalog row **Pending on dbGaPID**. Controlled with an empty GPA name may send the multi-condition template; the dbGaP sentence is still in that body. Submit mail is not logged here.

## 18. TC15 — Fedlead conditionally approves an SR (image de-identification pending)

TC01 steps 1–3 as Submitter (Open access) → `Login.switchUser('Fedlead')` → `SubmissionRequest.approveSubmissionRequestWithImageDeidPending(studyName)` (Approve dialog, check image de-identification, comment, Confirm).

Only then:

`logEmails('SR Conditional Image', 'Fedlead', srId, studyName, 'Submitter')`

`logBccEmails('SR Conditional Image', 'Fedlead', srId, studyName, 'FedleadBcc')`

`logBccEmails('SR Conditional Image', 'Fedlead', srId, studyName, 'DcpBcc')`
`logBccEmails('SR Conditional Image', 'Fedlead', srId, studyName, 'AdminBcc')`

To is the Submitter. Catalog row **Pending on image de-identification**. Submit mail is not logged here.

## 19. TC16 — User submits an SR

Same as TC01 with `loginToCrdcOtp('User')`.

`logEmails('SR Submit', 'User', srId, studyName, 'User')`

`logBccEmails('SR Submit', 'User', srId, studyName, 'FedleadBcc')`

`logBccEmails('SR Submit', 'User', srId, studyName, 'DcpBcc')`
`logBccEmails('SR Submit', 'User', srId, studyName, 'AdminBcc')`

`logEmails('SR Available for Review', 'User', srId, studyName, 'Fedlead')`

`logBccEmails('SR Available for Review', 'User', srId, studyName, 'DcpBcc')`
`logBccEmails('SR Available for Review', 'User', srId, studyName, 'AdminBcc')`

To is User for Received and Fedlead for Available for Review. Available for Review has DcpBcc and AdminBcc (no Fedlead Bcc). Unique study title keeps this Fedlead row apart from TC01.

## 20. TC17 — User cancels and restores an In Progress SR

Same as TC09 with User login. Actor and `toRole` are `User` on both `SR Cancel` and `SR Restore`. Same `logBccEmails` after each.

## 21. TC18 — Fedlead rejects a User-owned SR

Same as TC10: User creates and submits, Fedlead rejects. `logEmails('SR Reject', 'Fedlead', srId, studyName, 'User')` then `logBccEmails` FedleadBcc, DcpBcc, and AdminBcc.

## 22. TC19 — Fedlead approves and reopens a User-owned SR

Same as TC11 with User as applicant. Both `SR Approve` and `SR Reopen` use `toRole 'User'`. Actor stays Fedlead. Same `logBccEmails` after each.

## 23. TC13 — Fedlead Return request to user on a User-owned SR

Same as TC05 with User as applicant. `logEmailsMustNotArrive('SR Inquire', 'Fedlead', srId, studyName, 'User')` then `logBccEmailsMustNotArrive` FedleadBcc, DcpBcc, and AdminBcc.

## 24. TC21 — Conditional approve (data model) and clear pending, User-owned

Same as TC13 with User as applicant. `SR Conditional Model` and `SR Pending Cleared` use `toRole 'User'`. Actor is Fedlead then Admin. Same `logBccEmails` after each.

## 25. TC22 — Fedlead conditionally approves a User-owned SR (missing dbGaP)

Same as TC14 with User as applicant. `logEmails('SR Conditional dbGaP', 'Fedlead', srId, studyName, 'User')` then `logBccEmails` FedleadBcc, DcpBcc, and AdminBcc.

## 26. TC23 — Fedlead conditionally approves a User-owned SR (image de-identification pending)

Same as TC15 with User as applicant. `logEmails('SR Conditional Image', 'Fedlead', srId, studyName, 'User')` then `logBccEmails` FedleadBcc, DcpBcc, and AdminBcc.

## 27. TC24 — Master disables each of the five automation accounts

Login Master → Profile → Manage Users → `Pbac.disableThenRestoreUserAccounts(['Admin', 'Fedlead', 'Dcp', 'Submitter', 'User'])`. For each role: Inactive + Save, `logEmails`, Active + Save. Do not pass Master. Restore runs in `try/finally` so Active still happens if logging fails; restore failure `markFailedAndStop`. Inactive is the only send; Active is restore only. `account:inactivated` is default-on and disabled, so EnableAllPermissions is enough.

`logEmails('Account Disabled', 'Master', email, 'pbac.{role}-automation', role)`

`email` is the profile inbox (`AdminEmail` … `UserEmail`) for To:. Name is the lowercase `pbac.{role}-automation` token so Verify can require it in the Dear line. Entity type **Misc**, same as Miscellaneous TC01 (Request Access). Account Disabled stays To-only (no `logBccEmails`). Do not inactivate `pbac.fedlead@gmail.com`, `vincentnihtestfour@gmail.com`, or `pbacmaster@gmail.com` in this case.

## 28. VerifyNotificationEmails

No browser. `NotificationEmailLog.verifyNotificationEmailsWithGitParity()` runs `PythonFiles/CRDC/VerifyNotificationEmails.py --git-parity` with `Utils.getPythonExecutablePath()` (Gmail then Git parity in one process). The case **fails** if the process exits non-zero (any Gmail Fail, Git Fail, or the checklist is missing). Pass/Skip rows are left unchanged. `verifyNotificationEmails()` is Gmail-only if you omit `--git-parity`. OAuth errors (`invalid_grant`, `oauth2.googleapis.com` connection refused): **[TOKEN_REGENERATION.md](./TOKEN_REGENERATION.md)**.

### Git content parity

`NotificationEmailLog.verifyNotificationEmailsWithGitParity()` runs the same script with **`--git-parity`**. Gmail Fail rows do not skip the Git pass; Git still scores allowlisted To rows that Gmail-Passed.

After Gmail sets **Result** to **Pass** (including catalog subject and **Expected body contains**), Git parity compares **body copy only** from [crdc-submission-portal-email-content](https://github.com/CBIIT/crdc-submission-portal-email-content) to the matched Gmail message (YAML paragraph fragments and static template phrases; not full Handlebars). It does **not** re-check subject. **Result** stays Gmail-only; column **Git parity** is **Pass** / **Fail** / **Skip**. The run **fails** (exit 1) on Git **Fail** for an allowlisted row.

| Check | Rule |
|---|---|
| Rows | **To** only; checklist **Action** in allowlist: `SR Submit`, `SR Available for Review`, `SR Approve`, `DS Create`, `DS Submit` |
| Skip | All other Actions, Bcc/Cc, or non–Pass Gmail rows (Git parity cell **Skip** or blank) |
| Content source | `CRDC_EMAIL_CONTENT_DIR` (local clone) **or** GitHub raw fetch; branch from checklist **Environment** (`QA` → `qa`, `QA2` → `qa2`, `STAGE` → `stage`), overridable via `CRDC_EMAIL_CONTENT_BRANCH` / `--email-content-branch` |
| Mapping | `InputFiles/CRDC/email_git_parity_triggers.yaml`; env literals in `InputFiles/CRDC/email_git_parity_env.yaml` |
| DS Create body | Git parity uses `notification-template-submission.html` phrases not duplicated in Gmail (**Expected body contains** already checks the opening line); plus checklist **Name** |
| Portal URL | `--portal-url` or `CRDC_PORTAL_URL`; Katalon passes `G_Urlname` from `verifyNotificationEmailsWithGitParity()` |

```bash
python PythonFiles/CRDC/VerifyNotificationEmails.py --git-parity --portal-url "https://…"
```

QA smoke order: profile **CRDC_QA** → **SR TC01**, **SR TC04**, **DS TC01** → **VerifyNotificationEmails**. Gmail Pass + Git Fail is valid when deployed backend copy lags the Git branch (CRDCDH-3776 signal).

## 29. logEmails, logBccEmails, and logCcEmails

One timestamp. Find the catalog row whose **Trigger** cell contains that token (plain value or ` | `-separated). Write one checklist row:

- Action on the checklist = Trigger argument
- Entity type = **SR**, **DS**, or **Misc** from the Permissions **Group** cell (Submission Request Emails, Data Submission Emails, Miscellaneous)
- Actor = who clicked (script argument; Submitter except TC05/TC06/TC07 Dcp, TC08/TC16/TC17 User, TC10/TC11/TC12/TC14/TC15/TC18/TC19/TC20/TC22/TC23 Fedlead, TC13/TC21 Fedlead then Admin, and TC24 Master)
- Expected recipient = profile email for the `toRole` argument (`SubmitterEmail` / `AlternateSubmitterEmail` / `FedleadEmail` / `DcpEmail` / `AdminEmail` / `UserEmail`), or `FedleadBccEmail` / `DcpBccEmail` / `AdminBccEmail` when `logBccEmails` uses `bccRole` `FedleadBcc` / `DcpBcc` / `AdminBcc`, or when `logCcEmails` uses `ccRole` `FedleadCc` / `AdminCc` (Fedlead/Admin Bcc Gmail inboxes), or `SubmitterEmail` when `logCcEmails` uses `SubmitterCc` (qa@ To mailbox)
- Recipient kind = `To` (`logEmails`), `Bcc` (`logBccEmails`), or `Cc` (`logCcEmails`). Blank on older rows means To
- Environment from `G_Urlname` (`QA` / `QA2` / `STAGE`; `hub-qa2` is checked before `hub-qa`)
- Name = study title, DS display name, the Request Access Additional Info token, or the `pbac.{role}-automation` token for Account Disabled
- Expected body contains = catalog snippet at the same Trigger token index
- Result left blank

Blank `toRole` / `bccRole` / `ccRole` or unknown Trigger → test fails. `FedleadBccEmail`, `DcpBccEmail`, and `AdminBccEmail` are on **CRDC_QA** only; blank on other profiles stops `logBccEmails` and `logCcEmails`. Packed Trigger, Expected email subject, and Expected body contains (when that cell is non-empty) must have the same token count. One UI action that sends two different mails (TC01) uses two `logEmails` calls with two Triggers. SR and DS cases also call `logBccEmails` after each `logEmails` except **SR Available for Review** (DcpBcc and AdminBcc only), **DS Create**, and **DS PV Request** (`logCcEmails` FedleadCc and AdminCc; no DcpBcc; DCP is To on Create and PV) and **DS Withdraw** / **DS Release** (no DcpBcc; DCP is To; FedleadBcc and AdminBcc still logged). **DS Config Change** logs To on `AlternateSubmitter`, Cc on `SubmitterCc`, and all three Bcc. Request Access and Account Disabled stay To-only. One checkbox with several templates (reject / approve / inquire) stays one Permissions row with packed tokens; the test passes the Trigger for that click.

`appendFromCatalog` does the lookup. `appendRow` writes one Excel row. Tests call `logEmails` and, for most SR/DS triggers, Fedlead, DCP, and Admin Bcc via `logBccEmails`. **DS Create** and **DS PV Request** use `logCcEmails` for Fedlead and Admin instead.

## 30. Checklist

Append-only `OutputFiles/NotificationEmail_Checklist.xlsx`. UI tests never open Gmail.

## 31. Verifier (run after mail should be in the inbox)

`PythonFiles/CRDC/VerifyNotificationEmails.py` against `qa@essential-soft.com` (plus-aliases like `qa+crdc-automation-submitter@…` land in the same mailbox) for **To** rows and for **Cc** rows whose Expected recipient is a qa+ alias (`SubmitterCc` on DS Config Change). **Bcc** rows and **Cc** rows for Fedlead/Admin (`FedleadCc` / `AdminCc`) use the Fedlead, DCP, and Admin Gmail inboxes (`token-fedlead-bcc.json`, `token-dcp-bcc.json`, `token-admin-bcc.json`). Each row is searched only in the mailbox that receives that address.

For each of **today’s** checklist rows that are still blank or Fail it:

1. Searches Gmail: `newer_than:2d subject:"[QA] <expected subject>"` (or `[QA2]` / `[STAGE]`) so a QA run cannot Pass STAGE mail. When Name in body is TRUE, the unique Name is quoted in the same `q` so a later same-subject mail does not hide this row. If that returns nothing, a subject-only list still classifies a missing-Name Fail.
2. Walks up to 20 hits until one message has **all** of:
   - Subject starts with that env tag and contains the expected title
   - **To** rows: **To** contains the expected address (not Cc/Bcc)
   - **Bcc** rows: message is in the matching BCC mailbox (Fedlead, DCP, or Admin) and the expected address is **not** in To or Cc
   - **Cc** rows: message is in the matching Fedlead or Admin mailbox and the expected address **is** in Cc and **not** in To (DS Create, CRDCDH-2614)
   - Body contains **Name** only if the catalog says Name in body = TRUE (packed Expected email subject cells are split on `|`)
   - Body contains the checklist **Expected body contains** snippet when that cell is non-blank

Writes **Pass** or **Fail**. Re-run retries Fail/blank only; Pass/Skip stay. Console on Pass includes the To:, Bcc inbox, or Cc inbox address, and the body snippet when that checklist cell is non-blank. Fail text names the check that missed (To, Cc, Name, subject, or body snippet). A blank Environment cell Fails without searching Gmail. A missing BCC token file Fails Bcc and Cc rows (does not skip them). Logged Triggers always have a snippet; a blank **Expected body contains** cell on other rows means Verify does not require extra body text.

If Gmail returns 403/429 `rateLimitExceeded`, Verify waits 60 seconds and retries the same call (up to 5 attempts). A full To+Bcc run can take several minutes. A row only Fails as **Gmail rate limit** after those retries are exhausted; the first quota error is not treated as missing mail. Any other Gmail `HttpError` (500, insufficient-permissions 403, and exhausted quota) Fails the row. **MustNot** / **MustNotBcc** invert (absent = Pass) only after a successful search; an API error is not treated as absent mail.

## 32. How you run it

1. Refresh Katalon Data File `CRDC/Pbac/Permissions` if you changed Trigger/Expected email subject/Name in body/Expected body contains (or after removing a column).
2. Run TC01 through TC24 as needed (profile `CRDC_QA` / `CRDC_QA2` / `CRDC_STAGE`).
3. When mail should already be there, run **VerifyNotificationEmails** (same profile). It runs `PythonFiles/CRDC/VerifyNotificationEmails.py`. The case **fails** if the script exits non-zero (any Fail row, or the checklist file is missing). You can also run the script from the project venv:

```bash
python PythonFiles/CRDC/VerifyNotificationEmails.py
```

Override with `--excel`, `--date`, `--token`, `--token-fedlead-bcc`, `--token-dcp-bcc`, `--token-admin-bcc`, or env `GMAIL_TOKEN_PATH` / `GMAIL_TOKEN_FEDLEAD_BCC_PATH` / `GMAIL_TOKEN_DCP_BCC_PATH` / `GMAIL_TOKEN_ADMIN_BCC_PATH`.

That is the whole loop: catalog defines mail, UI tests only log after a real submit, cancel, restore, withdraw, release, reject, complete, request access, SR approve, SR inquire, SR reopen, SR conditional approve (model / dbGaP / image), SR pending cleared, or Account Disabled, Gmail judge scores the sheet.

## Auth files (not committed)

**Tokens expired or `invalid_grant`?** See **[TOKEN_REGENERATION.md](./TOKEN_REGENERATION.md)** for step-by-step regenerate, VPN/network notes, copy commands, and verification.

Verify only needs token files in this folder:

- `token.json` — refresh token after one browser login as `qa@essential-soft.com` (To: plus-aliases land here)
- `token-fedlead-bcc.json` — refresh token after one browser login as the Fedlead BCC Gmail inbox (`FedleadBccEmail` on CRDC_QA)
- `token-dcp-bcc.json` — refresh token after one browser login as the DCP BCC Gmail inbox (`DcpBccEmail` on CRDC_QA)
- `token-admin-bcc.json` — refresh token after one browser login as the Admin BCC Gmail inbox (`AdminBccEmail` on CRDC_QA)

Ask a teammate who already authorized the inbox for a copy. Do not commit them. The repo ignores `PythonFiles/CRDC/gmail/*.json`.

`credentials.json` is the Cloud OAuth **Desktop** client. Use it **only** to generate or regenerate those token files (quickstart below). Verify does not read it. Keep it outside this folder.

## One-time: enable Gmail API and create tokens

Do this on a laptop with a browser, **outside** the Katalon project (for example a `~/gmail-oauth` folder). Same `credentials.json` can authorize more than one Gmail user; each login writes a different `token.json`.

1. In [Google Cloud Console](https://console.cloud.google.com/), open (or create) the project that owns the OAuth client.
2. **APIs & Services → Library** → enable **Gmail API**.
3. **APIs & Services → OAuth consent screen**:
   - User type **External**.
   - Publishing status **Testing** is enough (no Google verification).
   - Add **Test users** for every Gmail account that will log in (`qa@essential-soft.com`, `pbac.fedlead@gmail.com`, `vincentnihtestfour@gmail.com`, `pbacmaster@gmail.com`, and anyone else who will generate a token). Skip this and the browser login returns `access_denied` / 403.
   - Scopes: `https://www.googleapis.com/auth/gmail.readonly` only.
4. **APIs & Services → Credentials → Create credentials → OAuth client ID**:
   - Application type **Desktop app**.
   - Download the JSON and save it as `credentials.json` (keep it out of git and out of `PythonFiles/CRDC/gmail/`).
5. Generate a token (Google’s [Python quickstart](https://developers.google.com/gmail/api/quickstart/python) is fine). Example from a venv with `google-auth-oauthlib` and `google-api-python-client`:

```python
from google_auth_oauthlib.flow import InstalledAppFlow

SCOPES = ["https://www.googleapis.com/auth/gmail.readonly"]
flow = InstalledAppFlow.from_client_secrets_file("credentials.json", SCOPES)
creds = flow.run_local_server(port=0)
open("token.json", "w").write(creds.to_json())
```

6. Sign in as the mailbox that should be searched. Copy the new `token.json`:
   - To: mailbox → `PythonFiles/CRDC/gmail/token.json`
   - Fedlead BCC mailbox → `PythonFiles/CRDC/gmail/token-fedlead-bcc.json` (rename; do not overwrite the To token)
   - DCP BCC mailbox → `PythonFiles/CRDC/gmail/token-dcp-bcc.json` (rename; do not overwrite the other tokens)
   - Admin BCC mailbox → `PythonFiles/CRDC/gmail/token-admin-bcc.json` (rename; do not overwrite the other tokens)
7. Verify never opens a browser. If a token is revoked or expired beyond refresh, repeat step 5 for that Gmail user only.

If the browser succeeds but Python cannot reach `oauth2.googleapis.com` (connection refused), the laptop blocked the token exchange; retry off VPN or with proxy env vars. See **[TOKEN_REGENERATION.md](./TOKEN_REGENERATION.md)**. Do not commit `credentials.json` or any `token*.json`.

The team often keeps four Desktop client files (`credentials-qa-esi.json`, `credentials-fedlead.json`, `credentials-dcp.json`, `credentials-admin.json`) in `~/gmail-oauth` and runs the four OAuth commands documented there (same scope as the single-file example above).
