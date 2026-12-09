package vn.troviet.authservice.service;

import java.util.regex.Pattern;

final class AccountPhone {

    private static final Pattern CANONICAL = Pattern.compile("[+][1-9][0-9]{8,14}");

    private AccountPhone() {
    }

    static String normalize(String value) {
        if (value == null) {
            return null;
        }
        String phone = value.replaceAll("[\\s().-]", "");
        if (phone.startsWith("0")) {
            phone = "+84" + phone.substring(1);
        } else if (!phone.startsWith("+")) {
            phone = "+" + phone;
        }
        return CANONICAL.matcher(phone).matches() ? phone : null;
    }
}
