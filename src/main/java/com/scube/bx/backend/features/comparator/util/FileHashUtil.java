package com.scube.bx.backend.features.comparator.util;

import lombok.SneakyThrows;
import lombok.experimental.UtilityClass;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.security.MessageDigest;

@UtilityClass
public class FileHashUtil {
    @SneakyThrows
    public static String computeMD5Hash(MultipartFile multipartFile) {
        MessageDigest md = MessageDigest.getInstance("MD5");

        try (InputStream is = multipartFile.getInputStream()) {
            byte[] buffer = new byte[8192];
            int bytesRead;

            while ((bytesRead = is.read(buffer)) != -1) {
                md.update(buffer, 0, bytesRead);
            }
        }

        byte[] md5Bytes = md.digest();

        StringBuilder sb = new StringBuilder();
        for (byte b : md5Bytes) {
            sb.append(String.format("%02x", b));
        }

        return sb.toString();
    }
}
