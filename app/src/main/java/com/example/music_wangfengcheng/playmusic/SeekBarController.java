package com.example.music_wangfengcheng.playmusic;

import android.os.Handler;
import android.widget.SeekBar;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;

public class SeekBarController {
    private SeekBar seekBar;
    private TextView tvCurrentTime;
    private TextView tvTotalTime;
    private MusicPlayerService musicPlayerService;
    private Handler handler = new Handler();
    private Runnable updateSeekBarRunnable = new Runnable() {
        @Override
        public void run() {
            if (musicPlayerService != null && musicPlayerService.mediaPlayer.isPlaying()) {
                int currentPosition = musicPlayerService.mediaPlayer.getCurrentPosition();
                seekBar.setProgress(currentPosition);
                tvCurrentTime.setText(formatTime(currentPosition));
                handler.postDelayed(this, 1000);
            }
        }
    };

    public SeekBarController(SeekBar seekBar, TextView tvCurrentTime, TextView tvTotalTime, MusicPlayerService musicPlayerService) {
        this.seekBar = seekBar;
        this.tvCurrentTime = tvCurrentTime;
        this.tvTotalTime = tvTotalTime;
        this.musicPlayerService = musicPlayerService;
        setupSeekBar();
    }

    private void setupSeekBar() {
        // 设置进度条最大值为音乐总时长
        seekBar.setMax(musicPlayerService.mediaPlayer.getDuration());
        tvTotalTime.setText(formatTime(musicPlayerService.mediaPlayer.getDuration()));

        // 开始更新进度条
        handler.postDelayed(updateSeekBarRunnable, 1000);

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    musicPlayerService.seekTo(progress);
                    tvCurrentTime.setText(formatTime(progress));
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                handler.removeCallbacks(updateSeekBarRunnable);
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                handler.postDelayed(updateSeekBarRunnable, 1000);
            }
        });
    }

    public void startUpdating() {
        handler.postDelayed(updateSeekBarRunnable, 1000);
    }

    public void stopUpdating() {
        handler.removeCallbacks(updateSeekBarRunnable);
    }

    public void updateMusicInfo() {
        seekBar.setMax(musicPlayerService.mediaPlayer.getDuration());
        tvTotalTime.setText(formatTime(musicPlayerService.mediaPlayer.getDuration()));
        seekBar.setProgress(0);
        tvCurrentTime.setText("00:00");
    }

    private String formatTime(int millis) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("mm:ss");
        return dateFormat.format(new Date(millis));
    }
}