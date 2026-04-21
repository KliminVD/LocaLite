package com.localite.localite.util;

import com.localite.localite.entity.User;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@Component
public class TelegramInitDataValidator {

    public boolean validate(String initData, String botToken) {
        try {
            Map<String, String> dataMap = parseInitData(initData);
            String receivedHash = dataMap.remove("hash");
            if (receivedHash == null) return false;

            String dataCheckString = buildDataCheckString(dataMap);

            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec("WebAppData".getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] secretKey = mac.doFinal(botToken.getBytes(StandardCharsets.UTF_8));

            mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secretKey, "HmacSHA256"));
            byte[] calculatedHash = mac.doFinal(dataCheckString.getBytes(StandardCharsets.UTF_8));

            return bytesToHex(calculatedHash).equals(receivedHash);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public User parseUser(String initData) {
        Map<String, String> dataMap = parseInitData(initData);
        String userJson = dataMap.get("user");
        if (userJson == null) return null;

        User user = new User();
        user.setTelegramId(extractLong(userJson, "id"));
        user.setUsername(extractString(userJson, "username"));
        user.setFirstName(extractString(userJson, "first_name"));
        user.setLastName(extractString(userJson, "last_name"));
        user.setPhotoUrl(extractString(userJson, "photo_url"));

        return user;
    }

    // Вспомогательные методы (те же, что были раньше)
    private Map<String, String> parseInitData(String initData) {
        Map<String, String> map = new HashMap<>();
        for (String pair : initData.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                map.put(kv[0], URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
            }
        }
        return map;
    }

    private String buildDataCheckString(Map<String, String> data) {
        return data.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> e.getKey() + "=" + e.getValue())
                .reduce((a, b) -> a + "\n" + b)
                .orElse("");
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) sb.append(String.format("%02x", b));
        return sb.toString();
    }

    private Long extractLong(String json, String key) {
        String val = extractString(json, key);
        return val != null ? Long.parseLong(val) : null;
    }

    private String extractString(String json, String key) {
        String pattern = "\"" + key + "\":\"?([^,\"}]+)\"?";
        java.util.regex.Matcher m = java.util.regex.Pattern.compile(pattern).matcher(json);
        return m.find() ? m.group(1) : null;
    }
}