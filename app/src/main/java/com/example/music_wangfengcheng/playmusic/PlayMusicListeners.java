package com.example.music_wangfengcheng.playmusic;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.ImageView;
import android.widget.SeekBar;

import androidx.fragment.app.FragmentManager;

import com.example.music_wangfengcheng.R;
import com.example.music_wangfengcheng.musiclist.MusicListDialog;

import java.util.Random;

public class PlayMusicListeners {
    private PlayMusicActivity activity;
    private ImageView shutdownImageView;
    private ImageView likeButton;
    private ImageView orderPlayImageView;
    private ImageView playImageView;
    private ImageView lastSongImageView;
    private ImageView nextSongImageView;

    private ImageView playlistImageView;
    private SeekBar seekBar;

    private boolean isLiked = false;
    private int playMode = 0; // 0: 顺序播放, 1: 单曲循环, 2: 随机播放
    private boolean isPlaying = true;

    private SharedPreferences sharedPreferences;
    public static final String PREF_NAME = "MusicLikes";

    public PlayMusicListeners(PlayMusicActivity activity,
                              ImageView shutdownImageView,
                              ImageView likeButton,
                              ImageView orderPlayImageView,
                              ImageView playImageView,
                              ImageView lastSongImageView,
                              ImageView nextSongImageView,
                              ImageView playlistImageView,
                              SeekBar seekBar) {
        this.activity = activity;
        this.shutdownImageView = shutdownImageView;
        this.likeButton = likeButton;
        this.orderPlayImageView = orderPlayImageView;
        this.playImageView = playImageView;
        this.lastSongImageView = lastSongImageView;
        this.nextSongImageView = nextSongImageView;
        this.playlistImageView = playlistImageView;
        this.seekBar = seekBar;

        sharedPreferences = activity.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        // 读取当前歌曲的喜欢状态
        isLiked = sharedPreferences.getBoolean(getCurrentSongKey(), false);
        likeButton.setImageResource(isLiked ? R.drawable.like_2 : R.drawable.like_1);
    }

    String getCurrentSongKey() {
        return "like_" + activity.getMusicList().get(activity.getCurrentPosition()).getId();
    }

    public void setupClickListeners() {
        shutdownImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                activity.finish();
                activity.overridePendingTransition(0,R.anim.slide_down_out);
            }
        });

        likeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AnimatorSet currentAnimator = null;
                if (currentAnimator != null) {
                    currentAnimator.cancel();
                }

                isLiked = !isLiked;
                likeButton.setImageResource(isLiked ? R.drawable.like_2 : R.drawable.like_1);

                // 保存喜欢状态
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putBoolean(getCurrentSongKey(), isLiked);
                editor.apply();

                currentAnimator = new AnimatorSet();

                if (isLiked) {
                    PropertyValuesHolder scaleX = PropertyValuesHolder.ofFloat("scaleX", 1.0f, 1.2f, 1.0f);
                    PropertyValuesHolder scaleY = PropertyValuesHolder.ofFloat("scaleY", 1.0f, 1.2f, 1.0f);
                    PropertyValuesHolder rotationY = PropertyValuesHolder.ofFloat("rotationY", 0f, 360f);

                    ObjectAnimator animator = ObjectAnimator.ofPropertyValuesHolder(likeButton, scaleX, scaleY, rotationY);
                    animator.setDuration(1000);
                    currentAnimator.play(animator);
                } else {
                    PropertyValuesHolder scaleX = PropertyValuesHolder.ofFloat("scaleX", 1.0f, 0.8f, 1.0f);
                    PropertyValuesHolder scaleY = PropertyValuesHolder.ofFloat("scaleY", 1.0f, 0.8f, 1.0f);

                    ObjectAnimator animator = ObjectAnimator.ofPropertyValuesHolder(likeButton, scaleX, scaleY);
                    animator.setDuration(1000);
                    currentAnimator.play(animator);
                }

                currentAnimator.start();
            }
        });

        orderPlayImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                playMode = (playMode + 1) % 3;
                switch (playMode) {
                    case 0:
                        orderPlayImageView.setImageResource(R.drawable.order_play);
                        break;
                    case 1:
                        orderPlayImageView.setImageResource(R.drawable.orderone_play);
                        break;
                    case 2:
                        orderPlayImageView.setImageResource(R.drawable.random_play);
                        break;
                }
            }
        });

        playImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isPlaying) {
                    activity.pauseMusic();
                    isPlaying = false;
                    playImageView.setImageResource(R.drawable.pause);
                    if (activity.getSeekBarController() != null) {
                        activity.getSeekBarController().stopUpdating();
                    }
                    if (activity.getLyricsFragment() != null) {
                        activity.getLyricsFragment().pauseUpdating();
                    }
                } else {
                    activity.resumeMusic();
                    isPlaying = true;
                    playImageView.setImageResource(R.drawable.play);
                    if (activity.getSeekBarController() != null) {
                        activity.getSeekBarController().startUpdating();
                    }
                    if (activity.getLyricsFragment() != null) {
                        activity.getLyricsFragment().resumeUpdating();
                    }
                }
            }
        });

        lastSongImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int newPosition = (activity.getCurrentPosition() - 1 + activity.getMusicList().size()) % activity.getMusicList().size();
                switch (playMode) {
                    case 0:
                        break;
                    case 1:
                        newPosition = (newPosition + 1) % activity.getMusicList().size();
                        break;
                    case 2: // 随机播放
                        Random random = new Random();
                        newPosition = random.nextInt(activity.getMusicList().size());
                        break;
                }
                activity.setCurrentPosition(newPosition);
                activity.playMusic(newPosition);
                if (activity.getSeekBarController() != null) {
                    activity.getSeekBarController().updateMusicInfo();
                }
                if (activity.getLyricsFragment() != null) {
                    String newLyrics = activity.getMusicList().get(newPosition).getLyricUrl();
                    activity.getLyricsFragment().updateLyricsUrl(newLyrics);
                    activity.getLyricsFragment().updateCurrentTime(0);
                }
                activity.updateSongInfo();
                activity.updateSongCoverAndColor(newPosition);

                // 更新喜欢状态
                isLiked = sharedPreferences.getBoolean(getCurrentSongKey(), false);
                likeButton.setImageResource(isLiked ? R.drawable.like_2 : R.drawable.like_1);
            }
        });

        nextSongImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int newPosition = activity.getCurrentPosition();
                switch (playMode) {
                    case 0: // 顺序播放
                        newPosition = (newPosition + 1) % activity.getMusicList().size();
                        break;
                    case 1: // 单曲循环
                        break;
                    case 2: // 随机播放
                        Random random = new Random();
                        newPosition = random.nextInt(activity.getMusicList().size());
                        break;
                }
                activity.setCurrentPosition(newPosition);
                activity.playMusic(newPosition);
                if (activity.getSeekBarController() != null) {
                    activity.getSeekBarController().updateMusicInfo();
                }
                if (activity.getLyricsFragment() != null) {
                    String newLyrics = activity.getMusicList().get(newPosition).getLyricUrl();
                    activity.getLyricsFragment().updateLyricsUrl(newLyrics);
                    activity.getLyricsFragment().updateCurrentTime(0);
                }
                activity.updateSongInfo();
                activity.updateSongCoverAndColor(newPosition);

                isLiked = sharedPreferences.getBoolean(getCurrentSongKey(), false);
                likeButton.setImageResource(isLiked ? R.drawable.like_2 : R.drawable.like_1);
            }
        });

        playlistImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showMusicListDialog();
            }
        });


        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    if (activity.isServiceBound()) {
                        activity.getMusicPlayerService().seekTo(progress);
                        if (activity.getLyricsFragment() != null) {
                            activity.getLyricsFragment().updateCurrentTime(progress);
                        }
                    }
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
    }

    private void showMusicListDialog() {
        MusicListDialog dialog = new MusicListDialog();
        dialog.show(activity.getSupportFragmentManager(), "MusicListDialog");
    }


    // Getters and setters
    public boolean isPlaying() {
        return isPlaying;
    }

    public void setPlaying(boolean playing) {
        isPlaying = playing;
    }

    public int getPlayMode() {
        return playMode;
    }

    public void setPlayMode(int playMode) {
        this.playMode = playMode;
    }
}