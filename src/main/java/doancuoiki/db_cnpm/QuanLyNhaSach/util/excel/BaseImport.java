package doancuoiki.db_cnpm.QuanLyNhaSach.util.excel;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;

@Component
public class BaseImport<T> {

    public List<T> readExcelFile(InputStream inputStream, Class<T> clazz, String[] fields, boolean skipHeader) throws IOException, IllegalAccessException, InstantiationException, NoSuchMethodException, InvocationTargetException {
        List<T> result = new ArrayList<>();
        Workbook workbook = new XSSFWorkbook(inputStream);
        Sheet sheet = workbook.getSheetAt(0);

        int startRow = skipHeader ? 1 : 0;
        
        for (int rowIndex = startRow; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
            Row row = sheet.getRow(rowIndex);
            if (row == null) continue;

            T dataObject = clazz.getDeclaredConstructor().newInstance();
            boolean hasData = false;

            for (int colIndex = 0; colIndex < fields.length; colIndex++) {
                Cell cell = row.getCell(colIndex);
                if (cell == null) continue;

                try {
                    Field field = clazz.getDeclaredField(fields[colIndex]);
                    field.setAccessible(true);
                    
                    Object cellValue = getCellValue(cell);
                    
                    // Convert value to appropriate type
                    Object convertedValue = convertToFieldType(cellValue, field.getType());
                    field.set(dataObject, convertedValue);
                    hasData = true;
                    
                } catch (NoSuchFieldException e) {
                    System.err.println("Field not found: " + fields[colIndex]);
                } catch (Exception e) {
                    System.err.println("Error processing cell at row " + rowIndex + ", col " + colIndex + ": " + e.getMessage());
                }
            }

            if (hasData) {
                result.add(dataObject);
            }
        }

        workbook.close();
        return result;
    }

    private Object getCellValue(Cell cell) {
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue();
                } else {
                    return cell.getNumericCellValue();
                }
            case BOOLEAN:
                return cell.getBooleanCellValue();
            case FORMULA:
                return cell.getCellFormula();
            default:
                return "";
        }
    }

    private Object convertToFieldType(Object value, Class<?> fieldType) {
        if (value == null) return null;

        if (fieldType == String.class) {
            return value.toString();
        } else if (fieldType == Long.class || fieldType == long.class) {
            if (value instanceof Number) {
                return ((Number) value).longValue();
            }
            try {
                Double doubleValue = Double.parseDouble(value.toString());
                return doubleValue.longValue();
            } catch (NumberFormatException e) {
                return 0L;
            }
        } else if (fieldType == Integer.class || fieldType == int.class) {
            if (value instanceof Number) {
                return ((Number) value).intValue();
            }
            try {
                return Integer.parseInt(value.toString());
            } catch (NumberFormatException e) {
                return 0;
            }
        } else if (fieldType == Double.class || fieldType == double.class) {
            if (value instanceof Number) {
                return ((Number) value).doubleValue();
            }
            try {
                return Double.parseDouble(value.toString());
            } catch (NumberFormatException e) {
                return 0.0;
            }
        } else if (fieldType == Boolean.class || fieldType == boolean.class) {
            if (value instanceof Boolean) {
                return value;
            }
            return Boolean.parseBoolean(value.toString());
        }

        return value;
    }
}
