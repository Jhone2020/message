package com.yang.shixione.util;


import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * MD5工具类（用于生成幂等唯一标识）
 */
public class Md5Util {

    /**
     * MD5加密（返回32位小写字符串）
     */
    public static String md5(String content) {
        if (content == null) {
            content = "";
        }
        try {
            // 创建MD5加密对象
            MessageDigest md5 = MessageDigest.getInstance("MD5");
            // 加密字节数组
            byte[] bytes = md5.digest(content.getBytes());
            // 转成16进制字符串
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                String hex = Integer.toHexString(b & 0xff);
                if (hex.length() == 1) {
                    sb.append("0");
                }
                sb.append(hex);
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5加密失败", e);
        }
    }
}
