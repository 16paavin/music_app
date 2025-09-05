package com.example.music_wangfengcheng.playmusic;

import android.app.Service;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Binder;
import android.os.IBinder;
import android.util.Log;

import com.example.music_wangfengcheng.JsonParser.MusicInfo;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class MusicPlayerService extends Service {
    MediaPlayer mediaPlayer;
    private List<MusicInfo> musicList = new ArrayList<>();
    private int currentPosition;

    private final IBinder binder = new LocalBinder();

    private OnCompletionListener onCompletionListener;
    private OnPlayStateChangedListener onPlayStateChangedListener;
    private OnMusicPositionChangedListener onMusicPositionChangedListener;
    private OnMusicListChangedListener onMusicListChangedListener;
    private OnMusicChangedListener onMusicChangedListener;

    public interface OnMusicChangedListener {
        void onMusicChanged();
    }

    public void setOnCompletionListener(OnCompletionListener listener) {
        this.onCompletionListener = listener;
    }

    public void setOnPlayStateChangedListener(OnPlayStateChangedListener listener) {
        this.onPlayStateChangedListener = listener;
    }

    public void setOnMusicPositionChangedListener(OnMusicPositionChangedListener listener) {
        this.onMusicPositionChangedListener = listener;
    }

    public void setOnMusicListChangedListener(OnMusicListChangedListener listener) {
        this.onMusicListChangedListener = listener;
    }

    public void setOnMusicChangedListener(OnMusicChangedListener listener) {
        this.onMusicChangedListener = listener;
    }

    public class LocalBinder extends Binder {
        public MusicPlayerService getService() {
            return MusicPlayerService.this;
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        mediaPlayer = new MediaPlayer();
        mediaPlayer.setOnCompletionListener(mp -> {
            if (onCompletionListener != null) {
                onCompletionListener.onCompletion();
            }
            if (onPlayStateChangedListener != null) {
                onPlayStateChangedListener.onPlayStateChanged(false);
            }

            if (onMusicListChangedListener!= null){
                onMusicListChangedListener.onMusicListChanged();
            }
            // 播放完当前歌曲，自动播放下一首
            if (currentPosition < musicList.size() - 1) {
                currentPosition++;
                playMusic(currentPosition);
            }
        });
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null) {
            currentPosition = intent.getIntExtra("currentPosition", 0);
        }
        return START_STICKY;
    }

    public void playMusic(int position) {
        try {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
            }
            mediaPlayer.reset();
            mediaPlayer.setDataSource(musicList.get(position).getMusicUrl());
            mediaPlayer.prepare();
            mediaPlayer.start();
            currentPosition = position;
            if (onPlayStateChangedListener != null) {
                onPlayStateChangedListener.onPlayStateChanged(true);
                Log.e("wfc", "onPlayStateChanged: " + true);
            }
            if (onMusicPositionChangedListener != null) {
                onMusicPositionChangedListener.onMusicPositionChanged(position);
            }
            if (onMusicChangedListener != null) {
                onMusicChangedListener.onMusicChanged();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void resumeMusic() {
        if (mediaPlayer != null && !mediaPlayer.isPlaying()) {
            mediaPlayer.start();
            if (onPlayStateChangedListener != null) {
                onPlayStateChangedListener.onPlayStateChanged(true);
            }
        }
    }

    public void pauseMusic() {
        if (mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
            if (onPlayStateChangedListener != null) {
                onPlayStateChangedListener.onPlayStateChanged(false);
            }
        }
    }

    public void seekTo(int progress) {
        mediaPlayer.seekTo(progress);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

    public boolean isPlaying() {
        return mediaPlayer != null && mediaPlayer.isPlaying();
    }

    public MediaPlayer getMediaPlayer() {
        return mediaPlayer;
    }

    public List<MusicInfo> getMusicList() {
        return musicList;
    }

    public int getCurrentPosition() {
        return currentPosition;
    }

    public MusicInfo getCurrentMusicInfo() {
        if (musicList != null && currentPosition >= 0 && currentPosition < musicList.size()) {
            return musicList.get(currentPosition);
        }
        return null;
    }

    // 添加单个歌曲时检查重复
    public void addMusic(MusicInfo musicInfo) {
        if (musicInfo == null || isMusicExistsByName(musicInfo)) {
            return;
        }

        musicList.add(musicInfo);

        if (onMusicListChangedListener != null) {
            onMusicListChangedListener.onMusicListChanged();
        }
    }

    // 添加歌曲列表时检查重复（通过歌曲名称）
    public void addMusicList(List<MusicInfo> musicInfos) {
        if (musicInfos == null || musicInfos.isEmpty()) {
            return;
        }

        boolean hasNewMusic = false;
        for (MusicInfo musicInfo : musicInfos) {
            if (musicInfo != null && !isMusicExistsByName(musicInfo)) {
                musicList.add(musicInfo);
                hasNewMusic = true;
            }
        }

        if (hasNewMusic && onMusicListChangedListener != null) {
            onMusicListChangedListener.onMusicListChanged();
        }
    }

    // 检查歌曲是否已存在（通过歌曲名称）
    private boolean isMusicExistsByName(MusicInfo musicInfo) {
        if (musicInfo == null || musicList == null || musicList.isEmpty()) {
            return false;
        }

        // 获取待添加歌曲的名称（转为小写处理，忽略大小写）
        String newMusicName = musicInfo.getMusicName();
        if (newMusicName == null) {
            return false;
        }
        newMusicName = newMusicName.toLowerCase();

        // 遍历现有列表，检查是否存在相同名称的歌曲
        for (MusicInfo existing : musicList) {
            String existingName = existing.getMusicName();
            if (existingName != null && existingName.toLowerCase().equals(newMusicName)) {
                return true;
            }
        }

        return false;
    }

    // 从列表中移除歌曲
    public void removeMusic(int position) {
        if (musicList != null && position >= 0 && position < musicList.size()) {
            musicList.remove(position);
            if (onMusicListChangedListener != null) {
                onMusicListChangedListener.onMusicListChanged();
                if (position == currentPosition) {
                    playMusic(position + 1);
                }
            }
        }
    }

    public void clearMusicList() {
        if (musicList != null) {
            musicList.clear();
            if (onMusicListChangedListener != null) {
                onMusicListChangedListener.onMusicListChanged();
            }
        }
    }

    public void setCurrentPosition(int position) {
        this.currentPosition = position;
    }

    public interface OnCompletionListener {
        void onCompletion();
    }

    public interface OnPlayStateChangedListener {
        void onPlayStateChanged(boolean isPlaying);
    }

    public interface OnMusicPositionChangedListener {
        void onMusicPositionChanged(int position);
    }

    public interface OnMusicListChangedListener {
        void onMusicListChanged();
    }
}