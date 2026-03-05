package doancuoiki.db_cnpm.QuanLyNhaSach.services;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.List;

import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Account;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Product;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Promotion;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.AccountRepository;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.ProductRepository;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.PromotionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class EmailService {

    JavaMailSender javaMailSender;
    SpringTemplateEngine templateEngine;
    ProductRepository productRepository;
    AccountRepository accountRepository;
    PromotionRepository promotionRepository;
    public void sendEmailSync(String to, String subject, String content, boolean isMultipart,
                              boolean isHtml) {
        // Prepare message using a Spring helper
        MimeMessage mimeMessage = this.javaMailSender.createMimeMessage();
        try {
            MimeMessageHelper message = new MimeMessageHelper(mimeMessage,
                    isMultipart, StandardCharsets.UTF_8.name());
            message.setTo(to);
            message.setSubject(subject);
            message.setText(content, isHtml);
            this.javaMailSender.send(mimeMessage);
        } catch (MailException | MessagingException e) {
            System.out.println("ERROR SEND EMAIL: " + e);
        }
    }

    @Async
    public void sendEmailFromTemplateSync(String to, String subject, String templateName, String username,
                                          Object value) {
        Context context = new Context();
        context.setVariable("name", username);
        context.setVariable("codeId", value);

        String content = this.templateEngine.process(templateName, context);
        this.sendEmailSync(to, subject, content, false, true);
    }

    @Async
    public void sendEmailTop5FromTemplateSync(String to, String subject, String templateName, String username,
                                          Object value) {
        Context context = new Context();
        context.setVariable("name", username);
        context.setVariable("products", value);

        String content = this.templateEngine.process(templateName, context);
        this.sendEmailSync(to, subject, content, false, true);
    }

    public void sendTop5NewProductsEmail() {
        List<Product> top5NewProducts = productRepository.findTop5ByOrderByCreatedAtDesc();
        List<Account> listCustomersAccount = accountRepository.findAllByRole_Name("CUSTOMER");
        if(!CollectionUtils.isEmpty(listCustomersAccount)) {
            for (Account account : listCustomersAccount) {
                sendEmailTop5FromTemplateSync(account.getEmail(), "Top 5 New Products", "mail/top-5-new-products",account.getUsername(), top5NewProducts);
            }
        }
    }

    @Async
    public void sendEmailPromotionsFromTemplateSync(String to, String subject, String templateName, String username,
                                              Object value) {
        Context context = new Context();
        context.setVariable("name", username);
        context.setVariable("promotions", value);

        String content = this.templateEngine.process(templateName, context);
        this.sendEmailSync(to, subject, content, false, true);
    }

    public void sendEmailListPromotionsEmail() {
        List<Promotion> top5NewPromotion = promotionRepository.findTop5ByOrderByCreatedAtDesc();
        List<Account> listCustomersAccount = accountRepository.findAllByRole_Name("CUSTOMER");
        if(!CollectionUtils.isEmpty(listCustomersAccount)) {
            for (Account account : listCustomersAccount) {
                sendEmailPromotionsFromTemplateSync(account.getEmail(), "Top 5 New Promotions", "mail/list-promotion",account.getUsername(), top5NewPromotion);
            }
        }
    }

    /**
     * Gửi email với file đính kèm
     * @param to địa chỉ email người nhận
     * @param subject tiêu đề email
     * @param content nội dung email (HTML)
     * @param attachment file đính kèm
     */
    public void sendEmailWithAttachment(String to, String subject, String content, File attachment) {
        MimeMessage mimeMessage = this.javaMailSender.createMimeMessage();
        try {
            MimeMessageHelper message = new MimeMessageHelper(mimeMessage, true, StandardCharsets.UTF_8.name());
            message.setTo(to);
            message.setSubject(subject);
            message.setText(content, true);
            
            if (attachment != null && attachment.exists()) {
                FileSystemResource file = new FileSystemResource(attachment);
                message.addAttachment(attachment.getName(), file);
                log.info("Attaching file: {} (size: {} bytes)", attachment.getName(), attachment.length());
            }
            
            this.javaMailSender.send(mimeMessage);
            log.info("Email with attachment sent successfully to: {}", to);
        } catch (MailException | MessagingException e) {
            log.error("ERROR SEND EMAIL WITH ATTACHMENT: {}", e.getMessage());
            throw new RuntimeException("Failed to send email with attachment", e);
        }
    }

    /**
     * Gửi email với nhiều file đính kèm
     */
    public void sendEmailWithAttachments(String to, String subject, String content, List<File> attachments) {
        MimeMessage mimeMessage = this.javaMailSender.createMimeMessage();
        try {
            MimeMessageHelper message = new MimeMessageHelper(mimeMessage, true, StandardCharsets.UTF_8.name());
            message.setTo(to);
            message.setSubject(subject);
            message.setText(content, true);
            
            if (attachments != null) {
                for (File attachment : attachments) {
                    if (attachment != null && attachment.exists()) {
                        FileSystemResource file = new FileSystemResource(attachment);
                        message.addAttachment(attachment.getName(), file);
                    }
                }
            }
            
            this.javaMailSender.send(mimeMessage);
            log.info("Email with {} attachments sent successfully to: {}", 
                    attachments != null ? attachments.size() : 0, to);
        } catch (MailException | MessagingException e) {
            log.error("ERROR SEND EMAIL WITH ATTACHMENTS: {}", e.getMessage());
            throw new RuntimeException("Failed to send email with attachments", e);
        }
    }
}
