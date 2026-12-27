package com.fulfillment.service;

import com.fulfillment.model.Order;
import com.fulfillment.model.Shipment;
import com.fulfillment.util.BarcodeUtils;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;

@Service
public class LabelService {

    public byte[] generateShippingLabelPdf(Shipment shipment) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A5, 24, 24, 24, 24);
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.BLACK);
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BaseColor.DARK_GRAY);
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.BLACK);

            Paragraph title = new Paragraph("FULFILLMENT SHIPPING LABEL", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(10);
            document.add(title);

            Order order = shipment.getOrder();

            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(100);
            infoTable.setSpacingAfter(12);

            addCell(infoTable, "Carrier: " + shipment.getCarrier(), headerFont);
            addCell(infoTable, "Order #: " + order.getOrderNumber(), headerFont);
            addCell(infoTable, "Tracking #: " + shipment.getTrackingNumber(), bodyFont);
            addCell(infoTable, "Est. Delivery: " + (shipment.getEstimatedDelivery() != null ? shipment.getEstimatedDelivery() : "TBD"), bodyFont);
            document.add(infoTable);

            Paragraph shipToHeader = new Paragraph("SHIP TO:", headerFont);
            document.add(shipToHeader);
            Paragraph shipTo = new Paragraph(
                    order.getCustomerName() + "\n" +
                    order.getShippingAddress() + "\n" +
                    (order.getCustomerPhone() != null ? "Phone: " + order.getCustomerPhone() : ""),
                    bodyFont
            );
            shipTo.setSpacingAfter(15);
            document.add(shipTo);

            byte[] barcodeBytes = BarcodeUtils.generateBarcodeBytes(shipment.getTrackingNumber(), 320, 80);
            Image barcodeImage = Image.getInstance(barcodeBytes);
            barcodeImage.setAlignment(Element.ALIGN_CENTER);
            document.add(barcodeImage);

            Paragraph trackingCaption = new Paragraph(shipment.getTrackingNumber(), headerFont);
            trackingCaption.setAlignment(Element.ALIGN_CENTER);
            document.add(trackingCaption);

            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error generating shipping label PDF", e);
        }
    }

    private void addCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(6);
        table.addCell(cell);
    }
}
