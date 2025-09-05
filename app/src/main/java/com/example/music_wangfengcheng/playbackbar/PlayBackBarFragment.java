package com.example.music_wangfengcheng.playbackbar;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.music_wangfengcheng.R;
import com.example.music_wangfengcheng.JsonParser.MusicInfo;
import com.example.music_wangfengcheng.musiclist.MusicListDialog;
import com.example.music_wangfengcheng.playmusic.MusicPlayerService;

import java.util.concurrent.TimeUnit;

public class PlayBackBarFragment extends Fragment implements MusicPlayerService.OnPlayStateChangedListener, MusicPlayerService.OnMusicPositionChangedListener, MusicPlayerService.OnMusicChangedListener {

    private ImageView ivPlay;
    private ImageView ivPlaylist;
    private SeekBar seekBar;
    private MusicPlayerService musicPlayerService;
    private boolean isServiceBound;
    private boolean isPlaying = false;
    private TextView songNameTextView;
    private TextView songAuthorTextView;
    private TextView currentTimeTextView;
    private TextView totalTimeTextView;
    private Handler handler = new Handler();

    private ServiceConnection serviceConnection = new ServiceConnection() {

        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            MusicPlayerService.LocalBinder binder = (MusicPlayerService.LocalBinder) service;
            musicPlayerService = binder.getService();
            isServiceBound = true;

            if (musicPlayerService != null) {
                isPlaying = musicPlayerService.isPlaying();
                updatePlayButtonIcon();
                musicPlayerService.setOnPlayStateChangedListener(PlayBackBarFragment.this);
                musicPlayerService.setOnMusicPositionChangedListener(PlayBackBarFragment.this);
                musicPlayerService.setOnMusicListChangedListener(() -> {
                    onPlayStateChanged(true);
                });
                musicPlayerService.setOnMusicChangedListener(PlayBackBarFragment.this);
                updateSongInfo();
                Log.e("wfc", "Service connected");
                updateSeekBar();
                onPlayStateChanged(true);
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            isServiceBound = false;
        }
    };

    @Override
    public void onMusicChanged() {
        onPlayStateChanged(true);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.playbackbar, container, false);

        ivPlay = view.findViewById(R.id.ivPlay);
        ivPlaylist = view.findViewById(R.id.ivPlaylist);
        seekBar = view.findViewById(R.id.seekBar);
        songNameTextView = view.findViewById(R.id.song_musicName);
        songAuthorTextView = view.findViewById(R.id.song_author);
        currentTimeTextView = view.findViewById(R.id.currentTime);
        totalTimeTextView = view.findViewById(R.id.totalTime);

        Intent serviceIntent = new Intent(getActivity(), MusicPlayerService.class);
        getActivity().bindService(serviceIntent, serviceConnection, Context.BIND_AUTO_CREATE);

        ivPlay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isServiceBound && musicPlayerService != null) {
                    if (isPlaying) {
                        musicPlayerService.pauseMusic();
                    } else {
                        musicPlayerService.resumeMusic();
                    }
                }
            }
        });

        ivPlaylist.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showMusicListDialog();
            }
        });

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && isServiceBound && musicPlayerService != null) {
                    musicPlayerService.seekTo(progress);
                    onPlayStateChanged(true);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        return view;
    }

    private void updatePlayButtonIcon() {
        if (ivPlay != null) {
            ivPlay.setImageResource(isPlaying ? R.drawable.playgrey : R.drawable.pausegrey);
        }
    }

    private void showMusicListDialog() {
        MusicListDialog dialog = new MusicListDialog();
        dialog.show(getChildFragmentManager(), "MusicListDialog");
    }

    private void updateSongInfo() {
        Log.e("wfc2", "updateSongInfo");
        if (isServiceBound && musicPlayerService != null) {
            Log.e("wfc2", "updateSongInfo");
            MusicInfo currentMusicInfo = musicPlayerService.getCurrentMusicInfo();

            if (currentMusicInfo != null) {
                songNameTextView.setText(currentMusicInfo.getMusicName());
                songAuthorTextView.setText(currentMusicInfo.getAuthor());
            }
        }
    }

    private void updateSeekBar() {
        if (isServiceBound && musicPlayerService != null) {
            int duration = musicPlayerService.getMediaPlayer().getDuration();
            seekBar.setMax(duration);
            totalTimeTextView.setText(formatTime(duration));

            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (isServiceBound && musicPlayerService != null) {
                        int currentPosition = musicPlayerService.getMediaPlayer().getCurrentPosition();
                        seekBar.setProgress(currentPosition);
                        currentTimeTextView.setText(formatTime(currentPosition));
                        handler.postDelayed(this, 1000);
                    }
                }
            }, 1000);
        }
    }

    private String formatTime(int millis) {
        return String.format("%02d:%02d",
                TimeUnit.MILLISECONDS.toMinutes(millis),
                TimeUnit.MILLISECONDS.toSeconds(millis) -
                        TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(millis))
        );
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (isServiceBound) {
            getActivity().unbindService(serviceConnection);
            isServiceBound = false;
        }
        handler.removeCallbacksAndMessages(null);
    }

    @Override
    public void onPlayStateChanged(boolean isPlaying) {
        this.isPlaying = isPlaying;
        updatePlayButtonIcon();
        updateSongInfo();
        Log.e("wfc", "onPlayStateChanged: " + isPlaying);
        if (isPlaying) {
            updateSeekBar();
        }
    }

    @Override
    public void onMusicPositionChanged(int position) {
        updateSongInfo();
        updateSeekBar();
        onPlayStateChanged(true);
    }


}