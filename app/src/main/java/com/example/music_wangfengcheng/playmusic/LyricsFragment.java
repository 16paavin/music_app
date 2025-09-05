package com.example.music_wangfengcheng.playmusic;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.music_wangfengcheng.R;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;

public class LyricsFragment extends Fragment {

    private TextView tvLyrics;
    private ScrollView scrollView;
    private List<Map.Entry<Long, String>> sortedLyricsList = new ArrayList<>();
    private Handler handler = new Handler(Looper.getMainLooper());
    private long currentTime = 0;
    private String lyricUrl;
    private boolean isUpdating = false;

    public static LyricsFragment newInstance(String lyricUrl) {
        LyricsFragment fragment = new LyricsFragment();
        Bundle args = new Bundle();
        args.putString("lyricUrl", lyricUrl);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            lyricUrl = getArguments().getString("lyricUrl");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.lyrics, container, false);
        tvLyrics = view.findViewById(R.id.tvLyrics);
        scrollView = view.findViewById(R.id.scrollView);

        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    String lyrics = fetchLyrics(lyricUrl);
                    Map<Long, String> lyricsMap = LyricsParser.parseLyrics(lyrics);
                    sortedLyricsList = new ArrayList<>(lyricsMap.entrySet());
                    Collections.sort(sortedLyricsList, Map.Entry.comparingByKey());

                    StringBuilder allLyrics = new StringBuilder();
                    for (Map.Entry<Long, String> entry : sortedLyricsList) {
                        allLyrics.append(entry.getValue()).append("\n");
                    }
                    final String finalLyrics = allLyrics.toString();
                    handler.post(new Runnable() {
                        @Override
                        public void run() {
                            tvLyrics.setText(finalLyrics);
                        }
                    });

                    // 开始更新歌词
                    startUpdatingLyrics();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }).start();

        return view;
    }

    static String fetchLyrics(String urlStr) throws IOException {
        URL url = new URL(urlStr);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        InputStream inputStream = connection.getInputStream();
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
        StringBuilder result = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            result.append(line).append("\n");
        }
        reader.close();
        inputStream.close();
        connection.disconnect();
        return result.toString();
    }

    private void startUpdatingLyrics() {
        isUpdating = true;
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (isUpdating) {
                    // 获取当前音乐播放时间，这里简单模拟递增
                    currentTime += 100;
                    updateLyrics(currentTime);
                    handler.postDelayed(this, 100);
                }
            }
        }, 100);
    }

    public void updateCurrentTime(long time) {
        currentTime = time;
        updateLyrics(currentTime);
    }

    public void pauseUpdating() {
        isUpdating = false;
    }

    public void resumeUpdating() {
        if (!isUpdating) {
            startUpdatingLyrics();
        }
    }

    public void updateLyricsUrl(String newLyricUrl) {
        lyricUrl = newLyricUrl;
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    String lyrics = fetchLyrics(lyricUrl);
                    Map<Long, String> lyricsMap = LyricsParser.parseLyrics(lyrics);
                    sortedLyricsList = new ArrayList<>(lyricsMap.entrySet());
                    Collections.sort(sortedLyricsList, Map.Entry.comparingByKey());

                    StringBuilder allLyrics = new StringBuilder();
                    for (Map.Entry<Long, String> entry : sortedLyricsList) {
                        allLyrics.append(entry.getValue()).append("\n");
                    }
                    final String finalLyrics = allLyrics.toString();
                    handler.post(new Runnable() {
                        @Override
                        public void run() {
                            tvLyrics.setText(finalLyrics);
                        }
                    });
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    private void updateLyrics(long currentTime) {
        int index = binarySearchForLyricIndex(currentTime);

        if (index != -1) {
            Map.Entry<Long, String> currentEntry = sortedLyricsList.get(index);
            String currentLyric = currentEntry.getValue();

            String allLyrics = tvLyrics.getText().toString();
            SpannableString spannableString = new SpannableString(allLyrics);
            int start = allLyrics.indexOf(currentLyric);
            if (start != -1) {
                int end = start + currentLyric.length();
                spannableString.setSpan(new ForegroundColorSpan(getResources().getColor(R.color.highlight_color)), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                tvLyrics.setText(spannableString);

                scrollToCurrentLyric(start);
            }
        }
    }

    private int binarySearchForLyricIndex(long currentTime) {
        int left = 0;
        int right = sortedLyricsList.size() - 1;
        int result = -1;

        while (left <= right) {
            int mid = left + (right - left) / 2;
            long time = sortedLyricsList.get(mid).getKey();

            if (time <= currentTime) {
                result = mid;
                left = mid + 1;
            } else {
                right = mid - 1;
            }
        }

        return result;
    }

    private void scrollToCurrentLyric(int start) {
        int lineCount = tvLyrics.getLayout().getLineForOffset(start);
        int scrollY = tvLyrics.getLayout().getLineTop(lineCount);
        int scrollViewHeight = scrollView.getHeight();
        int textViewHeight = tvLyrics.getHeight();
        int centerOffset = (scrollViewHeight - tvLyrics.getLineHeight()) / 2;
        int targetScrollY = scrollY - centerOffset;

        if (targetScrollY < 0) {
            targetScrollY = 0;
        } else if (targetScrollY > textViewHeight - scrollViewHeight) {
            targetScrollY = textViewHeight - scrollViewHeight;
        }

        scrollView.smoothScrollTo(0, targetScrollY);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        handler.removeCallbacksAndMessages(null);
    }
}