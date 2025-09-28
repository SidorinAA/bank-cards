package com.example.bankcards.util;

import jakarta.annotation.Nullable;
import org.springframework.stereotype.Component;

@Component
public class CardNumberUtil {

    public String maskCardNumber(String cardNumber, @Nullable MaskFormat format) {
        if (cardNumber == null) return null;

        String cleanNumber = cardNumber.replaceAll("\\D", "");

        if (cleanNumber.length() < 4) {
            return cardNumber;
        }

        String lastFour = cleanNumber.substring(cleanNumber.length() - 4);

        switch (format) {
            case FULL_MASK:
                return "**** **** **** " + lastFour;

            case PARTIAL_MASK:
                if (cleanNumber.length() >= 10) {
                    String firstSix = cleanNumber.substring(0, 6);
                    String firstPart = formatCardNumber(firstSix).substring(0, 6);
                    return firstPart + "** **** " + lastFour;
                }
                return "**** **** **** " + lastFour;

            default:
                return "**** **** **** " + lastFour;
        }
    }

    public  String maskCardNumber(String cardNumber) {
        return maskCardNumber(cardNumber, MaskFormat.FULL_MASK);
    }

    public  String formatCardNumber(String cardNumber) {
        if (cardNumber == null) return null;

        String clean = cardNumber.replaceAll("\\s", "");
        if (clean.length() == 0) return cardNumber;

        StringBuilder formatted = new StringBuilder();

        for (int i = 0; i < clean.length(); i++) {
            if (i > 0 && i % 4 == 0) {
                formatted.append(" ");
            }
            formatted.append(clean.charAt(i));
        }

        return formatted.toString();
    }

    public String generateCardNumber() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 16; i++) {
            sb.append((int) (Math.random() * 10));
        }
        return sb.toString();
    }

    public enum MaskFormat {
        FULL_MASK,
        PARTIAL_MASK,
        CUSTOM_MASK
    }
}
