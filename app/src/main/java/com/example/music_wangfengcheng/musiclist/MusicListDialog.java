package com.example.music_wangfengcheng.musiclist;

import android.app.Dialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.music_wangfengcheng.JsonParser.MusicInfo;
import com.example.music_wangfengcheng.R;
import com.example.music_wangfengcheng.playmusic.MusicPlayerService;
import com.example.music_wangfengcheng.playmusic.PlayMusicActivity;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.List;

public class MusicListDialog extends BottomSheetDialogFragment {

    private MusicPlayerService musicPlayerService;
    private boolean isServiceBound;
    private View rootView;
    private MusicListAdapter adapter;
    private TextView tvMusicCount;

    private ServiceConnection serviceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            MusicPlayerService.LocalBinder binder = (MusicPlayerService.LocalBinder) service;
            musicPlayerService = binder.getService();
            isServiceBound = true;

            // 如果视图已经创建，设置RecyclerView
            if (rootView != null) {
                setupRecyclerView();
            }

            musicPlayerService.setOnPlayStateChangedListener(isPlaying -> {
                if (adapter != null) {
                    // 播放状态改变时刷新整个列表
                    adapter.notifyDataSetChanged();
                }
            });

            musicPlayerService.setOnMusicPositionChangedListener(position -> {
                if (adapter != null) {
                    // 只更新当前播放的项
                    adapter.updatePlayingSongColor(position);
                }
            });

            musicPlayerService.setOnMusicListChangedListener(() -> {
                if (tvMusicCount != null) {
                    updateMusicCount();
                }
            });

            // 首次更新歌曲数量
            if (tvMusicCount != null) {
                updateMusicCount();
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            isServiceBound = false;
        }
    };

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        BottomSheetDialog dialog = (BottomSheetDialog) super.onCreateDialog(savedInstanceState);
        // 绑定服务
        Intent intent = new Intent(getContext(), MusicPlayerService.class);
        getContext().bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE);
        return dialog;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // 保存根视图引用
        rootView = inflater.inflate(R.layout.fragment_musiclist, container, false);
        tvMusicCount = rootView.findViewById(R.id.tv_music_count);
        return rootView;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (isServiceBound && musicPlayerService != null) {
            setupRecyclerView();
        }
    }

    private void setupRecyclerView() {
        if (isServiceBound && musicPlayerService != null && rootView != null) {
            List<MusicInfo> musicList = musicPlayerService.getMusicList();
            RecyclerView recyclerView = rootView.findViewById(R.id.rv_music_list);
            recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
            adapter = new MusicListAdapter(getContext(), musicList, musicPlayerService);
            recyclerView.setAdapter(adapter);

            adapter.setOnItemClickListener(position -> {
                int currentPlayingPos = musicPlayerService.getCurrentPosition();
                musicPlayerService.removeMusic(position);
                adapter.notifyItemRemoved(position);
                updateMusicCount();
                if (position == currentPlayingPos) {
                    if (musicPlayerService.getMusicList().size() > 0) {
                        int nextPos = position >= musicPlayerService.getMusicList().size()
                                ? position - 1 : position;
                        musicPlayerService.playMusic(nextPos);
                    } else {
                        dismiss();
                    }
                } else if (position < currentPlayingPos) {
                    musicPlayerService.setCurrentPosition(currentPlayingPos - 1);
                }
            });

            adapter.setOnSongClickListener(position -> {
                if (musicPlayerService != null) {
                    int currentPlayingPos = musicPlayerService.getCurrentPosition();
                    if (position != currentPlayingPos) {
                        musicPlayerService.playMusic(position);
                        // 检查当前活动是否为PlayMusicActivity
                        if (getActivity() instanceof PlayMusicActivity) {
                            ((PlayMusicActivity) getActivity()).updateUIAfterSongChange(position);
                        }
                    }
                }
            });
        }
    }

    private void updateMusicCount() {
        if (musicPlayerService != null) {
            int musicCount = musicPlayerService.getMusicList().size();
            tvMusicCount.setText(String.valueOf(musicCount));
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (isServiceBound) {
            getContext().unbindService(serviceConnection);
            isServiceBound = false;
        }
        rootView = null;
    }
}