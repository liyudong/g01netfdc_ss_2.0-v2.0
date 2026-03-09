package com.data.common.utils;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * @author Liu Haochen
 * @date 2021/12/9 17:22
 */
public class ExcelRead {
    // 日志输出
    private static Logger logger = LoggerFactory.getLogger(ExcelRead.class);
    // 定义excel类型
    private static final String XLS = "xls";
    private static final String XLSX = "xlsx";

    /**
     * 根据文件后缀名类型获取对应的工作簿对象
     *
     * @param inputStream 读取文件的输入流
     * @param fileType    文件后缀名类型（xls或xlsx）
     * @return 包含文件数据的工作簿对象
     */
    private static Workbook getWorkbook(InputStream inputStream, String fileType) throws Exception {
        Workbook workbook = null;
        // Workbook workbook = null;
        if (fileType.equalsIgnoreCase(XLS)) {
            workbook = new HSSFWorkbook(inputStream);
        } else {
            workbook = WorkbookFactory.create(inputStream);
        }
        return workbook;
    }


    /**
     * 将单元格内容转换为字符串
     *
     * @param cell
     * @return
     */
    private static String convertCellValueToString(Cell cell) {
        if (cell == null) {
            return null;
        }
        String returnValue = null;
        switch (cell.getCellType()) {
            case NUMERIC:   // 数字
                Double doubleValue = cell.getNumericCellValue();
                // 格式化科学计数法，取一位整数，如取小数，值如0.0,取小数点后几位就写几个0
                // DecimalFormat df = new DecimalFormat();
                // returnValue = df.format(doubleValue);
                returnValue = String.valueOf(doubleValue);
                break;
            case STRING:    // 字符串
                returnValue = cell.getStringCellValue();
                break;
            case BOOLEAN:   // 布尔
                Boolean booleanValue = cell.getBooleanCellValue();
                returnValue = booleanValue.toString();
                break;
            case BLANK:     // 空值
                break;
            case FORMULA:   // 公式
                returnValue = cell.getCellFormula();
                break;
            case ERROR:     // 故障
                break;
            default:
                break;
        }
        return returnValue;
    }

    /**
     * 处理Excel内容转为List<Map<String,Object>>输出 workbook：已连接的工作薄 StatrRow：读取的开始行数（默认填0，0开始,传过来是EXcel的行数值默认从1开始，这里已处理减1）
     * EndRow：读取的结束行数（填-1为全部） ExistTop:是否存在头部（如存在则读取数据时会把头部拼接到对应数据，若无则为当前列数）
     */
    private static List<List<Map<String, Object>>> HandleData(Workbook workbook, int StatrRow, int EndRow, boolean ExistTop, String SheetNum) {
        // 声明返回结果集result
        List<List<Map<String, Object>>> result = new ArrayList<>();
        // 解析sheet（sheet是Excel脚页）
        if (SheetNum == "-1") {
            Integer[] SheetNumArray = new Integer[workbook.getNumberOfSheets()];
            for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                SheetNumArray[i] = i;
            }
            result = ReadData(workbook, StatrRow, EndRow, ExistTop, SheetNumArray);
        } else {
            String[] split = SheetNum.split(",");
            Integer[] SheetNumArray = new Integer[split.length];
            for (int i = 0; i < split.length; i++) {
                SheetNumArray[i] = Integer.valueOf(split[i]);
            }
            result = ReadData(workbook, StatrRow, EndRow, ExistTop, SheetNumArray);
        }
        return result;
    }


    /**
     * HandleData函数数据读取实际操作的抽离部分
     */
    private static List<List<Map<String, Object>>> ReadData(Workbook workbook, int StatrRow, int EndRow, boolean ExistTop, Integer[] SheetNumArray) {
        // 声明返回结果集result
        List<List<Map<String, Object>>> result = new ArrayList<>();
        // 声明一个Excel头部函数
        ArrayList<String> top = new ArrayList<>();
        for (int sheetNum = 0; sheetNum < SheetNumArray.length; sheetNum++) {
            // 声明中间返回结果集result
            List<Map<String, Object>> middleResult = new ArrayList<>();
            Sheet sheet = workbook.getSheetAt(SheetNumArray[sheetNum]);
            // 校验sheet是否合法
            if (sheet == null) {
                continue;
            }
            // 如存在头部，处理头部数据
            if (ExistTop) {
                int firstRowNum = sheet.getFirstRowNum();
                Row firstRow = sheet.getRow(firstRowNum);
                if (null == firstRow) {
                    logger.warn("解析Excel失败，在第一行没有读取到任何数据！");
                }
                for (int i = 0; i < firstRow.getLastCellNum(); i++) {
                    top.add(convertCellValueToString(firstRow.getCell(i)));
                }
            }
            // 处理Excel数据内容
            int endRowNum;
            // 获取结束行数
            if (EndRow == -1) {
                endRowNum = sheet.getPhysicalNumberOfRows();
            } else {
                endRowNum = EndRow <= sheet.getPhysicalNumberOfRows() ? EndRow : sheet.getPhysicalNumberOfRows();
            }
            // 遍历行数
            for (int i = StatrRow - 1; i < endRowNum; i++) {
                Row row = sheet.getRow(i);
                if (null == row) {
                    continue;
                }
                Map<String, Object> map = new HashMap<>();
                // 获取所有列数据
                for (int y = 0; y < row.getLastCellNum(); y++) {
                    if (top.size() > 0) {
                        if (top.size() >= y) {
                            map.put(top.get(y), convertCellValueToString(row.getCell(y)));
                        } else {
                            map.put(String.valueOf(y + 1), convertCellValueToString(row.getCell(y)));
                        }
                    } else {
                        map.put(String.valueOf(y + 1), convertCellValueToString(row.getCell(y)));
                    }
                }
                middleResult.add(map);
            }
            result.add(middleResult);
        }
        return result;
    }

    /**
     * 方法一 根据行数和列数读取Excel fileName:Excel文件路径 StatrRow：读取的开始行数（默认填0） EndRow：读取的结束行数（填-1为全部）
     * ExistTop:是否存在头部（如存在则读取数据时会把头部拼接到对应数据，若无则为当前列数） SheetNum:Excel工作表页数，以,分割，全选为-1(从0开始的整数，就是Excel下面那个sheet)
     * 返回一个List<List<Map<String,Object>>>
     */
    public static List<List<Map<String, Object>>> ReadExcelByRC(String fileName, int StatrRow, int EndRow, boolean ExistTop, String SheetNum) {
        // 判断输入的开始值是否大于等0
        if (StatrRow < 0) {
            logger.warn("输入的开始行值小于0，请重新输入");
            return null;
        }
        // 判断输入的开始值是否少于等于结束值
        if (StatrRow > EndRow && EndRow != -1) {
            logger.warn("输入的开始行值比结束行值大，请重新输入正确的行数");
            return null;
        }
        if (SheetNum == null || SheetNum.isEmpty() || "".equals(SheetNum)) {
            logger.warn("请输入需要读取的Sheet页数，页数从0开始");
            return null;
        }
        // 声明返回的结果集
        List<List<Map<String, Object>>> result = new ArrayList<>();
        // 声明一个工作薄
        Workbook workbook = null;
        // 声明一个文件输入流
        FileInputStream inputStream = null;
        try {
            // 获取Excel后缀名，判断文件类型
            String fileType = fileName.substring(fileName.lastIndexOf(".") + 1);
            // 获取Excel文件
            File excelFile = new File(fileName);
            if (!excelFile.exists()) {
                logger.warn("指定的Excel文件不存在！");
                return null;
            }
            // 获取Excel工作簿
            inputStream = new FileInputStream(excelFile);
            workbook = getWorkbook(inputStream, fileType);
            // 处理Excel内容
            result = HandleData(workbook, StatrRow, EndRow, ExistTop, SheetNum);
        } catch (Exception e) {
            logger.warn("解析Excel失败，文件名：" + fileName + " 错误信息：" + e.getMessage());
        } finally {
            try {
                if (null != workbook) {
                    workbook.close();
                }
                if (null != inputStream) {
                    inputStream.close();
                }
            } catch (Exception e) {
                logger.warn("关闭数据流出错！错误信息：" + e.getMessage());
                return null;
            }
        }
        return result;
    }


    /**==============================================================================================================================**/


}

