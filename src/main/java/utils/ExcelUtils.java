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

	    private interface Generator {
	        String generate();
	    }
	
	
	
	// "This is the updated method based on all company file uploads, mainly for invoice and delivery number updates."
	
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

}
	

