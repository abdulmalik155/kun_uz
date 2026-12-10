package kunuz.uz.api.service;


import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import kunuz.uz.api.dto.request.MessageDTO;
import kunuz.uz.api.util.LanguageUtil;
import kunuz.uz.api.util.RandomUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@Slf4j
public class EmailSendingService {
    @Value("${spring.mail.username}")
    private String fromAccount;
    @Autowired
    private JavaMailSender javaMailSender;
    @Autowired
    private EmailHistoryService emailHistoryService;

    @Autowired
    private MessageSource messageSource;

    public void sendSimpleMessage(MessageDTO dto) {
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setFrom(fromAccount);
        msg.setTo(dto.getToAccount());
        msg.setSubject(dto.getSubject());
        msg.setText(dto.getText());
        javaMailSender.send(msg);
        log.info("Sent an email:{} to profile with username:{}", dto.getText(), dto.getToAccount());
    }

    public void sendRegistrationStyledEmail(String toAccount) {
        int smsCode = RandomUtil.fiveDigit();
        String body = "<!DOCTYPE html>\n" +
                "<html lang=\"en\">\n" +
                "<head>\n" +
                "    <meta charset=\"UTF-8\">\n" +
                "    <title>Title</title>\n" +
                "</head>\n" +
                "<body>\n" +
                "\n" +
                "<h1 style=\"text-align: center\">Kunuz Portaliga xush kelibsiz.</h1>\n" +
                "<br>\n" +
                "<h4>Ro'yhatdan o'tishni tugatish uchun quyidagi linkga bosing</h4>\n" +
                "<p>Confirm Code %s </p>" +
                "\n" +
                "\n" +
                "</body>\n" +
                "</html>";
        // TODO make toAccount and smsCode encoded using jwt and send it
        body = String.format(body, smsCode);
        // send
        MessageDTO messageDTO = new MessageDTO();
        messageDTO.setSubject("Registration complete");
        messageDTO.setText(body);
        messageDTO.setToAccount(toAccount);
        sendMimeMessage(messageDTO);
        log.debug("Sent an email to:{}", toAccount);
        // save to db
        emailHistoryService.create(toAccount, body, String.valueOf(smsCode));
        log.debug("Saved, sending an email to:{}, to DB ", toAccount);
    }

    private void sendMimeMessage(MessageDTO messageDTO) {
        try {
            MimeMessage msg = javaMailSender.createMimeMessage();
            msg.setFrom(fromAccount);

            MimeMessageHelper helper = new MimeMessageHelper(msg, true);
            helper.setTo(messageDTO.getToAccount());
            helper.setSubject(messageDTO.getSubject());
            helper.setText(messageDTO.getText(), true);
            javaMailSender.send(msg);

        } catch (MessagingException | MailException e) {
            log.error("Something went wrong while sending email to profile with username:{}", messageDTO.getToAccount(), e);
            throw new RuntimeException(
                    messageSource
                            .getMessage("email.send.failed",null, Locale.of(LanguageUtil.currentLang().name().toLowerCase()))
            );
        }
    }
}
