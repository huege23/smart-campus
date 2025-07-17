package com.cmp.util;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Random;
import javax.mail.*;
import javax.mail.internet.*;
public class EmailHelper {

    // 存储邮箱与验证码的映射
    private static final Map<String, String> emailCodeMap = new HashMap<>();
    public static String Send(String user) {
        // 配置邮件发送属性
        Properties p = new Properties();
        p.setProperty("mail.smtp.host", "smtp.qq.com");
        p.setProperty("mail.smtp.socketFactory.port", "465");
        p.setProperty("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
        p.setProperty("mail.smtp.auth", "true");
        p.setProperty("mail.smtp.port", "465");

        // 认证器
        Authenticator auth = new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication("2537247481@qq.com", "mmpflzzrablleabf");
            }
        };
        try {
            // 获取会话
            Session session = Session.getInstance(p, auth);
            // 创建邮件对象
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress("2537247481@qq.com")); // 发件人邮箱
            if(user.isEmpty())return "发送失败";
            message.setRecipient(Message.RecipientType.TO, new InternetAddress(user)); // 收件人邮箱
            message.setSubject("【智慧校园管理系统】验证码");

            // 生成包含大写、小写字母和数字的6位验证码
            String verificationCode = generateCode(6);
            message.setText("【智慧校园管理系统】您的验证码是：" + verificationCode+"，仅用于身份验证，如非本人操作，请忽略此短信。");

            // 发送邮件
            Transport.send(message);
            emailCodeMap.put(user, verificationCode);
            // System.out.println("验证码已发送：" + verificationCode);

            return verificationCode;
        } catch (MessagingException e) {
            e.printStackTrace();
            return "发送失败";
        }
    }

    // 生成包含大写、小写字母和数字的随机验证码
    private static String generateCode(int length) {
        Random random = new Random();
        StringBuilder sbf = new StringBuilder();

        // 生成指定长度的验证码
        for (int i = 0; i < length; ++i) {
            int choice = random.nextInt(3); // 随机选择0, 1, 或2
            switch (choice) {
                case 0: // 生成数字
                    sbf.append(random.nextInt(10)); // 0-9的数字
                    break;
                case 1: // 生成大写字母
                    sbf.append((char) (random.nextInt(26) + 'A')); // A-Z的字符
                    break;
                case 2: // 生成小写字母
                    sbf.append((char) (random.nextInt(26) + 'a')); // a-z的字符
                    break;
            }
        }
        return sbf.toString();
    }
    // 验证邮箱验证码
    public static boolean verifyCode(String email, String inputCode) {
        if( emailCodeMap.containsKey(email) && emailCodeMap.get(email).equals(inputCode)) {
            return true;
        }
        return false;
    }
}