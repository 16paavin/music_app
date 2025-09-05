package com.example.music_wangfengcheng.playmusic;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LyricsParser {
    public static Map<Long, String> parseLyrics(String lyrics) {
        Map<Long, String> lyricsMap = new HashMap<>();
        String[] lines = lyrics.split("\n");
        Pattern pattern = Pattern.compile("\\[(\\d{2}):(\\d{2})\\.(\\d{2})\\](.*)");
        for (String line : lines) {
            Matcher matcher = pattern.matcher(line);
            if (matcher.matches()) {
                int minutes = Integer.parseInt(matcher.group(1));
                int seconds = Integer.parseInt(matcher.group(2));
                int millis = Integer.parseInt(matcher.group(3));
                long time = minutes * 60 * 1000 + seconds * 1000 + millis * 10;
                String lyric = matcher.group(4).trim();
                lyricsMap.put(time, lyric);
            }
        }
        return lyricsMap;
    }
}