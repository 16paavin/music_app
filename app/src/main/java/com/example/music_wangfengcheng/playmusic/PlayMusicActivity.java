package com.example.music_wangfengcheng.playmusic;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.IBinder;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;

import com.example.music_wangfengcheng.R;
import com.example.music_wangfengcheng.JsonParser.MusicInfo;

import java.util.ArrayList;
import java.util.List;

public class PlayMusicActivity extends AppCompatActivity implements SongCoverFragment.OnColorPaletteListener {

    private ImageView shutdownImageView;
    private ImageView likeButton;
    private ImageView orderPlayImageView;
    private ImageView playImageView;
    private ImageView lastSongImageView;
    private ImageView nextSongImageView;
    private ImageView playlistImageView;
    private SeekBar seekBar;
    private TextView tvCurrentTime;
    private TextView tvTotalTime;
    private TextView songMusicName;
    private TextView songAuthor;

    private List<MusicInfo> musicList = new ArrayList<>();
    private int currentPosition;

    private MusicPlayerService musicPlayerService;
    private boolean isServiceBound;
    private SeekBarController seekBarController;
    private PlayMusicListeners listeners;

    private ServiceConnection serviceConnection = new ServiceConnection() {

        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            MusicPlayerService.LocalBinder binder = (MusicPlayerService.LocalBinder) service;
            musicPlayerService = binder.getService();
            isServiceBound = true;
            playMusic(currentPosition);

            seekBarController = new SeekBarController(seekBar, tvCurrentTime, tvTotalTime, musicPlayerService);

            // 设置音乐播放完成监听器
            musicPlayerService.setOnCompletionListener(() -> {
                int newPosition = currentPosition;
                switch (listeners.getPlayMode()) { // 使用监听器中的播放模式
                    case 0: // 顺序播放
                        newPosition = (newPosition + 1) % musicList.size();
                        break;
                    case 1: // 单曲循环
                        break;
                    case 2: // 随机播放
                        java.util.Random random = new java.util.Random();
                        newPosition = random.nextInt(musicList.size());
                        break;
                }
                currentPosition = newPosition;
                playMusic(currentPosition);
                if (seekBarController != null) {
                    seekBarController.updateMusicInfo();
                }
                if (getLyricsFragment() != null) {
                    String newLyrics = musicList.get(currentPosition).getLyricUrl();
                    getLyricsFragment().updateLyricsUrl(newLyrics);
                    getLyricsFragment().updateCurrentTime(0);
                }
                updateSongInfo();
                updateSongCoverAndColor(newPosition);
            });
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            isServiceBound = false;
            if (seekBarController != null) {
                seekBarController.stopUpdating();
            }
        }
    };

    private LyricsFragment lyricsFragment;
    private GestureDetector gestureDetector;
    private static final int SWIPE_THRESHOLD = 80;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.fragment_music_play);

        initViews();

        Intent intent = getIntent();
        if (intent != null) {
            try {
                musicList = (List<MusicInfo>) intent.getSerializableExtra("musicList");
                currentPosition = intent.getIntExtra("currentPosition", 0);
            } catch (ClassCastException e) {
                e.printStackTrace();
            }
        }

        // 初始化监听器
        listeners = new PlayMusicListeners(this,
                shutdownImageView,
                likeButton,
                orderPlayImageView,
                playImageView,
                lastSongImageView,
                nextSongImageView,
                playlistImageView,
                seekBar);
        listeners.setupClickListeners();

        setupViewPager();

        Intent serviceIntent = new Intent(this, MusicPlayerService.class);
        serviceIntent.putExtra("musicList", (java.io.Serializable) musicList);
        serviceIntent.putExtra("currentPosition", currentPosition);
        startService(serviceIntent);
        bindService(serviceIntent, serviceConnection, 0);

        updateSongInfo();

        gestureDetector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
                try {
                    float diffY = e2.getY() - e1.getY();
                    if (Math.abs(diffY) > SWIPE_THRESHOLD && diffY > 0) {
                        finish();
                        overridePendingTransition(0, R.anim.slide_down_out);
                        return true;
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return false;
            }
        });
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        return gestureDetector.onTouchEvent(event);
    }

    private void setupViewPager() {
        ViewPager viewPager = findViewById(R.id.play_view_pager);
        MusicPagerAdapter adapter = new MusicPagerAdapter(getSupportFragmentManager());

        String coverUrl = musicList.get(currentPosition).getCoverUrl();
        SongCoverFragment songCoverFragment = SongCoverFragment.newInstance(coverUrl);
        songCoverFragment.setOnColorPaletteListener(this);
        adapter.addFragment(songCoverFragment);

        String lyrics = musicList.get(currentPosition).getLyricUrl();
        lyricsFragment = LyricsFragment.newInstance(lyrics);
        adapter.addFragment(lyricsFragment);

        viewPager.setAdapter(adapter);
    }

    private void initViews() {
        shutdownImageView = findViewById(R.id.shutdown);
        likeButton = findViewById(R.id.like_button);
        orderPlayImageView = findViewById(R.id.ivOrderPlay);
        playImageView = findViewById(R.id.ivPlay);
        lastSongImageView = findViewById(R.id.ivLastSong);
        nextSongImageView = findViewById(R.id.ivNextSong);
        playlistImageView= findViewById(R.id.ivPlaylist);
        seekBar = findViewById(R.id.seekBar);
        tvCurrentTime = findViewById(R.id.tvCurrentTime);
        tvTotalTime = findViewById(R.id.tvTotalTime);
        songMusicName = findViewById(R.id.song_musicName);
        songAuthor = findViewById(R.id.song_author);
    }

    void playMusic(int position) {
        if (isServiceBound) {
            musicPlayerService.playMusic(position);
        }
    }

    void pauseMusic() {
        if (isServiceBound) {
            musicPlayerService.pauseMusic();
        }
    }

    void resumeMusic() {
        if (isServiceBound) {
            musicPlayerService.resumeMusic();
        }
    }

    void updateSongInfo() {
        if (currentPosition >= 0 && currentPosition < musicList.size()) {
            MusicInfo musicInfo = musicList.get(currentPosition);
            songMusicName.setText(musicInfo.getMusicName());
            songAuthor.setText(musicInfo.getAuthor());
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (isServiceBound) {
            unbindService(serviceConnection);
            isServiceBound = false;
        }
        if (seekBarController != null) {
            seekBarController.stopUpdating();
        }
    }

    @Override
    public void onColorPaletteGenerated(int color) {
        View fragmentMusicPlay = findViewById(R.id.fragment_music_play);
        fragmentMusicPlay.setBackgroundColor(color);
    }

    public MusicPlayerService getMusicPlayerService() {
        return musicPlayerService;
    }

    public boolean isServiceBound() {
        return isServiceBound;
    }

    public SeekBarController getSeekBarController() {
        return seekBarController;
    }

    public LyricsFragment getLyricsFragment() {
        return lyricsFragment;
    }

    public List<MusicInfo> getMusicList() {
        return musicList;
    }

    public int getCurrentPosition() {
        return currentPosition;
    }

    public void setCurrentPosition(int currentPosition) {
        this.currentPosition = currentPosition;
    }

    public void updateSongCoverAndColor(int newPosition) {
        int position = newPosition;
        String coverUrl = musicList.get(position).getCoverUrl();
        ViewPager viewPager = findViewById(R.id.play_view_pager);
        MusicPagerAdapter adapter = (MusicPagerAdapter) viewPager.getAdapter();

        Fragment songCoverFragment = adapter.getItem(0);
        if (songCoverFragment instanceof SongCoverFragment) {
            SongCoverFragment coverFragment = (SongCoverFragment) songCoverFragment;
            coverFragment.updateCoverUrl(coverUrl);
        }
    }

    public void updateUIAfterSongChange(int position) {
        currentPosition = position;
        playMusic(position);
        if (seekBarController != null) {
            seekBarController.updateMusicInfo();
        }
        if (getLyricsFragment() != null) {
            String newLyrics = musicList.get(position).getLyricUrl();
            getLyricsFragment().updateLyricsUrl(newLyrics);
            getLyricsFragment().updateCurrentTime(0);
        }
        updateSongInfo();
        updateSongCoverAndColor(position);

        SharedPreferences sharedPreferences = getSharedPreferences(PlayMusicListeners.PREF_NAME, Context.MODE_PRIVATE);
        boolean isLiked = sharedPreferences.getBoolean(listeners.getCurrentSongKey(), false);
        likeButton.setImageResource(isLiked ? R.drawable.like_2 : R.drawable.like_1);
    }
}