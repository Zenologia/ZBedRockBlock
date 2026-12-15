package com.zenologia.zbedrockblock;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.minimessage.MiniMessage;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class MessageParser {
    private static final String LEGACY_CODE = "&(?:x(?:&[0-9a-f]){6}|#[0-9a-f]{6}|[0-9a-fk-or])";
    private static final Pattern LEGACY_AMP = Pattern.compile(LEGACY_CODE, Pattern.CASE_INSENSITIVE);
    private static final Pattern TAG_OR_CODE = Pattern.compile("<[^>]+>|" + LEGACY_CODE, Pattern.CASE_INSENSITIVE);

    private static final LegacyComponentSerializer SPIGOT = LegacyComponentSerializer.builder()
            .character('§').hexColors().useUnusualXRepeatedCharacterHexFormat().build();

    private MessageParser() {}

    static String toLegacy(Component message) {
        return SPIGOT.serialize(message);
    }

    static Component parse(String raw) {
        if (raw == null || raw.isEmpty()) return Component.empty();
        boolean looksMini = raw.indexOf('<') != -1 && raw.indexOf('>') != -1;
        boolean looksLegacy = LEGACY_AMP.matcher(raw).find();

        if (looksMini) {
            try {
                return MiniMessage.miniMessage().deserialize(looksLegacy ? convertCodes(raw) : raw);
            } catch (Exception ignored) { /* fallback below */ }
        }
        if (looksLegacy) {
            try {
                return LegacyComponentSerializer.legacyAmpersand().deserialize(raw);
            } catch (Exception ignored) { /* try plain */ }
        }
        return Component.text(raw);
    }

    private static String convertCodes(String raw) {
        return TAG_OR_CODE.matcher(raw).replaceAll(match -> {
            String token = match.group();
            // Leave tag arguments (including URLs) untouched.
            if (token.startsWith("<")) return Matcher.quoteReplacement(token);
            if (token.startsWith("&#")) return "<" + token.substring(1) + ">";
            if (token.length() > 2) return "<#" + token.substring(2).replace("&", "") + ">";

            var format = LegacyComponentSerializer.parseChar(Character.toLowerCase(token.charAt(1)));
            if (format == null) return token;
            if (format.reset()) return "<reset>";
            if (format.color() != null) return "<" + format.color().asHexString() + ">";
            return "<" + format.decoration() + ">";
        });
    }
}
