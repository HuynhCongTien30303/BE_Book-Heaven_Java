package doancuoiki.db_cnpm.QuanLyNhaSach.services;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.xhtmlrenderer.pdf.ITextRenderer;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.pdf.PdfCopy;
import com.lowagie.text.pdf.PdfReader;

@Service
@AllArgsConstructor
@Slf4j
public class PdfService {
    private final TemplateEngine templateEngine;

    public void generatePdfFromHtml(String templateName, Context context, OutputStream outputStream) {
        try {
            String htmlContent = templateEngine.process(templateName, context);
            String fontResourceURL = "/fonts/Roboto-Regular.ttf";
            ITextRenderer renderer = new ITextRenderer();
            renderer.getFontResolver().addFont(fontResourceURL, com.lowagie.text.pdf.BaseFont.IDENTITY_H, com.lowagie.text.pdf.BaseFont.EMBEDDED);
            renderer.setDocumentFromString(htmlContent);
            renderer.layout();
            renderer.createPDF(outputStream);
        } catch (DocumentException | IOException e) {
            log.error("error when generate pdf", e);
        }
    }

    public void generatePdfFromHtml(String templateName, List<Context> contexts, OutputStream outputStream) {
        try {
            // Tạo renderer cho PDF
//            String fontResourceURL = "/fonts/Roboto-Regular.ttf";
            ITextRenderer renderer = new ITextRenderer();
//            renderer.getFontResolver().addFont(fontResourceURL, com.lowagie.text.pdf.BaseFont.IDENTITY_H, com.lowagie.text.pdf.BaseFont.EMBEDDED);

            // Tạo tài liệu PDF
            Document document = new Document();
            PdfCopy copy = new PdfCopy(document, outputStream);
            document.open();

            // Tạo PDF cho từng context
            for (Context context : contexts) {
                // Tạo HTML từ template
                String htmlContent = templateEngine.process(templateName, context);
                renderer.setDocumentFromString(htmlContent);
                renderer.layout();

                // Tạo PDF từ renderer
                ByteArrayOutputStream pdfStream = new ByteArrayOutputStream();
                renderer.createPDF(pdfStream);

                // Đọc file PDF từ stream và thêm từng trang vào tài liệu
                PdfReader reader = new PdfReader(pdfStream.toByteArray());
                int numberOfPages = reader.getNumberOfPages();
                for (int i = 1; i <= numberOfPages; i++) {
                    copy.addPage(copy.getImportedPage(reader, i));
                }
                reader.close(); // Đóng PdfReader
            }

            document.close(); // Đóng tài liệu
        } catch (DocumentException | IOException e) {
            log.error("error when generate pdf", e);
        }

    }

}
