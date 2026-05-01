package com.hotel.service;

import com.hotel.model.Room;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.BaseColor;
import com.hotel.model.Inventory;
import com.hotel.service.RoomService;
import com.hotel.service.InventoryService;

import org.docx4j.openpackaging.packages.WordprocessingMLPackage;
import org.docx4j.openpackaging.parts.WordprocessingML.MainDocumentPart;

import java.io.FileOutputStream;
import java.util.List;
import java.util.stream.Collectors;
import java.io.File;

public class ExportService {

    public static void exportRoomsToExcel(String filename) throws Exception {
        List<Room> rooms = RoomService.getAllRooms();
        
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Cleaning Schedule");
            
            // Header Row
            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("Room Number");
            headerRow.createCell(1).setCellValue("Status");
            headerRow.createCell(2).setCellValue("Assigned Staff");
            
            // Data Rows
            int rowIdx = 1;
            for (Room room : rooms) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(room.getRoomNumber());
                row.createCell(1).setCellValue(room.getStatus());
                row.createCell(2).setCellValue(room.getAssignedStaff() == null ? "Unassigned" : room.getAssignedStaff());
            }
            
            try (FileOutputStream fileOut = new FileOutputStream(new File(filename))) {
                workbook.write(fileOut);
            }
        }
    }

    public static void exportComplianceToPDF(String filename) throws Exception {
        com.itextpdf.text.Document document = new com.itextpdf.text.Document();
        PdfWriter.getInstance(document, new FileOutputStream(new File(filename)));
        
        document.open();
        Font titleFont = new Font(Font.FontFamily.HELVETICA, 20, Font.BOLD, new BaseColor(29, 78, 216));
        Paragraph title = new Paragraph("EXECUTIVE COMPLIANCE & SAFETY AUDIT", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);
        
        Font subTitleFont = new Font(Font.FontFamily.HELVETICA, 10, Font.ITALIC, BaseColor.GRAY);
        Paragraph subTitle = new Paragraph("Bahir Dar Hotel Management - Housekeeping Division", subTitleFont);
        subTitle.setAlignment(Element.ALIGN_CENTER);
        document.add(subTitle);
        
        document.add(new Paragraph("Audit Timestamp: " + java.time.LocalDateTime.now().toString()));
        document.add(new Paragraph(" ")); // spacer
        
        List<Room> maintenanceRooms = RoomService.getAllRooms().stream()
                .filter(r -> "Maintenance".equalsIgnoreCase(r.getStatus()))
                .collect(Collectors.toList());
                
        if (maintenanceRooms.isEmpty()) {
            document.add(new Paragraph("Compliance Status: 100% SECURE. No rooms currently require urgent maintenance."));
        } else {
            PdfPTable table = new PdfPTable(3);
            table.setWidthPercentage(100);
            
            PdfPCell h1 = new PdfPCell(new Phrase("Room Number")); h1.setBackgroundColor(BaseColor.LIGHT_GRAY);
            PdfPCell h2 = new PdfPCell(new Phrase("Current Status")); h2.setBackgroundColor(BaseColor.LIGHT_GRAY);
            PdfPCell h3 = new PdfPCell(new Phrase("Assigned Staff")); h3.setBackgroundColor(BaseColor.LIGHT_GRAY);
            
            table.addCell(h1); table.addCell(h2); table.addCell(h3);
            
            for (Room r : maintenanceRooms) {
                table.addCell(r.getRoomNumber());
                table.addCell(r.getStatus());
                table.addCell(r.getAssignedStaff() == null ? "None" : r.getAssignedStaff());
            }
            document.add(table);
        }
        
        document.close();
    }

    public static void exportInventoryToExcel(String filename) throws Exception {
        List<Inventory> inventory = InventoryService.getAllInventory();
        
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Full Inventory Report");
            
            // Premium Header Style
            CellStyle headerStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.CORNFLOWER_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            
            String[] headers = {"SKU / Barcode", "Item Name", "Category", "Stock", "Threshold", "Unit", "Price", "Supplier", "Location", "Expiry", "Hazardous", "Repairable", "Rebuildable", "Lead Time"};
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            
            int rowIdx = 1;
            for (Inventory item : inventory) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(item.getSku());
                row.createCell(1).setCellValue(item.getItemName());
                row.createCell(2).setCellValue(item.getCategory());
                row.createCell(3).setCellValue(item.getQuantity());
                row.createCell(4).setCellValue(item.getThreshold());
                row.createCell(5).setCellValue(item.getUnit());
                row.createCell(6).setCellValue(item.getPrice());
                row.createCell(7).setCellValue(item.getSupplier());
                row.createCell(8).setCellValue(item.getLocation());
                row.createCell(9).setCellValue(item.getExpiryDate());
                row.createCell(10).setCellValue(item.isHazardous() ? "Yes" : "No");
                row.createCell(11).setCellValue(item.isRepairable() ? "Yes" : "No");
                row.createCell(12).setCellValue(item.isRebuildable() ? "Yes" : "No");
                row.createCell(13).setCellValue(item.getLeadTime() + " Days");
            }
            
            // Auto-size columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            try (FileOutputStream fileOut = new FileOutputStream(new File(filename))) {
                workbook.write(fileOut);
            }
        }
    }

    public static void exportInventoryOrderToWord(String filename) throws Exception {
        WordprocessingMLPackage wordPackage = WordprocessingMLPackage.createPackage();
        MainDocumentPart mainDocumentPart = wordPackage.getMainDocumentPart();
        
        mainDocumentPart.addStyledParagraphOfText("Title", "OFFICIAL INVENTORY REQUISITION");
        mainDocumentPart.addParagraphOfText("Bahir Dar Hotel - Procurement Department");
        mainDocumentPart.addParagraphOfText("Request Date: " + java.time.LocalDate.now().toString());
        mainDocumentPart.addParagraphOfText(" ");
        mainDocumentPart.addParagraphOfText("CRITICAL: The following items have fallen below safety thresholds and require immediate purchase:");
        mainDocumentPart.addParagraphOfText(" ");

        List<com.hotel.model.Inventory> lowStock = InventoryService.getAllInventory().stream()
                .filter(i -> i.getQuantity() <= i.getThreshold())
                .collect(Collectors.toList());

        if (lowStock.isEmpty()) {
            mainDocumentPart.addParagraphOfText("All inventory levels are currently above threshold. No replenishment needed.");
        } else {
            for (com.hotel.model.Inventory item : lowStock) {
                mainDocumentPart.addParagraphOfText("- " + item.getItemName() + " (Current: " + item.getQuantity() + " / Threshold: " + item.getThreshold() + ")");
            }
        }
        
        mainDocumentPart.addParagraphOfText(" ");
        mainDocumentPart.addParagraphOfText("Authorized by: Housekeeping Management Operational Dashboard");
        
        File exportFile = new File(filename);
        wordPackage.save(exportFile);
    }
}
