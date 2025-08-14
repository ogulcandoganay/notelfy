package com.ogulcan.notely.service;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.properties.TextAlignment;
import com.ogulcan.notely.dto.NoteDTO;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

@Service
public class PdfService {
    public ByteArrayInputStream generateNotePdf(NoteDTO noteDto) {
        // This stream will hold the raw bytes of the PDF.
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // Create a PdfWriter that writes to our byte stream.
        PdfWriter writer = new PdfWriter(out);
        PdfDocument pdf = new PdfDocument(writer);

        // The Document object is the main entry point to add content.
        Document document = new Document(pdf);

        // Add the note title as a bold paragraph.
        Paragraph title = new Paragraph(noteDto.title())
                .setBold()
                .setFontSize(20)
                .setTextAlignment(TextAlignment.CENTER);
        document.add(title);

        // Add a separator line.
        document.add(new Paragraph("--------------------------------------------------"));

        // Add the note content.
        Paragraph content = new Paragraph(noteDto.content());
        document.add(content);

        // Close the document, which finalizes the PDF content in the output stream.
        document.close();

        // Return the PDF content as an InputStream.
        return new ByteArrayInputStream(out.toByteArray());
    }
}
