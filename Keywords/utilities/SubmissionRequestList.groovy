package utilities

import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.util.KeywordUtil
import com.kms.katalon.core.webui.driver.DriverFactory
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import org.openqa.selenium.By
import org.openqa.selenium.JavascriptExecutor
import org.openqa.selenium.Keys
import org.openqa.selenium.WebDriver
import org.openqa.selenium.WebElement
import org.openqa.selenium.interactions.Actions
import org.openqa.selenium.support.ui.WebDriverWait
import org.openqa.selenium.support.ui.ExpectedConditions

import java.util.ArrayList
import java.util.List
import java.util.Map
import java.time.Duration

/**
 * Submission Requests List: Keywords for navigating, filtering, and verifying the
 * Submission Requests list page. Mirrors DataSubmissionsList/ManageStudies/ManagePrograms pattern.
 * Call applySubmissionRequestsListFilters before verifySubmissionRequestsFilterResults when filters are needed.
 * Expectation keys (expectAtLeastRows, rowContains) are optional.
 */
class SubmissionRequestList extends TestRunner {

	private static final String SECTION_SUBMISSION_REQUESTS = "Submission Requests List"
	private static final int DEFAULT_TIMEOUT = 30

	/**
	 * Navigate to the Submission Requests list via Nav Bar and wait for the list page to be ready.
	 * Fails if the page does not load.
	 */
	@Keyword
	void navigateToSubmissionRequestsList() {
		KeywordUtil.logInfo("--- navigateToSubmissionRequestsList ---")
		try {
			clickTab('CRDC/NavBar/SubmissionRequest-Tab')
			WebUI.delay(2)
			WebUI.waitForElementPresent(findTestObject("CRDC/AILocators/SubmissionRequests/List/Container"), DEFAULT_TIMEOUT)
			ValidationReport.addValidationReportItem(SECTION_SUBMISSION_REQUESTS, "Navigate to Submission Requests", "page loaded", "page loaded", "Pass")
			KeywordUtil.logInfo("Submission Requests list page loaded")
		} catch (Exception e) {
			ValidationReport.addValidationReportItem(SECTION_SUBMISSION_REQUESTS, "Navigate to Submission Requests", "page loaded", "failed", "Fail")
			KeywordUtil.markFailed("navigateToSubmissionRequestsList: page did not load - " + e.getMessage())
		}
	}

	/**
	 * Verify the Submission Requests list page shows core UI: container, Start a Submission Request button, table rows.
	 * Reports each check to ValidationReport. Fails if container not found.
	 */
	@Keyword
	void verifySubmissionRequestsListPage() {
		KeywordUtil.logInfo("--- verifySubmissionRequestsListPage ---")
		try {
			boolean containerPresent = WebUI.waitForElementPresent(findTestObject("CRDC/AILocators/SubmissionRequests/List/Container"), 10)
			ValidationReport.addValidationReportItem(SECTION_SUBMISSION_REQUESTS, "List container", "present", containerPresent ? "present" : "not found", containerPresent ? "Pass" : "Fail")
			if (!containerPresent) {
				KeywordUtil.markFailed("verifySubmissionRequestsListPage: list container not found")
				return
			}

			boolean startBtnPresent = WebUI.waitForElementPresent(findTestObject("CRDC/SubmissionRequest/Start_a_SubmissionRequest-Btn"), 5)
			ValidationReport.addValidationReportItem(SECTION_SUBMISSION_REQUESTS, "Start a Submission Request button", "present", startBtnPresent ? "present" : "not found", startBtnPresent ? "Pass" : "Fail")

			List<WebElement> rows = Utils.getListWebElements("CRDC/AILocators/GenericTable/TableRow")
			int rowCount = (rows == null) ? 0 : rows.size()
			ValidationReport.addValidationReportItem(SECTION_SUBMISSION_REQUESTS, "Table rows visible", ">= 0", String.valueOf(rowCount), "Pass")
			KeywordUtil.logInfo("verifySubmissionRequestsListPage: container and Start button verified; rows=" + rowCount)
		} catch (Exception e) {
			KeywordUtil.markFailed("verifySubmissionRequestsListPage: " + e.getMessage())
		}
	}

	/**
	 * Open the Status multi-select and assert each expected label is currently selected (aria-selected or Mui-selected).
	 * Closes the listbox with Escape. Used for CRDCDH-3840 default In Revision on the list filter.
	 *
	 * @param expectedStatuses Labels as shown in the UI (e.g. In Revision)
	 */
	@Keyword
	void verifyDefaultStatusFilterIncludes(List<String> expectedStatuses) {
		if (expectedStatuses == null || expectedStatuses.isEmpty()) {
			KeywordUtil.markFailed("verifyDefaultStatusFilterIncludes: expectedStatuses is required.")
			return
		}
		KeywordUtil.logInfo("--- verifyDefaultStatusFilterIncludes: " + expectedStatuses + " ---")
		WebDriver driver = DriverFactory.getWebDriver()
		String statusDdn = "CRDC/AILocators/SubmissionRequests/List/Filters/Status-Ddn"
		try {
			WebUI.waitForElementClickable(findTestObject(statusDdn), 10)
			WebUI.click(findTestObject(statusDdn))
			WebUI.delay(1)
			List<WebElement> listboxes = driver.findElements(By.xpath("//*[@role='listbox']"))
			if (listboxes == null || listboxes.isEmpty()) {
				listboxes = driver.findElements(By.cssSelector("ul.MuiList-root"))
			}
			if (listboxes == null || listboxes.isEmpty()) {
				KeywordUtil.markFailed("verifyDefaultStatusFilterIncludes: Status listbox not found")
				return
			}
			WebElement listbox = listboxes.get(0)
			List<WebElement> selected = listbox.findElements(By.cssSelector("li[aria-selected='true']"))
			if (selected == null || selected.isEmpty()) {
				selected = listbox.findElements(By.cssSelector("li.Mui-selected"))
			}
			List<String> selectedLabels = []
			if (selected != null) {
				for (WebElement el : selected) {
					String text = el.getText()?.trim()
					if (text) {
						selectedLabels.add(text)
					}
				}
			}
			List<String> missing = []
			for (String expected : expectedStatuses) {
				String needle = expected?.trim()
				if (!needle) {
					continue
				}
				boolean found = selectedLabels.any { it.equalsIgnoreCase(needle) }
				if (!found) {
					missing.add(needle)
				}
			}
			String actualJoined = selectedLabels.join(", ")
			if (!missing.isEmpty()) {
				ValidationReport.addValidationReportItem(SECTION_SUBMISSION_REQUESTS, "Default status filter includes " + expectedStatuses, expectedStatuses.toString(), actualJoined, "Fail")
				KeywordUtil.markFailed("verifyDefaultStatusFilterIncludes: missing " + missing + "; selected=" + selectedLabels)
			} else {
				ValidationReport.addValidationReportItem(SECTION_SUBMISSION_REQUESTS, "Default status filter includes " + expectedStatuses, expectedStatuses.toString(), actualJoined, "Pass")
				KeywordUtil.logInfo("verifyDefaultStatusFilterIncludes: selected=" + selectedLabels)
			}
		} catch (Exception e) {
			KeywordUtil.markFailed("verifyDefaultStatusFilterIncludes: " + e.getMessage())
		} finally {
			try {
				new Actions(driver).sendKeys(Keys.ESCAPE).perform()
			} catch (Exception ex) {
				KeywordUtil.logInfo("verifyDefaultStatusFilterIncludes: ESC to close Status dropdown: " + ex.getMessage())
			}
			WebUI.delay(1)
		}
	}

	/**
	 * Apply filter criteria to the Submission Requests list. Skips null or empty values.
	 * Supported criteria keys: submitterName, program, study, status.
	 * status: may be a single value or comma-separated list (e.g. "New, In Progress"). When provided,
	 * all currently selected options in the Status multi-select are cleared, then only the given option(s) are selected.
	 *
	 * @param criteria Map with optional keys: submitterName (String), program (String), study (String), status (String)
	 */
	@Keyword
	static void applySubmissionRequestsListFilters(Map<String, String> criteria) {
		if (criteria == null || criteria.isEmpty()) {
			KeywordUtil.logInfo("applySubmissionRequestsListFilters: no criteria; skipping")
			return
		}
		KeywordUtil.logInfo("--- applySubmissionRequestsListFilters: " + criteria + " ---")
		try {
			WebDriver driver = DriverFactory.getWebDriver()
			String listFilters = "CRDC/AILocators/SubmissionRequests/List/Filters"

			if (criteria.submitterName != null && !criteria.submitterName.trim().isEmpty()) {
				String v = criteria.submitterName.trim()
				if (WebUI.waitForElementPresent(findTestObject(listFilters + "/SubmitterName-TxtBx"), 5)) {
					WebUI.clearText(findTestObject(listFilters + "/SubmitterName-TxtBx"))
					WebUI.setText(findTestObject(listFilters + "/SubmitterName-TxtBx"), v)
					WebUI.delay(1)
				}
			}

			if (criteria.program != null && !criteria.program.trim().isEmpty()) {
				String v = criteria.program.trim().replace("'", "''")
				if (WebUI.waitForElementPresent(findTestObject(listFilters + "/Program-Ddn"), 5)) {
					WebUI.waitForElementClickable(findTestObject(listFilters + "/Program-Ddn"), 5)
					WebUI.click(findTestObject(listFilters + "/Program-Ddn"))
					WebUI.delay(1)
					WebElement opt = driver.findElement(By.xpath("//li[normalize-space(text())='" + v + "']"))
					opt.click()
					WebUI.delay(1)
				}
			}

			if (criteria.study != null && !criteria.study.trim().isEmpty()) {
				String v = criteria.study.trim()
				String studyPath = listFilters + "/Study-TxtBx"
				if (WebUI.waitForElementPresent(findTestObject(studyPath), 5)) {
					WebUIUtils.clickTab(studyPath)
					WebUIUtils.clearTextfieldByOs(studyPath)
					WebUI.sendKeys(findTestObject(studyPath), v)
					WebUI.delay(1)
				}
			}

			if (criteria.status != null && !criteria.status.trim().isEmpty()) {
				List<String> statusValues = criteria.status.split(",").collect { it.trim() }.findAll { it }
				if (!statusValues.isEmpty() && WebUI.waitForElementPresent(findTestObject(listFilters + "/Status-Ddn"), 5)) {
					WebUI.waitForElementClickable(findTestObject(listFilters + "/Status-Ddn"), 5)
					WebUI.click(findTestObject(listFilters + "/Status-Ddn"))
					WebUI.delay(1)
					List<WebElement> listboxes = driver.findElements(By.xpath("//*[@role='listbox']"))
					WebElement listbox = (listboxes != null && !listboxes.isEmpty()) ? listboxes.get(0) : null
					if (listbox == null) {
						listboxes = driver.findElements(By.cssSelector("ul.MuiList-root"))
						listbox = (listboxes != null && !listboxes.isEmpty()) ? listboxes.get(0) : null
					}
					if (listbox != null) {
						try {
							driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0))
							int maxDeselect = 20
							while (maxDeselect-- > 0) {
								List<WebElement> listboxCandidates = driver.findElements(By.xpath("//*[@role='listbox']"))
								if (listboxCandidates.isEmpty()) listboxCandidates = driver.findElements(By.cssSelector("ul.MuiList-root"))
								if (listboxCandidates.isEmpty()) break
									WebElement listboxRef = listboxCandidates.get(0)
								List<WebElement> selected = listboxRef.findElements(By.cssSelector("li[aria-selected='true']"))
								if (selected.isEmpty()) selected = listboxRef.findElements(By.cssSelector("li.Mui-selected"))
								if (selected.isEmpty()) break
									WebElement toClick = selected.get(0)
								((JavascriptExecutor) driver).executeScript("arguments[0].click();", toClick)
							}
						} finally {
							driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10))
						}
						int optionWaitSeconds = 5
						List<String> statusOptionsNotFound = []
						for (String raw : statusValues) {
							String escaped = raw.replace("'", "''")
							try {
								List<WebElement> listboxCandidates = driver.findElements(By.xpath("//*[@role='listbox']"))
								if (listboxCandidates.isEmpty()) listboxCandidates = driver.findElements(By.cssSelector("ul.MuiList-root"))
								if (listboxCandidates.isEmpty()) {
									statusOptionsNotFound.add(raw)
									break
								}
								WebElement listboxRef = listboxCandidates.get(0)
								WebElement opt = new WebDriverWait(driver, Duration.ofSeconds(optionWaitSeconds)).until(ExpectedConditions.presenceOfNestedElementLocatedBy(listboxRef, By.xpath(".//li[normalize-space(text())='" + escaped + "']")))
								opt.click()
								WebUI.delay(1)
							} catch (Exception ex) {
								KeywordUtil.logInfo("applySubmissionRequestsListFilters: Status option not found: '" + raw + "' - " + ex.getMessage())
								statusOptionsNotFound.add(raw)
							}
						}
						if (!statusOptionsNotFound.isEmpty()) {
							KeywordUtil.markFailed("applySubmissionRequestsListFilters: Status option(s) not found in dropdown (use UI labels e.g. Approved, Reopened, In Progress): " + statusOptionsNotFound)
							return
						}
						WebUI.delay(1)
						try {
							new Actions(driver).sendKeys(Keys.ESCAPE).perform()
						} catch (Exception ex) {
							KeywordUtil.logInfo("applySubmissionRequestsListFilters: ESC to close Status dropdown: " + ex.getMessage())
						}
						WebUI.delay(1)
					} else {
						KeywordUtil.logInfo("applySubmissionRequestsListFilters: listbox not found; using single global li for first status value")
						String v = statusValues.get(0).replace("'", "''")
						WebElement opt = driver.findElement(By.xpath("//li[normalize-space(text())='" + v + "']"))
						opt.click()
						WebUI.delay(1)
					}
				}
			}
			WebUI.delay(2)
			KeywordUtil.logInfo("applySubmissionRequestsListFilters: completed")
		} catch (Exception e) {
			KeywordUtil.markFailed("applySubmissionRequestsListFilters: " + e.getMessage())
		}
	}

	/**
	 * Read currently visible Submission Requests list table rows (GenericTable). Returns list of row data.
	 * Waits for list refetch to finish, then reads cells with implicit wait at 0 to avoid slow per-cell blocking.
	 *
	 * @return List of rows, each row a List<String> of cell values in header order
	 */
	@Keyword
	List<List<String>> readSubmissionRequestsTableRows() {
		List<List<String>> result = new ArrayList<>()
		WebDriver driver = DriverFactory.getWebDriver()
		try {
			waitForSubmissionRequestsListTableReady(DEFAULT_TIMEOUT)
			for (int readAttempt = 1; readAttempt <= 3; readAttempt++) {
				result = readSubmissionRequestsTableRowsFromDom(driver)
				if (!result.isEmpty()) break
				KeywordUtil.logInfo("readSubmissionRequestsTableRows: 0 rows on attempt " + readAttempt + ", re-waiting for table...")
				waitForSubmissionRequestsListTableReady(10)
			}
			KeywordUtil.logInfo("Submission Requests table row count: " + result.size())
		} catch (Exception e) {
			KeywordUtil.logInfo("readSubmissionRequestsTableRows: " + e.getMessage())
		}
		return result
	}

	/**
	 * Row count for generic-table-row on the current page (no per-cell reads).
	 */
	private static int countVisibleGenericTableRows() {
		List<WebElement> rows = getListTableRows()
		return rows == null ? 0 : rows.size()
	}

	/**
	 * Read all visible table rows using WebDriver; caller should set implicit wait to 0 for performance.
	 */
	private static List<List<String>> readSubmissionRequestsTableRowsFromDom(WebDriver driver) {
		List<List<String>> result = new ArrayList<>()
		List<WebElement> rows = getListTableRows()
		if (rows.isEmpty()) {
			return result
		}
		try {
			driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0))
			for (WebElement row : rows) {
				result.add(rowCellTexts(row))
			}
		} finally {
			driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10))
		}
		return result
	}

	/**
	 * Verify that the current table results match expectations. Call applySubmissionRequestsListFilters first when filters are needed.
	 *
	 * @param expectations Map with optional keys: expectAtLeastRows (Integer), rowContains (String)
	 * @param reportSection Optional section name for ValidationReport (default: SECTION_SUBMISSION_REQUESTS)
	 */
	@Keyword
	void verifySubmissionRequestsFilterResults(Map<String, Object> expectations, String reportSection = SECTION_SUBMISSION_REQUESTS) {
		KeywordUtil.logInfo("--- verifySubmissionRequestsFilterResults ---")
		try {
			boolean needFullRows = expectations != null && expectations.rowContains != null
			int count
			List<List<String>> rows = null

			waitForSubmissionRequestsListTableReady(DEFAULT_TIMEOUT)

			if (needFullRows) {
				rows = readSubmissionRequestsTableRows()
				count = rows.size()
			} else {
				count = countVisibleGenericTableRows()
				KeywordUtil.logInfo("verifySubmissionRequestsFilterResults: row count=" + count)
			}

			if (expectations != null) {
				if (expectations.expectAtLeastRows != null) {
					int min = ((Number) expectations.expectAtLeastRows).intValue()
					boolean pass = count >= min
					ValidationReport.addValidationReportItem(reportSection, "Row count >= " + min, String.valueOf(min), String.valueOf(count), pass ? "Pass" : "Fail")
					if (!pass) KeywordUtil.markFailed("verifySubmissionRequestsFilterResults: expected at least " + min + " rows, got " + count)
				}
				if (expectations.rowContains != null) {
					if (rows == null) {
						rows = readSubmissionRequestsTableRows()
						count = rows.size()
					}
					String substring = expectations.rowContains.toString().trim()
					boolean found = false
					for (List<String> row : rows) {
						for (String cell : row) {
							if (cell != null && cell.contains(substring)) {
								found = true; break
							}
						}
						if (found) break
					}
					ValidationReport.addValidationReportItem(reportSection, "Row contains '" + substring + "'", "at least one", found ? "found" : "not found", found ? "Pass" : "Fail")
					if (!found) KeywordUtil.markFailed("verifySubmissionRequestsFilterResults: no row contains '" + substring + "'")
				}
			}
			KeywordUtil.logInfo("verifySubmissionRequestsFilterResults: completed; rows=" + count)
		} catch (Exception e) {
			KeywordUtil.markFailed("verifySubmissionRequestsFilterResults: " + e.getMessage())
		}
	}

	/**
	 * Reset Submission Requests list filters by clicking the reset button.
	 */
	@Keyword
	void resetSubmissionRequestsFilters() {
		KeywordUtil.logInfo("--- resetSubmissionRequestsFilters ---")
		try {
			if (WebUI.waitForElementPresent(findTestObject("CRDC/AILocators/SubmissionRequests/List/Filters/ResetFilters-Btn"), 5)) {
				WebUI.click(findTestObject("CRDC/AILocators/SubmissionRequests/List/Filters/ResetFilters-Btn"))
				WebUI.delay(2)
				KeywordUtil.logInfo("resetSubmissionRequestsFilters: completed")
			}
		} catch (Exception e) {
			KeywordUtil.markFailed("resetSubmissionRequestsFilters: " + e.getMessage())
		}
	}

	/**
	 * Column index for a header label in the current GenericTable (case-insensitive exact match).
	 *
	 * @return index or -1 if not found
	 */
	private static int indexOfHeaderIgnoreCase(List<String> headers, String headerLabel) {
		if (headers == null || headerLabel == null) return -1
		String target = headerLabel.trim().toLowerCase()
		for (int i = 0; i < headers.size(); i++) {
			if (headers[i] != null && headers[i].trim().toLowerCase() == target) return i
		}
		return -1
	}

	/**
	 * Text used for table assertions when a cell renders truncated visible text.
	 * Prefers full value from truncated-text-wrapper aria-label when present; otherwise cell getText().
	 */
	private static String cellTextForTableMatch(WebElement cell) {
		if (cell == null) return ''
		List<WebElement> wrappers = cell.findElements(By.cssSelector("[data-testid='truncated-text-wrapper']"))
		for (WebElement w : wrappers) {
			String aria = w.getAttribute('aria-label')
			if (aria != null && !aria.trim().isEmpty()) return aria.trim()
		}
		return cell.getText().trim()
	}

	/**
	 * After list filters, wait for GenericTable refetch: debounce, suspense/loading rows gone, stable row count.
	 * Call after applySubmissionRequestsListFilters when not using verifySubmissionRequestsFilterResults.
	 */
	@Keyword
	void waitForSubmissionRequestsListTableReady(int timeoutSeconds = DEFAULT_TIMEOUT) {
		Thread.sleep(600)
		try {
			Utils.waitForElementToDisappear('CRDC/AILocators/GenericTable/Suspense-Loader', timeoutSeconds)
		} catch (Exception e) {
			KeywordUtil.logInfo("waitForSubmissionRequestsListTableReady: suspense loader: " + e.getMessage())
		}
		try {
			Utils.waitForElementToDisappear('CRDC/AILocators/GenericTable/LoadingRow', timeoutSeconds)
		} catch (Exception e) {
			KeywordUtil.logInfo("waitForSubmissionRequestsListTableReady: loading row: " + e.getMessage())
		}
		long deadline = System.currentTimeMillis() + (long) timeoutSeconds * 1000L
		int stableSamples = 0
		int lastCount = -1
		while (System.currentTimeMillis() < deadline && stableSamples < 2) {
			int count = countVisibleGenericTableRows()
			if (count == lastCount) {
				stableSamples++
			} else {
				stableSamples = 0
				lastCount = count
			}
			if (stableSamples < 2) {
				Thread.sleep(500)
			}
		}
		KeywordUtil.logInfo("waitForSubmissionRequestsListTableReady: stable row count=" + lastCount)
	}

	/**
	 * Visible GenericTable body rows on the current page (Submission Requests list uses the shared GenericTable).
	 */
	private static List<WebElement> getListTableRows() {
		List<WebElement> rows = Utils.getListWebElements('CRDC/AILocators/GenericTable/TableRow')
		return (rows == null) ? new ArrayList<>() : rows
	}

	/**
	 * Cell values for one table row, in column order, using cellTextForTableMatch for each td.
	 */
	private static List<String> rowCellTexts(WebElement row) {
		List<String> cellTexts = new ArrayList<>()
		if (row == null) return cellTexts
		List<WebElement> cells = row.findElements(By.tagName('td'))
		for (WebElement cell : cells) {
			cellTexts.add(cellTextForTableMatch(cell))
		}
		return cellTexts
	}

	/**
	 * Display name for a GenericTable th: visible text, or generic-table-header-* data-testid suffix when text is empty.
	 */
	private static String headerCellLabel(WebElement headerCell) {
		if (headerCell == null) return ''
		String text = headerCell.getText()?.replaceAll(/\s+/, ' ')?.trim()
		if (text != null && !text.isEmpty()) return text
		String testId = headerCell.getAttribute('data-testid') ?: ''
		if (testId.startsWith('generic-table-header-')) {
			return testId.replace('generic-table-header-', '')
		}
		return ''
	}

	/**
	 * Header labels for the GenericTable on the current page (scoped to CRDC/AILocators/GenericTable/Table).
	 */
	private static List<String> readGenericTableHeaderLabels() {
		List<String> headers = new ArrayList<>()
		try {
			WebDriver driver = DriverFactory.getWebDriver()
			String tableXpath = TestRunner.givexpath('CRDC/AILocators/GenericTable/Table')
			WebElement table = driver.findElement(By.xpath(tableXpath))
			List<WebElement> headerEls = table.findElements(By.xpath('.//thead//th'))
			for (WebElement h : headerEls) {
				headers.add(headerCellLabel(h))
			}
		} catch (Exception e) {
			KeywordUtil.logInfo('readGenericTableHeaderLabels: ' + e.getMessage())
		}
		return headers
	}

	/**
	 * Index of the SRF Version column, with fallback to a legacy header named Version.
	 */
	private static int resolveSrfVersionColumnIndex(List<String> headers) {
		int srfCol = indexOfHeaderIgnoreCase(headers, 'SRF Version')
		if (srfCol < 0) {
			srfCol = indexOfHeaderIgnoreCase(headers, 'Version')
		}
		return srfCol
	}

	/**
	 * Toggle Show All Versions on the Submission Requests list filter header.
	 * Clicks the checkbox only when its selected state differs from showAll.
	 */
	@Keyword
	static void setShowAllVersions(boolean showAll) {
		KeywordUtil.logInfo("setShowAllVersions: " + showAll)
		String locator = 'CRDC/AILocators/SubmissionRequests/List/Filters/ShowAllVersions-Chkbx'
		if (!WebUI.waitForElementPresent(findTestObject(locator), 10)) {
			KeywordUtil.markFailed("setShowAllVersions: Show All Versions control not found (data-testid show-all-versions-checkbox).")
			return
		}
		boolean checked = WebUI.findWebElement(findTestObject(locator), DEFAULT_TIMEOUT).isSelected()
		if (showAll != checked) {
			WebUI.click(findTestObject(locator))
			WebUI.delay(2)
		}
	}

	/**
	 * CRDCDH-3798 Step 2: Show All Versions filter checkbox should be unchecked on initial list load.
	 */
	@Keyword
	static void verifyShowAllVersionsDefaultUnchecked() {
		String locator = 'CRDC/AILocators/SubmissionRequests/List/Filters/ShowAllVersions-Chkbx'
		if (!WebUI.waitForElementPresent(findTestObject(locator), 10)) {
			KeywordUtil.markFailed("verifyShowAllVersionsDefaultUnchecked: checkbox not found.")
			return
		}
		boolean checked = WebUI.findWebElement(findTestObject(locator), DEFAULT_TIMEOUT).isSelected()
		ValidationReport.addValidationReportItem(SECTION_SUBMISSION_REQUESTS, 'Show All Versions default', 'unchecked', checked ? 'checked' : 'unchecked', checked ? 'Fail' : 'Pass')
		if (checked) KeywordUtil.markFailed("Show All Versions should be unchecked by default.")
	}

	/**
	 * CRDCDH-3798 Step 2: SRF Version column header is present in the Submission Requests table.
	 */
	@Keyword
	static void verifySubmissionRequestsSrfVersionColumnVisible() {
		boolean present = WebUI.waitForElementPresent(findTestObject('CRDC/AILocators/SubmissionRequests/List/Table/SRFVersion-Header'), 10)
		ValidationReport.addValidationReportItem(SECTION_SUBMISSION_REQUESTS, 'SRF Version column', 'visible', present ? 'visible' : 'missing', present ? 'Pass' : 'Fail')
		if (!present) KeywordUtil.markFailed("SRF Version column header not found.")
	}

	/**
	 * CRDCDH-3798 Step 2: Form Version and legacy Version column headers must not appear on the list GenericTable.
	 * SRF Version is allowed; only exact header labels Form Version and Version (not SRF Version) fail this check.
	 */
	@Keyword
	static void verifySubmissionRequestsFormVersionColumnHiddenInGui() {
		List<String> headers = readGenericTableHeaderLabels()
		boolean formVersionVisible = false
		boolean legacyVersionVisible = false
		for (String h : headers) {
			String label = (h ?: '').trim()
			if (label.equalsIgnoreCase('Form Version')) formVersionVisible = true
			if (label.equalsIgnoreCase('Version')) legacyVersionVisible = true
		}
		boolean hidden = !formVersionVisible && !legacyVersionVisible
		ValidationReport.addValidationReportItem(SECTION_SUBMISSION_REQUESTS, 'Form/legacy Version column hidden in GUI', 'hidden', hidden ? 'hidden' : 'visible', hidden ? 'Pass' : 'Fail')
		if (!hidden) KeywordUtil.markFailed("Form Version or legacy Version column should not be visible in the GUI table.")
	}

	/**
	 * Returns SRF Version values for rows whose Study column contains studyToken (case-insensitive).
	 * Study cells may show truncated visible text; cell values use truncated-text-wrapper aria-label when present.
	 */
	@Keyword
	static List<Integer> getSrVersionNumbersForStudy(String studyToken) {
		List<Integer> versions = new ArrayList<>()
		if (studyToken == null || studyToken.trim().isEmpty()) return versions
		String token = studyToken.trim().toLowerCase()
		List<List<String>> rows = new SubmissionRequestList().readSubmissionRequestsTableRows()
		if (rows.isEmpty()) return versions
		List<String> headers = readGenericTableHeaderLabels()
		int studyCol = indexOfHeaderIgnoreCase(headers, 'Study')
		int srfCol = resolveSrfVersionColumnIndex(headers)
		if (studyCol < 0 || srfCol < 0) {
			KeywordUtil.logInfo("getSrVersionNumbersForStudy: Study col=" + studyCol + ", SRF Version col=" + srfCol)
			return versions
		}
		for (List<String> row : rows) {
			if (row.size() <= Math.max(studyCol, srfCol)) continue
			String studyCell = row[studyCol] ?: ''
			if (!studyCell.toLowerCase().contains(token)) continue
			String verText = row[srfCol]?.trim()
			if (verText?.isInteger()) versions.add(verText.toInteger())
		}
		return versions
	}

	/**
	 * With Show All Versions on, verifies at least minRowCount SRF version rows for the study and that
	 * version numbers read top-to-bottom are in descending order (list default sort).
	 */
	@Keyword
	static void verifySrVersionsDescendingForStudy(String studyToken, int minRowCount) {
		List<Integer> versions = getSrVersionNumbersForStudy(studyToken)
		boolean countOk = versions.size() >= minRowCount
		ValidationReport.addValidationReportItem(SECTION_SUBMISSION_REQUESTS, 'SRF version row count', ">= " + minRowCount, String.valueOf(versions.size()), countOk ? 'Pass' : 'Fail')
		if (!countOk) {
			KeywordUtil.markFailed("Expected at least " + minRowCount + " version rows, got " + versions.size())
			return
		}
		for (int i = 1; i < versions.size(); i++) {
			if (versions[i] > versions[i - 1]) {
				KeywordUtil.markFailed("SRF versions not descending: " + versions)
				return
			}
		}
		ValidationReport.addValidationReportItem(SECTION_SUBMISSION_REQUESTS, 'SRF versions sort', 'descending', versions.toString(), 'Pass')
	}

	/**
	 * 4b: Reopen is visible only on the row with the highest SRF Version for the study; hidden on all other version rows.
	 * studyToken should match list Study cells (typically study abbreviation; see truncated-text-wrapper aria-label).
	 */
	@Keyword
	static void verifyReopenOnlyOnLatestSrVersionForStudy(String studyToken) {
		List<Integer> versions = getSrVersionNumbersForStudy(studyToken)
		if (versions.isEmpty()) {
			KeywordUtil.markFailed('verifyReopenOnlyOnLatestSrVersionForStudy: no SRF versions found for study token: ' + studyToken)
			return
		}
		int latest = versions.max()
		for (Integer v : versions) {
			assertReopenOnRowWithSrVersion(studyToken, v, v == latest)
		}
	}

	/**
	 * Assert Reopen control visibility on the single row matching studyToken (Study column) and srfVersion.
	 * Locates Reopen via Reopen-Btn Object Repository xpath scoped to the matched row.
	 * Sets implicit wait to 0 for the row scan so missing truncated-text wrappers and a missing Reopen
	 * button do not each block for the full driver timeout (same pattern as readSubmissionRequestsTableRowsFromDom).
	 */
	@Keyword
	static void assertReopenOnRowWithSrVersion(String studyToken, int srfVersion, boolean expectedVisible) {
		if (studyToken == null || studyToken.trim().length() < 3) {
			KeywordUtil.markFailed("assertReopenOnRowWithSrVersion: studyToken must be at least 3 characters.")
			return
		}
		List<String> headers = readGenericTableHeaderLabels()
		int studyCol = indexOfHeaderIgnoreCase(headers, 'Study')
		int srfCol = resolveSrfVersionColumnIndex(headers)
		if (studyCol < 0 || srfCol < 0) {
			KeywordUtil.markFailed("assertReopenOnRowWithSrVersion: Study or SRF Version column not found.")
			return
		}
		String token = studyToken.trim().toLowerCase()
		boolean rowFound = false
		boolean present = false
		WebDriver driver = DriverFactory.getWebDriver()
		try {
			driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0))
			for (WebElement row : getListTableRows()) {
				List<String> cells = rowCellTexts(row)
				if (cells.size() <= Math.max(studyCol, srfCol)) continue
				String studyCell = cells[studyCol] ?: ''
				if (!studyCell.toLowerCase().contains(token)) continue
				String verText = cells[srfCol]?.trim()
				if (!verText?.isInteger() || verText.toInteger() != srfVersion) continue
				rowFound = true
				String reopenXpath = TestRunner.givexpath('CRDC/AILocators/SubmissionRequests/List/Reopen-Btn')
				if (reopenXpath.startsWith('//')) reopenXpath = '.' + reopenXpath
				present = !row.findElements(By.xpath(reopenXpath)).isEmpty()
				break
			}
		} finally {
			driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10))
		}
		if (!rowFound) {
			KeywordUtil.markFailed("assertReopenOnRowWithSrVersion: no row for study token and SRF version " + srfVersion)
			return
		}
		String label = "Reopen on SRF version " + srfVersion
		if (present == expectedVisible) {
			ValidationReport.addValidationReportItem(SECTION_SUBMISSION_REQUESTS, label, String.valueOf(expectedVisible), String.valueOf(present), 'Pass')
		} else {
			ValidationReport.addValidationReportItem(SECTION_SUBMISSION_REQUESTS, label, String.valueOf(expectedVisible), String.valueOf(present), 'Fail')
			KeywordUtil.markFailed(label + ": expected " + expectedVisible + ", actual " + present)
		}
	}

	/**
	 * Open the first Submission Requests list row after filters are applied.
	 * Asserts at least one table row, clicks the row action, then waits for the status bar (works for View/read-only and Edit).
	 * @param action Optional. "view" (default) clicks Resume or View on the first row. "review" clicks Review (Fed Lead).
	 */
	@Keyword
	void openFirstSubmissionRequestFromList(String action = 'view') {
		KeywordUtil.logInfo("--- openFirstSubmissionRequestFromList: action=" + action + " ---")
		verifySubmissionRequestsFilterResults([expectAtLeastRows: 1] as Map<String, Object>)
		SubmissionRequest.clickFirstSubmissionRequestListRow(action)
		boolean statusBarReady = WebUI.waitForElementPresent(findTestObject('CRDC/AILocators/SubmissionRequests/StatusBar/Status-Lbl'), 40)
		if (!statusBarReady) {
			KeywordUtil.markFailed('openFirstSubmissionRequestFromList: status bar not visible after opening row (expected submission request form).')
		}
	}

	/**
	 * Navigate to the list, reset filters, filter by status, assert at least one row, then open the first row.
	 * Uses existing QA data; no fixed submission request id is required.
	 * @param status Status filter label exactly as shown in the list dropdown (e.g. Approved, In Progress, Rejected).
	 * @param action Optional. "view" (default) or "review" — see openFirstSubmissionRequestFromList.
	 */
	@Keyword
	void openFirstSubmissionRequestByStatus(String status, String action = 'view') {
		if (status == null || status.trim().isEmpty()) {
			KeywordUtil.markFailed("openFirstSubmissionRequestByStatus: status is required.")
			return
		}
		KeywordUtil.logInfo("--- openFirstSubmissionRequestByStatus: " + status + " ---")
		navigateToSubmissionRequestsList()
		resetSubmissionRequestsFilters()
		applySubmissionRequestsListFilters([status: status.trim()] as Map<String, String>)
		WebUI.delay(2)
		openFirstSubmissionRequestFromList(action)
	}
}
