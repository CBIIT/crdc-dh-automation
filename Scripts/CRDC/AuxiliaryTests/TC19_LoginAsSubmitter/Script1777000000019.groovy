import com.kms.katalon.core.util.KeywordUtil
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI

/**
 * TC19_LoginAsSubmitter
 * Close browser, open Hub, Login.gov OTP as Submitter, close browser.
 * DebugSuite repeats this to exercise the another-browser sign-in retry.
 */

WebUI.closeBrowser()

CustomKeywords.'utilities.Login.navigateToCrdc'()
WebUI.setViewPortSize(1920, 1080)
CustomKeywords.'utilities.Login.loginToCrdcOtp'('Submitter')
KeywordUtil.logInfo('Login smoke: signed in as Submitter')

WebUI.closeBrowser()
