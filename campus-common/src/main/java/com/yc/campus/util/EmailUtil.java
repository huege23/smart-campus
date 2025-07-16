package com.yc.campus.util;

//import java.net.Authenticator;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import javax.mail.*;
import javax.mail.internet.*;

/**
 * 邮件发送工具类，支持验证码生成和验证
 */
public class EmailUtil {

    // 单例模式
    private static EmailUtil instance;

    // 存储邮箱与验证码的映射（包含过期时间）
    private static final Map<String, EmailCodeInfo> emailCodeMap = new ConcurrentHashMap<>();

    // 配置参数
    private final String smtpHost;
    private final int smtpPort;
    private final boolean useSsl;
    private final String senderEmail;
    private final String senderPassword;
    private final int codeExpireMinutes;

    // 验证码长度
    private static final int CODE_LENGTH = 6;

    // 私有构造函数
    private EmailUtil() {
        // 从配置文件或环境变量读取配置
        this.smtpHost = System.getProperty("mail.smtp.host", "smtp.qq.com");
        this.smtpPort = Integer.parseInt(System.getProperty("mail.smtp.port", "465"));
        this.useSsl = Boolean.parseBoolean(System.getProperty("mail.smtp.ssl.enable", "true"));
        this.senderEmail = System.getProperty("mail.sender.email", "2537247481@qq.com");
        this.senderPassword = System.getProperty("mail.sender.password", "mmpflzzrablleabf");
        this.codeExpireMinutes = Integer.parseInt(System.getProperty("mail.code.expire.minutes", "5"));
    }

    // 获取单例实例
    public static synchronized EmailUtil getInstance() {
        if (instance == null) {
            instance = new EmailUtil();
        }
        return instance;
    }

    /**
     * 发送验证码邮件
     * @param recipientEmail 收件人邮箱
     * @return 发送结果（成功返回验证码，失败返回错误信息）
     */
    public String sendVerificationCode(String recipientEmail) {
        // 检查邮箱格式
        if (!isValidEmail(recipientEmail)) {
            return "邮箱格式不正确";
        }

        // 配置邮件发送属性
        Properties props = new Properties();
        props.put("mail.smtp.host", smtpHost);
        props.put("mail.smtp.port", smtpPort);
        props.put("mail.smtp.auth", "true");

        if (useSsl) {
            props.put("mail.smtp.ssl.enable", "true");
            props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
        }

        // 认证器
        Authenticator auth = new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(senderEmail, senderPassword);
            }
        };

        try {
            // 获取会话
            Session session = Session.getInstance(props, auth);
            session.setDebug(false); // 设置为true可查看详细发送日志

            // 创建邮件对象
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(senderEmail));
            message.setRecipient(Message.RecipientType.TO, new InternetAddress(recipientEmail));
            message.setSubject("【智慧校园系统】验证码");

            // 生成验证码
            String verificationCode = generateCode(CODE_LENGTH);

            // 构建邮件内容（支持HTML格式）
            String content = buildEmailContent(verificationCode);
            message.setContent(content, "text/html; charset=utf-8");

            // 发送邮件
            Transport.send(message);

            // 存储验证码（包含过期时间）
            emailCodeMap.put(recipientEmail, new EmailCodeInfo(verificationCode, System.currentTimeMillis() + codeExpireMinutes * 60 * 1000));

            System.out.println("验证码已发送到 " + recipientEmail + ": " + verificationCode);
            return verificationCode;
        } catch (MessagingException e) {
            System.err.println("邮件发送失败: " + e.getMessage());
            e.printStackTrace();
            return "发送失败: " + e.getMessage();
        }
    }

    /**
     * 验证邮箱验证码
     * @param email 用户邮箱
     * @param inputCode 用户输入的验证码
     * @return 验证结果
     */
    public boolean verifyCode(String email, String inputCode) {
        if (email == null || inputCode == null) {
            return false;
        }

        EmailCodeInfo codeInfo = emailCodeMap.get(email);

        if (codeInfo == null) {
            return false;
        }

        // 检查验证码是否过期
        if (System.currentTimeMillis() > codeInfo.getExpireTime()) {
            emailCodeMap.remove(email); // 移除过期验证码
            return false;
        }

        // 验证验证码是否正确
        if (codeInfo.getCode().equals(inputCode)) {
            emailCodeMap.remove(email); // 验证通过后移除验证码
            return true;
        }

        return false;
    }

    /**
     * 构建邮件内容（HTML格式）
     */
    private String buildEmailContent(String verificationCode) {
        return "<div style=\"font-family: Arial, sans-serif; padding: 20px;\">" +
                "<h3 style=\"color: #333;\">【智慧校园系统】验证码</h3>" +
                "<p style=\"font-size: 16px;\">尊敬的用户：</p>" +
                "<p style=\"font-size: 16px;\">您的验证码是：<strong style=\"font-size: 20px; color: #1890ff;\">" + verificationCode + "</strong></p>" +
                "<p style=\"font-size: 14px; color: #666;\">该验证码仅用于身份验证，5分钟内有效，如非本人操作，请忽略此邮件。</p>" +
                "<p style=\"font-size: 14px; color: #999;\">智慧校园系统</p>" +
                "</div>";
    }

    /**
     * 生成随机验证码
     */
    private String generateCode(int length) {
        Random random = new Random();
        StringBuilder sbf = new StringBuilder();

        // 字符集：数字 + 大小写字母
        String chars = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";

        for (int i = 0; i < length; i++) {
            sbf.append(chars.charAt(random.nextInt(chars.length())));
        }

        return sbf.toString();
    }

    /**
     * 简单验证邮箱格式
     */
    private boolean isValidEmail(String email) {
        if (email == null || email.isEmpty()) {
            return false;
        }
        // 简单正则验证，实际项目中建议使用更严格的验证
        return email.matches("^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$");
    }

    /**
     * 内部类：存储验证码信息（包含过期时间）
     */
    private static class EmailCodeInfo {
        private final String code;
        private final long expireTime;

        public EmailCodeInfo(String code, long expireTime) {
            this.code = code;
            this.expireTime = expireTime;
        }

        public String getCode() {
            return code;
        }

        public long getExpireTime() {
            return expireTime;
        }
    }
}
