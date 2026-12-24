/*
 * CRDCDH-3948 TC03 — Submission Request status: In Revision (after Fed Lead return-to-user).
 * Submitter submit → Fed Lead Cancel then Confirm Return request to user (CRDCDH-4007) →
 * Fed Lead INQUIRED → Submitter reopens form; Full History In Revision tooltip; Download PDF;
 * Save rules; save keeps IN REVISION.
 * May fail on Hub envs without FE CRDCDH-4010 (old inquire comment dialog).
 */
import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import utilities.SubmissionRequest

WebUI.closeBrowser()

// --- Submitter: full questionnaire and submit ---
CustomKeywords.'utilities.SubmissionRequest.navigateToCrdc'()
WebUI.setViewPortSize(1920, 1080)
CustomKeywords.'utilities.SubmissionRequest.loginToCrdcOtp'('Submitter')
CustomKeywords.'utilities.SubmissionRequest.startSubmissionRequest'()
CustomKeywords.'utilities.SubmissionRequest.fillSubmissionRequestAllSections'(2, 'Other', 6, 1, 1, 'Open',
	'Yes', 'Cholangiocarcinoma', 'Homo', 1, 'genomics', 'proteomics', 5, 6, 1, 1)
String studyName = SubmissionRequest.lastEnteredStudyTitle
CustomKeywords.'utilities.WebUIUtils.waitUntilEnabledOrStop'(findTestObject('CRDC/SubmissionRequest/Submit-Btn'), 30, 'SR Submit')
CustomKeywords.'utilities.SubmissionRequest.clickSubmitButton'()

// Step 1: Fed Lead opens Return request to user, Cancel (status stays In Review), then Confirm.
CustomKeywords.'utilities.Login.switchUser'('Fedlead')
CustomKeywords.'utilities.SubmissionRequest.openReturnRequestToUserDialog'(studyName)
CustomKeywords.'utilities.SubmissionRequest.cancelReturnRequestToUserDialog'()
CustomKeywords.'utilities.SubmissionRequest.verifyStatusBar'('IN REVIEW')
CustomKeywords.'utilities.SubmissionRequest.inquireSubmissionRequest'(studyName)
// Confirm sends Fed Lead to the list; reopen View to read the form status bar.
CustomKeywords.'utilities.SubmissionRequest.openSubmissionRequestFormForStudy'(studyName)
CustomKeywords.'utilities.SubmissionRequest.verifyStatusBar'('INQUIRED')

// Step 2: Submitter reopens form from list — verify status bar IN REVISION.
CustomKeywords.'utilities.Login.switchUser'('Submitter')
CustomKeywords.'utilities.SubmissionRequest.openSubmissionRequestFormForStudy'(studyName)
CustomKeywords.'utilities.SubmissionRequest.verifyStatusBar'('IN REVISION')

// Step 2b: Full History In Revision tooltip (CRDCDH-563) and Download PDF.
CustomKeywords.'utilities.SubmissionRequest.openFullHistoryDialog'()
CustomKeywords.'utilities.SubmissionRequest.verifyFullHistoryContainsStatus'('In Revision')
CustomKeywords.'utilities.SubmissionRequest.verifyFullHistoryStatusTooltips'()
CustomKeywords.'utilities.WebUIUtils.clickTab'('CRDC/AILocators/DataSubmissions/HistoryDialog/Close-Btn')
CustomKeywords.'utilities.SubmissionRequest.downloadSubmissionRequestPdf'(60)
// PDF lives on Review (no Save). Return to Section A for the Save-disabled checks.
CustomKeywords.'utilities.WebUIUtils.clickTab'('CRDC/AILocators/SubmissionRequests/Form/Review/ProgressBar-SectionA')

// Step 3: No new edits — verify Save disabled and tooltip.
CustomKeywords.'utilities.WebUIUtils.waitUntilStableForButtonEnabledOrDisabled'('CRDC/AILocators/SubmissionRequests/Form/Navigation/Save-Btn', 'disabled', 30)
CustomKeywords.'utilities.WebUIUtils.verifyButtonEnabled'('CRDC/AILocators/SubmissionRequests/Form/Navigation/Save-Btn', false)
CustomKeywords.'utilities.SubmissionRequest.verifySubmissionRequestSaveDisabledTooltip'()

// Step 4: Export and re-import unchanged Excel — verify no-change snackbar (3948 req 3); Save still disabled.
String exportedExcel = CustomKeywords.'utilities.SubmissionRequest.exportSubmissionRequestFormExcel'(60)
CustomKeywords.'utilities.SubmissionRequest.importSubmissionRequestExcel'(exportedExcel)
CustomKeywords.'utilities.SubmissionRequest.verifySubmissionRequestSnackbarError'(
	SubmissionRequest.SR_IMPORT_NO_CHANGES_MESSAGE, 20, false, 'CRDCDH-3948', 'info')
CustomKeywords.'utilities.WebUIUtils.waitUntilStableForButtonEnabledOrDisabled'('CRDC/AILocators/SubmissionRequests/Form/Navigation/Save-Btn', 'disabled', 15)
CustomKeywords.'utilities.WebUIUtils.verifyButtonEnabled'('CRDC/AILocators/SubmissionRequests/Form/Navigation/Save-Btn', false)

// Step 5: Edit PI Address — verify Save enabled.
CustomKeywords.'utilities.WebUIUtils.clearTextfieldByOs'('CRDC/AILocators/SubmissionRequests/Form/SectionA/PI-Address-TxtBx')
WebUI.sendKeys(findTestObject('CRDC/AILocators/SubmissionRequests/Form/SectionA/PI-Address-TxtBx'), '3 Automation Test Address')
CustomKeywords.'utilities.WebUIUtils.waitUntilStableForButtonEnabledOrDisabled'('CRDC/AILocators/SubmissionRequests/Form/Navigation/Save-Btn', 'enabled', 15)
CustomKeywords.'utilities.WebUIUtils.verifyButtonEnabled'('CRDC/AILocators/SubmissionRequests/Form/Navigation/Save-Btn', true)

// Step 6: Save while In Revision — verify status remains IN REVISION (does not revert to In Progress).
CustomKeywords.'utilities.WebUIUtils.clickTab'('CRDC/AILocators/SubmissionRequests/Form/Navigation/Save-Btn')
CustomKeywords.'utilities.SubmissionRequest.verifyStatusBar'('IN REVISION')

CustomKeywords.'utilities.ValidationReport.generateValidationReport'()
WebUI.closeBrowser()
