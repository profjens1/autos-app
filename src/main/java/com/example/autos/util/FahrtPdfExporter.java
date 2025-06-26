package com.example.autos.util;

import com.example.autos.model.Fahrt;
import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.*;

import java.awt.*;
import java.io.OutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Stream;
import org.springframework.stereotype.Component;

@Component
public class FahrtPdfExporter {

    private static final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public static void export(OutputStream out, List<Fahrt> fahrten, Integer typ, String[] meinFahrtStati) {
        Document document = new Document(PageSize.A4);
        try {
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
            Paragraph title = new Paragraph("Fahrtenliste", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            if (typ != null && typ >= 0 && typ < meinFahrtStati.length) {
                Font filterFont = FontFactory.getFont(FontFactory.HELVETICA, 12);
                Paragraph filter = new Paragraph("Gefiltert nach Typ: " + meinFahrtStati[typ], filterFont);
                filter.setSpacingBefore(10);
                filter.setSpacingAfter(10);
                document.add(filter);
            }

            PdfPTable table = new PdfPTable(5); // anpassen je nach Spalten
            table.setWidthPercentage(100);
            table.setSpacingBefore(10);
            table.setWidths(new float[]{2.5f, 2.5f, 4f, 2.5f, 2f});

            Font headFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD);
            Stream.of("Typ", "Datum", "Anlass", "KM Gesamt", "Fahrer")
                    .forEach(headerTitle -> {
                        PdfPCell header = new PdfPCell(new Phrase(headerTitle, headFont));
                        header.setBackgroundColor(Color.LIGHT_GRAY);
                        header.setHorizontalAlignment(Element.ALIGN_CENTER);
                        table.addCell(header);
                    });

            for (Fahrt f : fahrten) {
                String typLabel = (f.getTyp() != null && f.getTyp() >= 0 && f.getTyp() < meinFahrtStati.length)
                        ? meinFahrtStati[f.getTyp()]
                        : "Unbekannt";

                table.addCell(typLabel);
                table.addCell(f.getStartzeit().toLocalDate().toString());
                table.addCell(f.getAnlass());
                table.addCell(f.getKmGesamt() != null ? f.getKmGesamt().toString() : "-");
                table.addCell(f.getAuto() != null ? f.getAuto().getKennzeichen() : "-");
            }

            document.add(table);
            // 🔢 Gesamt-Kilometer berechnen
            int totalKm = fahrten.stream()
                    .mapToInt(f -> f.getKmGesamt() != null ? f.getKmGesamt() : 0)
                    .sum();

// ➕ Zeile für Gesamtsumme anhängen
            Font sumFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
            Paragraph totalKmParagraph = new Paragraph("Gesamt-Kilometer: " + totalKm + " km", sumFont);
            totalKmParagraph.setSpacingBefore(15);
            totalKmParagraph.setAlignment(Element.ALIGN_RIGHT);

            document.add(totalKmParagraph);

            document.close();
        } catch (Exception e) {
            throw new RuntimeException("Fehler beim PDF-Export: " + e.getMessage(), e);
        }
    }


    private void addCell(PdfPTable table, String text) {
        table.addCell(new PdfPCell(new Phrase(text)));
    }

    private void addCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(Color.LIGHT_GRAY);
        table.addCell(cell);
    }
}
