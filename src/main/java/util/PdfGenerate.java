package util;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

import java.io.File;
import java.io.FileOutputStream;
import java.sql.ResultSet;

public class PdfGenerate {

    public static String createPDF(ResultSet rs) {

        String folderPath = "C:\\Users\\archp\\OneDrive\\Desktop\\StudentDetail";
        File folder = new File(folderPath);
        if (!folder.exists()) {
            folder.mkdirs();
        }

        String pdfPath = folderPath + "\\StudentRecord_" + System.currentTimeMillis() + ".pdf";

        Document document = new Document();

        try {
            PdfWriter.getInstance(document, new FileOutputStream(pdfPath));
            document.open();

            /* ================= IMAGE ================= */
            try {
                String imagePath = "C:\\Users\\archp\\OneDrive\\Pictures\\me.jpg"; // 🔁 change if needed
                Image img = Image.getInstance(imagePath);
                img.scaleToFit(100, 100);
                img.setAlignment(Image.ALIGN_CENTER);
                document.add(img);
            } catch (Exception e) {
                // image optional hai
            }

            /* ================= TITLE ================= */
            Font titleFont = new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD);
            Paragraph title = new Paragraph("Student Record Details", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            document.add(new Paragraph("\n"));

            /* ================= TABLE ================= */
            PdfPTable table = new PdfPTable(6);
            table.setWidthPercentage(100);

            addHeaderCell(table, "Roll No");
            addHeaderCell(table, "Name");
            addHeaderCell(table, "Class");
            addHeaderCell(table, "Course");
            addHeaderCell(table, "Email");
            addHeaderCell(table, "Marks");

            while (rs.next()) {
                table.addCell(String.valueOf(rs.getInt("ROLLNO")));
                table.addCell(rs.getString("NAME"));
                table.addCell(rs.getString("CLASSNAME"));
                table.addCell(rs.getString("COURSE"));
                table.addCell(rs.getString("EMAIL"));
                table.addCell(String.valueOf(rs.getInt("MARKS")));
            }

            document.add(table);
            document.close();

            return pdfPath;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    /* ================= HEADER CELL ================= */
    private static void addHeaderCell(PdfPTable table, String text) {
        Font font = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD);
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
        table.addCell(cell);
    }
}
