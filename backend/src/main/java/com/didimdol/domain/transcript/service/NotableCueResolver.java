package com.didimdol.domain.transcript.service;

import com.didimdol.domain.message.entity.Message;
import com.didimdol.domain.message.enums.NotableCue;
import com.didimdol.domain.message.enums.Speaker;

import java.util.EnumSet;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class NotableCueResolver {

    private static final List<NotableCue> PRIORITY =
            List.of(NotableCue.RESISTANCE, NotableCue.CRYING, NotableCue.SILENCE, NotableCue.LAUGHING);
    private static final Pattern PARENTHESIS = Pattern.compile("\\(([^()]*)\\)");

    private NotableCueResolver() {
    }

    public static NotableCue resolve(Message message, boolean resistant) {
        if (message.getSpeaker() != Speaker.CLIENT) {
            return message.getNotableCue();
        }
        EnumSet<NotableCue> found = EnumSet.noneOf(NotableCue.class);
        if (message.getNotableCue() != null && message.getNotableCue() != NotableCue.RESISTANCE) {
            found.add(message.getNotableCue());
        }
        Matcher matcher = PARENTHESIS.matcher(message.getContent());
        while (matcher.find()) {
            String direction = matcher.group(1);
            if (direction.contains("울먹") || direction.contains("흐느")) {
                found.add(NotableCue.CRYING);
            }
            if (direction.contains("침묵")) {
                found.add(NotableCue.SILENCE);
            }
            if (direction.contains("웃")) {
                found.add(NotableCue.LAUGHING);
            }
        }
        if (resistant) {
            found.add(NotableCue.RESISTANCE);
        }
        return PRIORITY.stream().filter(found::contains).findFirst().orElse(null);
    }
}
