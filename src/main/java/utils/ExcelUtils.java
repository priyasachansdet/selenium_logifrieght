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

import configproperties.PropertiesFileReader;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ExcelUtils {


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

	// wrap Map in Object[] for TestNG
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

	public static List<String> getGeneratedInvoiceNumbers() {
		return new ArrayList<>(generatedInvoiceNumbers);
	}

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

	public static void updateConsignmentAndInvoice(String consignmentValue, String invoiceNumber) {
		String filePath = PropertiesFileReader.getProperty("upload.consignments.assign.invoice.file.path");
		String sheetName = "Sheet1";

		if ((consignmentValue == null || consignmentValue.trim().isEmpty()) &&
				(invoiceNumber == null || invoiceNumber.trim().isEmpty())) {
			System.out.println(" Both Consignment Number and Invoice Number are empty — skipping update.");
			return;
		}

		File file = new File(filePath);
		if (!file.exists()) {
			throw new RuntimeException(" Excel file not found at: " + filePath);
		}

		try (FileInputStream fis = new FileInputStream(file);
			 XSSFWorkbook workbook = new XSSFWorkbook(fis)) {

			Sheet sheet = workbook.getSheet(sheetName);
			if (sheet == null) {
				throw new RuntimeException(" Sheet not found: " + sheetName);
			}

			Row headerRow = sheet.getRow(0);
			if (headerRow == null) {
				throw new RuntimeException(" Header row missing in Excel!");
			}

			// 🔍 Find column indexes
			int consignmentCol = -1;
			int invoiceCol = -1;

			for (Cell cell : headerRow) {
				if (cell != null && cell.getCellType() == CellType.STRING) {
					String header = cell.getStringCellValue().trim();
					if (header.equalsIgnoreCase("Consignment Number")) {
						consignmentCol = cell.getColumnIndex();
					} else if (header.equalsIgnoreCase("Invoice Number")) {
						invoiceCol = cell.getColumnIndex();
					}
				}
			}

			if (consignmentCol == -1 && invoiceCol == -1) {
				throw new RuntimeException(" Neither 'Consignment Number' nor 'Invoice Number' columns found!");
			}

			// ✅ Target row (row 1, below header)
			int targetRowIndex = 1;
			Row targetRow = sheet.getRow(targetRowIndex);
			if (targetRow == null) {
				targetRow = sheet.createRow(targetRowIndex);
			}

			//  Update Consignment Number
			if (consignmentValue != null && !consignmentValue.trim().isEmpty() && consignmentCol != -1) {
				Cell consignmentCell = targetRow.getCell(consignmentCol);
				if (consignmentCell == null) {
					consignmentCell = targetRow.createCell(consignmentCol, CellType.STRING);
				}
				consignmentCell.setCellValue(consignmentValue);
				System.out.println("✅ Updated Consignment Number: " + consignmentValue);
			}

			//  Update Invoice Number
			if (invoiceNumber != null && !invoiceNumber.trim().isEmpty() && invoiceCol != -1) {
				Cell invoiceCell = targetRow.getCell(invoiceCol);
				if (invoiceCell == null) {
					invoiceCell = targetRow.createCell(invoiceCol, CellType.STRING);
				}
				invoiceCell.setCellValue(invoiceNumber);
				System.out.println("✅ Updated Invoice Number: " + invoiceNumber);
			}

			//  Save changes
			try (FileOutputStream fos = new FileOutputStream(file)) {
				workbook.write(fos);
			}

			System.out.println("📁 Excel updated successfully at: " + filePath);

		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("❌ Error while updating Excel: " + e.getMessage());
		}
	}
	//Revise Customer Charge file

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
}