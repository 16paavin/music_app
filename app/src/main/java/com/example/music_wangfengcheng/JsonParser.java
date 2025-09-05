package com.example.music_wangfengcheng;

import android.util.Log;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class JsonParser {
    private static final String TAG = "JsonParser";
    private static final String BASE_API_URL = "https://hotfix-service-prod.g.mi.com/music/homePage";
    private static final OkHttpClient client = new OkHttpClient();

    public static List<ModuleInfo> fetchModuleData(int current, int size) {
        List<ModuleInfo> moduleList = new ArrayList<>();
        String apiUrl = BASE_API_URL + "?current=" + current + "&size=" + size;

        Request request = new Request.Builder()
                .url(apiUrl)
                .get()
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) throw new IOException("Unexpected code " + response);

            String jsonStr = response.body().string();
            moduleList = parseJson(jsonStr);

        } catch (IOException | JSONException e) {
            Log.e(TAG, "Error fetching module data", e);
        }

        return moduleList;
    }

    private static List<ModuleInfo> parseJson(String jsonStr) throws JSONException {
        // 解析逻辑保持不变
        List<ModuleInfo> moduleList = new ArrayList<>();

        JSONObject root = new JSONObject(jsonStr);
        JSONObject dataObj = root.getJSONObject("data");
        JSONArray recordsArray = dataObj.getJSONArray("records");

        for (int i = 0; i < recordsArray.length(); i++) {
            JSONObject record = recordsArray.getJSONObject(i);

            int moduleConfigId = record.optInt("moduleConfigId");
            String moduleName = record.optString("moduleName");
            int style = record.optInt("style");

            // 解析音乐列表
            JSONArray musicArray = record.getJSONArray("musicInfoList");
            List<MusicInfo> musicList = new ArrayList<>();

            for (int j = 0; j < musicArray.length(); j++) {
                JSONObject musicObj = musicArray.getJSONObject(j);

                long id = musicObj.optLong("id");
                String musicName = musicObj.optString("musicName");
                String author = musicObj.optString("author");
                String coverUrl = musicObj.optString("coverUrl");
                String musicUrl = musicObj.optString("musicUrl");
                String lyricUrl = musicObj.optString("lyricUrl");

                musicList.add(new MusicInfo(id, musicName, author, coverUrl, musicUrl, lyricUrl));
            }

            // 创建模块信息对象
            moduleList.add(new ModuleInfo(moduleConfigId, moduleName, style, musicList));
        }

        return moduleList;
    }

    // 内部类保持不变
    public static class ModuleInfo {
        private int moduleConfigId;
        private String moduleName;
        private int style;
        private List<MusicInfo> musicList;

        public ModuleInfo(int moduleConfigId, String moduleName, int style, List<MusicInfo> musicList) {
            this.moduleConfigId = moduleConfigId;
            this.moduleName = moduleName;
            this.style = style;
            this.musicList = musicList;
        }

        public int getStyle() {
            return style;
        }

        public List<MusicInfo> getMusicList() {
            return musicList;
        }
    }

    public static class MusicInfo implements java.io.Serializable {
        private Long id;
        private String musicName;
        private String author;
        private String coverUrl;
        private String musicUrl;
        private String lyricUrl;

        public MusicInfo(Long id, String musicName, String author, String coverUrl, String musicUrl, String lyricUrl) {
            this.id = id;
            this.musicName = musicName;
            this.author = author;
            this.coverUrl = coverUrl;
            this.musicUrl = musicUrl;
            this.lyricUrl = lyricUrl;
        }

        // Getter 和 Setter 方法
        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getMusicName() {
            return musicName;
        }

        public void setMusicName(String musicName) {
            this.musicName = musicName;
        }

        public String getAuthor() {
            return author;
        }

        public void setAuthor(String author) {
            this.author = author;
        }

        public String getCoverUrl() {
            return coverUrl;
        }

        public void setCoverUrl(String coverUrl) {
            this.coverUrl = coverUrl;
        }

        public String getMusicUrl() {
            return musicUrl;
        }

        public void setMusicUrl(String musicUrl) {
            this.musicUrl = musicUrl;
        }

        public String getLyricUrl() {
            return lyricUrl;
        }

        public void setLyricUrl(String lyricUrl) {
            this.lyricUrl = lyricUrl;
        }
    }
}