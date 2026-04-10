package utils;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import configproperties.PropertiesFileReader;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.util.HashSet;
import java.util.Set;

public class ExcelUtils {

	/**
	 * Reads data from a given Excel sheet and returns it as a List of Maps (header -> cell value).
	 * <p>
	 * USED IN: {@link utils.DataProviderManager} — called internally by {@link #getTestData(String, String)}
	 * to supply test data for all TestNG @DataProvider methods across the framework.
	 * </p>
	 *
	 * @param excelPath Path to the Excel (.xlsx) file
	 * @param sheetName Name of the sheet to read
	 * @return List of row data where each row is a Map of column header to cell value
	 */
	public static List<Map<String, String>> readExcel(String excelPath, String sheetName) throws IOException {
		FileInputStream fis = new FileInputStream(excelPath);
		XSSFWorkbook workbook = null;


		List<Map<String, String>> dataList = new ArrayList<>();

		try {
			workbook = new XSSFWorkbook(fis);
			XSSFSheet sheet = workbook.getSheet(sheetName);

			for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
				System.out.println("Sheet " + i + ": " + workbook.getSheetName(i));
			}

			if (sheet == null) {
				throw new IllegalArgumentException(" Sheet not found: " + sheetName);
			}

			Row headerRow = sheet.getRow(0);
			if (headerRow == null) {
				throw new IllegalStateException(" No header row found in sheet: " + sheetName);
			}

			int colCount = headerRow.getPhysicalNumberOfCells();
			int rowCount = sheet.getPhysicalNumberOfRows();

			for (int i = 1; i < rowCount; i++) {
				Row row = sheet.getRow(i);
				if (row == null) continue;

				Map<String, String> data = new LinkedHashMap<>();
				for (int j = 0; j < colCount; j++) {
					String key = headerRow.getCell(j).getStringCellValue().trim();
					String value = getCellValue(row.getCell(j));
					data.put(key, value);
				}
				dataList.add(data);
			}

		} finally {
			if (workbook != null) workbook.close();
			fis.close();
		}

		return dataList;
	}

	/**
	 * Wraps each Excel row (Map) into Object[] for TestNG @DataProvider consumption.
	 * <p>
	 * USED IN: {@link utils.DataProviderManager} — used by all @DataProvider methods, e.g.,
	 * OBconsignmentData, pfizerConsignmentusingUpload, plannerData, challanData,
	 * AsobCCusingufData, AsobPickupCusingUfData, IBpickupRqData, IBFTLConsignmentData,
	 * FTLPlannerData, FTLChallanData, MllConsignmentData, MllPlannerData, MllChallanData,
	 * IBPtlConsignmentData, IBptlPlannerData, IBPTLChallanData.
	 * </p>
	 *
	 * @param path      Path to the Excel (.xlsx) file
	 * @param sheetName Name of the sheet to read
	 * @return 2D Object array where each element is a single-element array containing a row Map
	 */
	public static Object[][] getTestData(String path, String sheetName) throws IOException {
		List<Map<String, String>> dataList = readExcel(path, sheetName);
		System.out.println("Number of data rows read from Excel: " + dataList.size());
		Object[][] data = new Object[dataList.size()][1];
		for (int i = 0; i < dataList.size(); i++) {
			data[i][0] = dataList.get(i);
		}
		return data;
	}

	private static String getCellValue(Cell cell) {
		if (cell == null) return "";
		switch (cell.getCellType()) {
			case STRING:
				return cleanString(cell.getStringCellValue());
			case NUMERIC:
				double d = cell.getNumericCellValue();
				if (d == (long) d) {
					return String.valueOf((long) d);
				} else {
					return String.valueOf(d);
				}
			case BOOLEAN:
				return String.valueOf(cell.getBooleanCellValue());
			default:
				return "";
		}
	}

	private static String cleanString(String input) {
		return input == null ? "" : input.trim().replaceAll("\\u00A0", "").replaceAll("\\s+", " ");
	}

	/**
	 * Randomly updates all invoice number values in the 'invoiceNumber' column of the first sheet.
	 * Generates random integers (up to 1,000,000) for each data row.
	 * <p>
	 * USED IN: Currently not called from any active test class (standalone/utility method).
	 * Can be used wherever a quick random numeric invoice number update is needed in any Excel file.
	 * </p>
	 *
	 * @param excelFilePath Full path to the Excel file to update
	 */
	//This method for the any value update Randomly in excel sheet

	public static void updateInvoiceNumber(String excelFilePath) throws IOException {
		FileInputStream fis = new FileInputStream(new File(excelFilePath));
		Workbook workbook = new XSSFWorkbook(fis);
		Sheet sheet = workbook.getSheetAt(0);


		Row headerRow = sheet.getRow(0);
		int invoiceNumberColumnIndex = -1;

		for (int i = 0; i < headerRow.getPhysicalNumberOfCells(); i++) {
			if (headerRow.getCell(i).getStringCellValue().equalsIgnoreCase("invoiceNumber")) {
				invoiceNumberColumnIndex = i;
				break;
			}
		}

		if (invoiceNumberColumnIndex == -1) {
			System.out.println("Column 'invoiceNumber' not found in the Excel sheet!");
			return;
		}

		Random random = new Random();
		for (int i = 1; i < sheet.getPhysicalNumberOfRows(); i++) {
			Row row = sheet.getRow(i);
			if (row != null) {
				int randomInvoiceNumber = random.nextInt(1000000);
				Cell invoiceCell = row.getCell(invoiceNumberColumnIndex);

				if (invoiceCell == null) {
					invoiceCell = row.createCell(invoiceNumberColumnIndex);
				}
				invoiceCell.setCellValue(randomInvoiceNumber);
			}
		}

		FileOutputStream fos = new FileOutputStream(new File(excelFilePath));
		workbook.write(fos);
		fos.close();
		fis.close();
	}


	//for updating Delivery Number,Invoice Number,Eway Bill Number for Upload Functionality 


	public static List<String> generatedInvoiceNumbers = new ArrayList<>();
	private static final Map<String, Generator> columnGenerators = new LinkedHashMap<>();

	static {
		columnGenerators.put("Delivery Number", () -> "DN" + getRandomNumber(1000000, 9999999));
		columnGenerators.put("Invoice Number", () -> {
			String invoice = "INV" + getRandomNumber(100000, 999999);
			generatedInvoiceNumbers.add(invoice);
			return invoice;
		});
		columnGenerators.put("Inventory Reference", () -> "INR" + getRandomNumber(100000, 999999));
		columnGenerators.put("Eway Bill Number", () -> "EWBN2405" + getRandomNumber(100, 999));
	}

	/**
	 * Returns a copy of the list of invoice numbers generated during the last {@link #updateExcel(String, String)} call.
	 * <p>
	 * USED IN:
	 * <ul>
	 *   <li>{@code testCases.ConsignmentCreationUsingUploadFile} — retrieves generated invoice numbers after upload file update</li>
	 *   <li>{@code testCases.TMSOutBoundFileUpload} — retrieves generated invoice numbers after outbound upload file update</li>
	 *   <li>{@code testCases.TMSPickupReqFileUpload} — referenced but currently commented out</li>
	 * </ul>
	 * </p>
	 *
	 * @return List of INV-prefixed invoice numbers generated in the last updateExcel run
	 */
	public static List<String> getGeneratedInvoiceNumbers() {
		return new ArrayList<>(generatedInvoiceNumbers);
	}

	/**
	 * Reads the input Excel file and generates new random values for columns:
	 * "Delivery Number" (DN...), "Invoice Number" (INV...), "Inventory Reference" (INR...), "Eway Bill Number" (EWBN...).
	 * Writes the updated data to the output file path (can be the same as input for in-place update).
	 * Generated invoice numbers are stored in {@link #generatedInvoiceNumbers} and can be retrieved via
	 * {@link #getGeneratedInvoiceNumbers()}.
	 * <p>
	 * USED IN:
	 * <ul>
	 *   <li>{@code testCases.ConsignmentCreationUsingUploadFile} — updates upload file before consignment creation via file upload</li>
	 *   <li>{@code testCases.TMSOutBoundFileUpload} — updates upload file before outbound consignment file upload</li>
	 *   <li>{@code testCases.TMSPickupReqFileUpload} — referenced but currently commented out</li>
	 * </ul>
	 * </p>
	 *
	 * @param inputFilePath  Path to the source Excel file
	 * @param outputFilePath Path to write the updated Excel file (pass same path for in-place update)
	 */
	public static void updateExcel(String inputFilePath, String outputFilePath) throws IOException {
		try (FileInputStream fis = new FileInputStream(inputFilePath);
			 Workbook workbook = new XSSFWorkbook(fis)) {

			Sheet sheet = workbook.getSheetAt(0);
			Row headerRow = sheet.getRow(0);
			if (headerRow == null) throw new IllegalArgumentException("Header row is missing.");

			Map<String, Integer> columnIndexes = new HashMap<>();
			for (Cell cell : headerRow) {
				String columnName = cell.getStringCellValue().trim();
				if (columnGenerators.containsKey(columnName)) {
					columnIndexes.put(columnName, cell.getColumnIndex());
				}
			}

			for (String col : columnGenerators.keySet()) {
				if (!columnIndexes.containsKey(col)) {
					throw new IllegalArgumentException("Missing expected column in Excel: " + col);
				}
			}

			generatedInvoiceNumbers.clear();

			int firstDataRowIndex = 1;
			for (int i = firstDataRowIndex; i <= sheet.getLastRowNum(); i++) {
				Row row = sheet.getRow(i);
				if (row == null) continue;

				Cell checkCell = row.getCell(0);
				if (checkCell == null || checkCell.getCellType() == CellType.BLANK || checkCell.toString().trim().isEmpty()) {
					continue;
				}

				for (Map.Entry<String, Generator> entry : columnGenerators.entrySet()) {
					String colName = entry.getKey();
					int colIndex = columnIndexes.get(colName);
					Cell cell = row.getCell(colIndex);
					if (cell == null) {
						cell = row.createCell(colIndex);
					}
					cell.setCellValue(entry.getValue().generate());
				}
			}

			try (FileOutputStream fos = new FileOutputStream(outputFilePath)) {
				workbook.write(fos);
			}
		}
	}

	private static int getRandomNumber(int min, int max) {
		return new Random().nextInt((max - min) + 1) + min;
	}

	/**
	 * Updates all sheets in the given Excel file in-place by generating new unique
	 * "Delivery Number" (DLV...) and "Invoice Number" (INV...) values using an incrementing counter.
	 * Rows without data are skipped. Returns the list of all generated invoice numbers.
	 * <p>
	 * USED IN:
	 * <ul>
	 *   <li>{@code testCases.FileUploadForMllConsignmentCreation} — updates MLL consignment upload file
	 *       before file-based consignment creation, and returns invoice numbers for downstream validation</li>
	 * </ul>
	 * </p>
	 *
	 * @param filePath Path to the Excel file to update in-place
	 * @return List of INV-prefixed invoice numbers generated and written into the file
	 */
	public static List<String> updateDeliveryAndInvoiceNumbersInPlace(String filePath) {
		List<String> invoiceNumbers = new ArrayList<>();

		try (FileInputStream fis = new FileInputStream(filePath);
			 Workbook workbook = new XSSFWorkbook(fis)) {

			for (int s = 0; s < workbook.getNumberOfSheets(); s++) {
				Sheet sheet = workbook.getSheetAt(s);
				Row headerRow = sheet.getRow(0);
				if (headerRow == null) continue;

				int deliveryNumberCol = -1;
				int invoiceNumberCol = -1;

				for (Cell cell : headerRow) {
					String normalized = normalizeHeader(cell.getStringCellValue());
					if (normalized.equals("deliverynumber")) {
						deliveryNumberCol = cell.getColumnIndex();
					} else if (normalized.equals("invoicenumber")) {
						invoiceNumberCol = cell.getColumnIndex();
					}
				}

				if (deliveryNumberCol == -1 || invoiceNumberCol == -1) {
					System.out.println("Skipping sheet '" + sheet.getSheetName() + "': Required headers not found.");
					continue;
				}

				int physicalRows = sheet.getPhysicalNumberOfRows();
				System.out.println("Total physical rows in sheet " + sheet.getSheetName() + ": " + physicalRows);

				Random random = new Random();

				long baseNumber = 100000 + random.nextInt(900000);
				long counter = random.nextInt(10);

				for (int i = 1; i < physicalRows; i++) {
					Row row = sheet.getRow(i);
					if (row == null) continue;

					boolean hasData = false;
					for (Cell cell : row) {
						if (cell != null && cell.getCellType() != CellType.BLANK) {
							hasData = true;
							break;
						}
					}
					if (!hasData) continue;

					// Generate unique invoice and delivery numbers by incrementing counter
					String newInvoiceNumber = "INV" + (baseNumber + counter);
					String newDeliveryNumber = "DLV" + (baseNumber + counter);

					// Update delivery number cell
					Cell deliveryCell = row.getCell(deliveryNumberCol);
					if (deliveryCell == null) deliveryCell = row.createCell(deliveryNumberCol);
					deliveryCell.setCellValue(newDeliveryNumber);

					// Update invoice number cell
					Cell invoiceCell = row.getCell(invoiceNumberCol);
					if (invoiceCell == null) invoiceCell = row.createCell(invoiceNumberCol);
					invoiceCell.setCellValue(newInvoiceNumber);

					// Store the invoice number
					invoiceNumbers.add(newInvoiceNumber);

					System.out.println("Row " + i + " updated with Invoice Number: " + newInvoiceNumber);

					counter++; // increment counter for next row
				}

				System.out.println("Updated sheet: " + sheet.getSheetName());
			}

			try (FileOutputStream fos = new FileOutputStream(filePath)) {
				workbook.write(fos);
				System.out.println("File updated in-place: " + filePath);
			}

			System.out.println("All updated invoice numbers:");
			invoiceNumbers.forEach(System.out::println);

		} catch (IOException e) {
			System.err.println("Error processing the file: " + e.getMessage());
			e.printStackTrace();
		}

		return invoiceNumbers;
	}

	private static String normalizeHeader(String header) {
		return header == null ? "" : header.replaceAll("\\s+", "").toLowerCase();
	}

	private interface Generator {
		String generate();
	}

	/**
	 * Convenience overload — updates a single consignment number and invoice number in the
	 * assign-invoice Excel upload file. Delegates to {@link #updateConsignmentsAndInvoice(List, String)}.
	 * <p>
	 * USED IN:
	 * <ul>
	 *   <li>{@code testCases.AssignInvoiceFileUploadforPickupTest} — prepares the invoice upload file
	 *       for a single consignment before performing the assign-invoice file upload action</li>
	 *   <li>{@code testCases.TMSAssignInvoiceFileUploadTest_TestCase} — prepares the invoice upload file
	 *       for a single consignment before performing the TMS assign-invoice file upload action</li>
	 * </ul>
	 * </p>
	 *
	 * @param consignmentValue The consignment number to write into the upload file
	 * @param invoiceNumber    The invoice number to associate with the consignment
	 */
	public static void updateConsignmentAndInvoice(String consignmentValue, String invoiceNumber) {
		List<String> consignmentValues = new ArrayList<>();
		consignmentValues.add(consignmentValue);
		updateConsignmentsAndInvoice(consignmentValues, invoiceNumber);
	}

	private static String generateUniqueInvoiceNumber(Set<String> usedInvoiceNumbers) {
		String generatedInvoiceNumber;
		do {
			generatedInvoiceNumber = "INV" + CommonUtils.generateSixDigitNumber();
		} while (usedInvoiceNumbers.contains(generatedInvoiceNumber));
		usedInvoiceNumbers.add(generatedInvoiceNumber);
		return generatedInvoiceNumber;
	}
	/**
	 * Updates the assign-invoice Excel upload file with a list of consignment numbers and their
	 * corresponding invoice numbers. Also fills in today's invoice date and a random invoice value.
	 * If multiple consignments are provided, each row gets a unique auto-generated invoice number.
	 * Clears all previous data rows before writing new data.
	 * <p>
	 * USED IN:
	 * <ul>
	 *   <li>{@code testCases.AssignInvoiceFileUploadforPickupTest} — via {@link #updateConsignmentAndInvoice(String, String)}
	 *       for single-consignment invoice assignment</li>
	 *   <li>{@code testCases.TMSAssignInvoiceFileUploadTest_TestCase} — via {@link #updateConsignmentAndInvoice(String, String)}
	 *       for single-consignment invoice assignment</li>
	 *   <li>{@code testCases.MultipleLrWithSingleTrip} — called directly with a list of LR numbers and
	 *       null invoice (auto-generates unique invoice numbers per row for multi-LR trip assignment)</li>
	 * </ul>
	 * </p>
	 *
	 * @param consignmentValues List of consignment numbers to write into the upload file
	 * @param invoiceNumber     Invoice number to use (ignored/auto-generated when multiple consignments are provided or when null/blank)
	 * @return List of invoice numbers written into the file
	 */
	public static List<String> updateConsignmentsAndInvoice(List<String> consignmentValues, String invoiceNumber) {

		String filePath = PropertiesFileReader.getProperty("upload.consignments.assign.invoice.file.path");
		List<String> updatedInvoices = new ArrayList<>();
		String sheetName = "Sheet1";

		if (consignmentValues == null || consignmentValues.isEmpty()) {
			throw new IllegalArgumentException("Consignment list cannot be empty for invoice upload.");
		}

		boolean hasAtLeastOneConsignment = consignmentValues.stream()
				.anyMatch(value -> value != null && !value.trim().isEmpty());

		if (!hasAtLeastOneConsignment && (invoiceNumber == null || invoiceNumber.trim().isEmpty())) {
			System.out.println("Both consignment numbers and invoice number are empty — skipping update.");
			return updatedInvoices;
		}

		File file = new File(filePath);
		if (!file.exists()) {
			throw new RuntimeException("Excel file not found at: " + filePath);
		}

		try (FileInputStream fis = new FileInputStream(file);
			 XSSFWorkbook workbook = new XSSFWorkbook(fis)) {

			Sheet sheet = workbook.getSheet(sheetName);
			if (sheet == null) {
				throw new RuntimeException("Sheet not found: " + sheetName);
			}

			Row headerRow = sheet.getRow(0);
			if (headerRow == null) {
				throw new RuntimeException("Header row missing in Excel!");
			}

			int consignmentCol = -1;
			int invoiceCol = -1;
			int invoiceDateCol = -1;
			int invoiceValueCol = -1;

			for (Cell cell : headerRow) {
				if (cell != null && cell.getCellType() == CellType.STRING) {

					String normalizedHeader = normalizeHeader(cell.getStringCellValue());

					if (normalizedHeader.equals("consignmentnumber")) {
						consignmentCol = cell.getColumnIndex();
					}
					else if (normalizedHeader.equals("invoicenumber")) {
						invoiceCol = cell.getColumnIndex();
					}
					else if (normalizedHeader.equals("invoicedate")) {
						invoiceDateCol = cell.getColumnIndex();
					}
					else if (normalizedHeader.equals("invoicevalue")) {
						invoiceValueCol = cell.getColumnIndex();
					}
				}
			}

			if (consignmentCol == -1 && invoiceCol == -1) {
				throw new RuntimeException("Neither 'Consignment Number' nor 'Invoice Number' columns found!");
			}

			// Clear previous data
			for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {

				Row row = sheet.getRow(rowIndex);
				if (row == null) continue;

				if (consignmentCol != -1) {
					Cell cell = row.getCell(consignmentCol);
					if (cell != null) cell.setBlank();
				}

				if (invoiceCol != -1) {
					Cell cell = row.getCell(invoiceCol);
					if (cell != null) cell.setBlank();
				}

				if (invoiceDateCol != -1) {
					Cell cell = row.getCell(invoiceDateCol);
					if (cell != null) cell.setBlank();
				}

				if (invoiceValueCol != -1) {
					Cell cell = row.getCell(invoiceValueCol);
					if (cell != null) cell.setBlank();
				}
			}

			String invoiceDate = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
			Random random = new Random();
			Set<String> usedInvoiceNumbers = new HashSet<>();

			int targetRowIndex = 1;

			for (String consignmentValue : consignmentValues) {

				Row targetRow = sheet.getRow(targetRowIndex);

				if (targetRow == null) {
					targetRow = sheet.createRow(targetRowIndex);
				}

				String rowInvoiceNumber = invoiceNumber;

				if (consignmentValues.size() > 1 || rowInvoiceNumber == null || rowInvoiceNumber.trim().isEmpty()) {
					rowInvoiceNumber = generateUniqueInvoiceNumber(usedInvoiceNumbers);
				}

				updatedInvoices.add(rowInvoiceNumber);

				// Consignment
				if (consignmentCol != -1) {
					Cell consignmentCell = targetRow.getCell(consignmentCol);
					if (consignmentCell == null) {
						consignmentCell = targetRow.createCell(consignmentCol, CellType.STRING);
					}
					consignmentCell.setCellValue(consignmentValue == null ? "" : consignmentValue.trim());
				}

				// Invoice Number
				if (invoiceCol != -1) {
					Cell invoiceCell = targetRow.getCell(invoiceCol);
					if (invoiceCell == null) {
						invoiceCell = targetRow.createCell(invoiceCol, CellType.STRING);
					}
					invoiceCell.setCellValue(rowInvoiceNumber);
				}

				// Invoice Date
				if (invoiceDateCol != -1) {
					Cell invoiceDateCell = targetRow.getCell(invoiceDateCol);
					if (invoiceDateCell == null) {
						invoiceDateCell = targetRow.createCell(invoiceDateCol, CellType.STRING);
					}
					invoiceDateCell.setCellValue(invoiceDate);
				}

				// Invoice Value
				if (invoiceValueCol != -1) {
					Cell invoiceValueCell = targetRow.getCell(invoiceValueCol);
					if (invoiceValueCell == null) {
						invoiceValueCell = targetRow.createCell(invoiceValueCol, CellType.NUMERIC);
					}
					invoiceValueCell.setCellValue(100 + random.nextInt(9900));
				}

				System.out.println(
						"Updated row " + targetRowIndex +
								" with Consignment Number: " + consignmentValue +
								" and Invoice Number: " + rowInvoiceNumber
				);

				targetRowIndex++;
			}

			try (FileOutputStream fos = new FileOutputStream(file)) {
				workbook.write(fos);
			}

			System.out.println("Excel updated successfully at: " + filePath);

		}
		catch (Exception e) {

			e.printStackTrace();
			System.out.println("Error while updating Excel: " + e.getMessage());
			return updatedInvoices;
		}

		return updatedInvoices;
	}
	/**
	 * Updates the bulk recompute customer charges Excel upload file with the given consignment (LR) number
	 * and a randomly generated freight charge value (between 100 and 999).
	 * Always writes to row index 1 (first data row) of "Sheet1".
	 * <p>
	 * USED IN:
	 * <ul>
	 *   <li>{@code testCases.TMSReviseCustomeChargesFileUploadTest} — prepares the bulk recompute customer
	 *       charges upload file with the consignment number and a random freight charge before performing
	 *       the revise customer charges file upload action. Returns the generated freight charge for
	 *       downstream validation.</li>
	 * </ul>
	 * </p>
	 *
	 * @param consignmentValue The LR/consignment number to write into the "Number" column
	 * @return The randomly generated freight charge value written into the file
	 */
	public static int updateLRandCharges(String consignmentValue) {

		String filePath = PropertiesFileReader
				.getProperty("upload.bulk.recompute.customer.file.path");
		String sheetName = "Sheet1";

		int randomFreight = 0;
		File file = new File(filePath);

		try (FileInputStream fis = new FileInputStream(file);
			 XSSFWorkbook workbook = new XSSFWorkbook(fis)) {

			Sheet sheet = workbook.getSheet(sheetName);
			Row headerRow = sheet.getRow(0);

			int numberCol = -1;
			int freightChargeCol = -1;

			for (Cell cell : headerRow) {

				String header = cell.getStringCellValue().trim();

				if (header.equalsIgnoreCase("Number")) {
					numberCol = cell.getColumnIndex();
				}

				if (header.equalsIgnoreCase("Freight Charge")) {
					freightChargeCol = cell.getColumnIndex();
				}
			}

			Row targetRow = sheet.getRow(1);
			if (targetRow == null) {
				targetRow = sheet.createRow(1);
			}

			Cell numberCell = targetRow.getCell(numberCol);
			if (numberCell == null) {
				numberCell = targetRow.createCell(numberCol);
			}
			numberCell.setCellValue(consignmentValue);

			// Generate random freight
			randomFreight = 100 + new java.util.Random().nextInt(900);

			Cell freightCell = targetRow.getCell(freightChargeCol);
			if (freightCell == null) {
				freightCell = targetRow.createCell(freightChargeCol);
			}
			freightCell.setCellValue(randomFreight);
		//	File file = new File(filePath);

			try (FileOutputStream fos = new FileOutputStream(file)) {
				workbook.write(fos);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return randomFreight;
	}

	/**
	 * Writes the generated LR/consignment number into the first column (column index 0)
	 * of the first data row (row index 1) for the given upload Excel file.
	 * This is a standalone helper and does not alter any existing update methods.
	 *
	 * @param filePath Path to the target Excel file
	 * @param lrValue  Generated LR value to write
	 */
	public static void writeGeneratedLRToFirstColumn(String filePath, String lrValue) {
		if (filePath == null || filePath.trim().isEmpty()) {
			throw new IllegalArgumentException("Excel file path cannot be null/blank");
		}
		if (lrValue == null || lrValue.trim().isEmpty()) {
			throw new IllegalArgumentException("LR value cannot be null/blank");
		}

		File file = new File(filePath);
		if (!file.exists()) {
			throw new RuntimeException("Excel file not found at: " + filePath);
		}

		try (FileInputStream fis = new FileInputStream(file);
			 XSSFWorkbook workbook = new XSSFWorkbook(fis)) {

			Sheet sheet = workbook.getSheetAt(0);
			if (sheet == null) {
				throw new RuntimeException("Sheet not found in file: " + filePath);
			}

			Row targetRow = sheet.getRow(1);
			if (targetRow == null) {
				targetRow = sheet.createRow(1);
			}

			Cell firstColumnCell = targetRow.getCell(0);
			if (firstColumnCell == null) {
				firstColumnCell = targetRow.createCell(0, CellType.STRING);
			}
			firstColumnCell.setCellValue(lrValue.trim());

			try (FileOutputStream fos = new FileOutputStream(file)) {
				workbook.write(fos);
			}

			System.out.println("LR written to first column successfully. File: " + filePath + ", LR: " + lrValue);

		} catch (IOException e) {
			throw new RuntimeException("Failed to write LR to first column for file: " + filePath, e);
		}
	}
}
