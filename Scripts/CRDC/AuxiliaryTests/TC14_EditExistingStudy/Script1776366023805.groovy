import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

/*
 * TC14_EditExistingStudy
 * Logs in as Admin, creates a unique study, then edits that study. Self-contained; does not need TC13 or a leftover name.
 *
 * Flow:
 *   1. Login as Admin (Manage Studies typically requires admin)
 *   2. navigateToManageStudies() – open Manage Studies list
 *   3. addNewStudy() – unique autoQA-Study-<timestamp>, stored on autoStudyName
 *   4. editExistingStudy(autoStudyName, updates) – find that study, open Edit, apply updates, Save
 *   5. Generate validation report
 */
WebUI.closeBrowser()

CustomKeywords.'utilities.Login.navigateToCrdc'()
WebUI.setViewPortSize(1920, 1080)
CustomKeywords.'utilities.Login.loginToCrdcOtp'('Admin')
WebUI.delay(2)

CustomKeywords.'utilities.ManageStudies.navigateToManageStudies'()
WebUI.delay(2)
CustomKeywords.'utilities.ManageStudies.addNewStudy'()

String studyNameToEdit = utilities.ManageStudies.autoStudyName
Map updates = [
	acronym: 'Edited-Existing-3',
	accessTypes: 'Open Access',
	program: 'Not Applicable'
]
CustomKeywords.'utilities.ManageStudies.editExistingStudy'(studyNameToEdit, updates)
WebUI.delay(2)

CustomKeywords.'utilities.ValidationReport.generateValidationReport'()
WebUI.closeBrowser()
