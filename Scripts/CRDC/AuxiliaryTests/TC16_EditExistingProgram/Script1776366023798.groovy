import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import utilities.Utils

/*
 * TC16_EditExistingProgram
 * Logs in as Admin, creates a unique program, then edits that program. Self-contained; does not need TC15 or a leftover name.
 *
 * Flow:
 *   1. Login as Admin
 *   2. navigateToManagePrograms() – open Manage Programs list
 *   3. addNewProgram() – unique autoQA-Program-<timestamp>, stored on autoProgramName
 *   4. editExistingProgram(autoProgramName, updates) – find that program, open Edit, apply updates, Save
 *   5. Generate validation report
 */
WebUI.closeBrowser()

CustomKeywords.'utilities.Login.navigateToCrdc'()
WebUI.setViewPortSize(1920, 1080)
CustomKeywords.'utilities.Login.loginToCrdcOtp'('Admin')
WebUI.delay(2)

CustomKeywords.'utilities.ManagePrograms.navigateToManagePrograms'()
WebUI.delay(2)
CustomKeywords.'utilities.ManagePrograms.addNewProgram'()
CustomKeywords.'utilities.ManagePrograms.navigateToManagePrograms'()
WebUI.delay(2)

String programNameToEdit = utilities.ManagePrograms.autoProgramName
String descriptionTs = Utils.getCurrentDate('yyyyMMdd_HHmmss')
Map updates = [
	abbreviation: 'TC15-edited-10',
	description: "updated description ${descriptionTs}",
	status: 'Active'
]
CustomKeywords.'utilities.ManagePrograms.editExistingProgram'(programNameToEdit, updates)
WebUI.delay(2)

CustomKeywords.'utilities.ValidationReport.generateValidationReport'()
WebUI.closeBrowser()
