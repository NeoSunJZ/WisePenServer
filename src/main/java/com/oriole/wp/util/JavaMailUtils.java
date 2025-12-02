package com.oriole.wp.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.activation.DataHandler;
import javax.mail.*;
import javax.mail.internet.*;
import javax.mail.util.ByteArrayDataSource;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * JavaMail工具类，用于在Java中发送邮件
 */
@Component
public class JavaMailUtils {

    public static String USERNAME; //	邮箱发送账号
    public static String PASSWORD; //邮箱平台的授权码
    public static String HOST; // SMTP服务器地址
    public static String PORT; //SMTP服务器端口
    public static Session session;

    public JavaMailUtils(@Value("${mail.username}") String username,
                         @Value("${mail.password}") String password,
                         @Value("${mail.host}") String host,
                         @Value("${mail.port}") String port) {
        USERNAME = username;
        PASSWORD = password;
        HOST = host;
        PORT = port;
    }

    /**
     * 创建Sesssion
     */
    public static void createSession() {

        if (session != null) return;

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", HOST); //SMTP主机名

        if (PORT != null && !PORT.isEmpty()) {
            props.put("mail.smtp.port", PORT);
        }

        session = Session.getInstance(props,
                new javax.mail.Authenticator() {
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(USERNAME, PASSWORD);
                    }
                });
    }

    /**
     * 发送纯文本邮件
     */
    public void postMessage(String title, String content, String toMail) {
        try {
            createSession();
            //构造邮件主体
            MimeMessage message = new MimeMessage(session);
            message.setSubject(title);
            message.setContent(content, "text/html;charset=utf-8");
            message.setFrom(new InternetAddress(USERNAME));
            message.setRecipient(MimeMessage.RecipientType.TO, new InternetAddress(toMail));
            //发送
            Transport.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 发送带附件的邮件
     */
    public void postMessageWithFile(String title, String content, String fileName, String filePath, String toMail) {

        try {
            createSession();
            //构造邮件主体
            MimeMessage message = new MimeMessage(session);
            message.setSubject(title);
            //邮件主体
            BodyPart textPart = new MimeBodyPart();
            textPart.setContent(content, "text/html;charset=utf-8");
            //邮件附件
            BodyPart filePart = new MimeBodyPart();
            filePart.setFileName(fileName);
            filePart.setDataHandler(new DataHandler(new ByteArrayDataSource(Files.readAllBytes(Paths.get(filePath)), "application/octet-stream")));

            Multipart multipart = new MimeMultipart();
            multipart.addBodyPart(textPart);
            multipart.addBodyPart(filePart);
            message.setContent(multipart);

            message.setFrom(new InternetAddress(USERNAME));
            message.setRecipient(MimeMessage.RecipientType.TO, new InternetAddress(toMail));

            //发送
            Transport.send(message);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}