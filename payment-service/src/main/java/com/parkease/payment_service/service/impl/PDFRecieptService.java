package com.parkease.payment_service.service.impl;


import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.parkease.payment_service.dto.response.PaymentResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
@RequiredArgsConstructor
public class PDFRecieptService {
    private final  static DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a").withZone(ZoneId.of("Asia/Kolkata"));


    public byte[] generatePaymentReciept(PaymentResponse payment){
        try(ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4,40,40,50,50);

            PdfWriter.getInstance(document,output);
            document.open();

//            TITLE
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD,20,new Color(25,65,130));

            Paragraph title = new Paragraph("Parkease - Official Payment Receipt",titleFont);

            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(6);
            document.add(title);

            Font subFont = FontFactory.getFont(FontFactory.HELVETICA,11, Color.GRAY);

            Paragraph subtitle = new Paragraph("Smart Parking Management System" , subFont);

            subtitle.setAlignment(Element.ALIGN_CENTER);
            subtitle.setSpacingAfter(24);
            document.add(subtitle);

//            RECEIPT DETAILS TABLE
            PdfPTable table = new PdfPTable(2);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{1.4f,2.6f});

            addRow(table,"Transaction Reference",safe(payment.getTransactionReference()));
            addRow(table,"Payment Status",safe(payment.getStatus()));
            addRow(table, "Amount Paid" , "INR "+safe(payment.getAmount()));

            if (payment.getRefundAmount() != null && payment.getRefundAmount().signum() > 0){
                addRow(table,"Refunded Amount","INR "+safe(payment.getRefundAmount()));
            }

            addRow(table,"Payment Method",String.valueOf(payment.getPaymentMethod()));
            addRow(table,"Booking ID ",safe(payment.getBookingId()));
            addRow(table,"Payment ID " , safe(payment.getPaymentId()));
            addRow(table,"Gateway Reference",safe(payment.getGatewayPaymentId()));
            addRow(table,"Date (IST)" , payment.getCreatedAt() != null ? DATE_TIME_FORMATTER.format(payment.getCreatedAt()) : "N/A" );


            document.add(table);




//            FOOTER
            Paragraph footer = new Paragraph("\n Thank You for parking with Parkease This is a system-generated receipt.",subFont);

            footer.setAlignment(Element.ALIGN_CENTER);
            footer.setSpacingBefore(25);
            document.add(footer);

            document.close();
            return output.toByteArray();
        }catch (Exception ex){
            throw new RuntimeException("Failed to generate PDF receipt : "+ex.getMessage() , ex);
        }
    }

//    HELPER METHOD TO ADD ROW IN THE TABLE
    private void addRow(PdfPTable table, String lable , String value){
        Font labelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD,11,Color.DARK_GRAY);
        Font valFont = FontFactory.getFont(FontFactory.HELVETICA,11,Color.BLACK);

        PdfPCell labelCell = new PdfPCell(new Phrase(lable,labelFont));
        labelCell.setPadding(8);
        labelCell.setBackgroundColor(new Color(242,245,250));
        table.addCell(labelCell);


        PdfPCell valueCell = new PdfPCell(new Phrase(value,valFont));
        valueCell.setPadding(8);
        table.addCell(valueCell);
    }

    private String safe(Object obj){
        return obj != null ? obj.toString() : "N/A";
    }
}
