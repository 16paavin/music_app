package com.example.music_wangfengcheng;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import com.bumptech.glide.Glide;
import com.example.music_wangfengcheng.playmusic.MusicPlayerService;
import com.example.music_wangfengcheng.playmusic.PlayMusicActivity;

import java.util.List;

public class Style4Handler {
    private static final int ITEM_MARGIN = 16; // 定义间距大小，单位为像素

    public void handleStyle4(Context context, View itemView, JsonParser.ModuleInfo moduleInfo) {
        List<JsonParser.MusicInfo> musicList = moduleInfo.getMusicList();
        if (!musicList.isEmpty()) {
            LinearLayout songContainer = itemView.findViewById(R.id.song_container);
            songContainer.removeAllViews();

            for (int i = 0; i < musicList.size(); i += 2) {
                LinearLayout rowLayout = new LinearLayout(context);
                rowLayout.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                ));
                rowLayout.setOrientation(LinearLayout.HORIZONTAL);

                // 添加第一首歌曲
                JsonParser.MusicInfo musicInfo1 = musicList.get(i);
                View songView1 = LayoutInflater.from(context).inflate(R.layout.item_song, rowLayout, false);
                setupSongView(context, songView1, musicList, i); // 传递 musicList 和位置
                LinearLayout.LayoutParams params1 = new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );
                params1.setMargins(ITEM_MARGIN, ITEM_MARGIN, ITEM_MARGIN / 2, ITEM_MARGIN);
                rowLayout.addView(songView1, params1);

                // 如果还有第二首歌曲，则添加
                if (i + 1 < musicList.size()) {
                    JsonParser.MusicInfo musicInfo2 = musicList.get(i + 1);
                    View songView2 = LayoutInflater.from(context).inflate(R.layout.item_song, rowLayout, false);
                    setupSongView(context, songView2, musicList, i + 1); // 传递 musicList 和位置
                    LinearLayout.LayoutParams params2 = new LinearLayout.LayoutParams(
                            0,
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            1
                    );
                    params2.setMargins(ITEM_MARGIN / 2, ITEM_MARGIN, ITEM_MARGIN, ITEM_MARGIN);
                    rowLayout.addView(songView2, params2);
                }

                songContainer.addView(rowLayout);
            }
        }
    }

    private void setupSongView(Context context, View songView, List<JsonParser.MusicInfo> musicList, int position) {
        TextView songTitle = songView.findViewById(R.id.song_musicName);
        if (songTitle != null) {
            songTitle.setText(musicList.get(position).getMusicName());
        }

        TextView songArtist = songView.findViewById(R.id.song_author);
        if (songArtist != null) {
            songArtist.setText(musicList.get(position).getAuthor());
        }

        ImageView songCover = songView.findViewById(R.id.song_coverUrl);
        if (songCover != null && musicList.get(position).getCoverUrl() != null) {
            String coverUrl = musicList.get(position).getCoverUrl();
            coverUrl = coverUrl.replace("http://", "https://");
            Glide.with(context).load(coverUrl).into(songCover);
        }

        // 为 songView 添加点击事件监听器
        songView.setOnClickListener(v -> {
            // 点击 item，将本模块的所有 musicInfo 加载进入歌曲列表
            Intent serviceIntent = new Intent(context, MusicPlayerService.class);
            context.bindService(serviceIntent, new ServiceConnection() {
                @Override
                public void onServiceConnected(ComponentName name, IBinder service) {
                    MusicPlayerService.LocalBinder binder = (MusicPlayerService.LocalBinder) service;
                    MusicPlayerService musicPlayerService = binder.getService();

                    // 保存当前列表大小，用于计算新的播放位置
                    int currentSize = 0;
                    if (musicPlayerService.getMusicList() != null) {
                        currentSize = musicPlayerService.getMusicList().size();
                    }

                    // 添加新的音乐列表
                    musicPlayerService.addMusicList(musicList);

                    // 计算点击的歌曲在新列表中的位置
                    int newPosition = currentSize + position;

                    // 播放点击的歌曲
                    if (musicPlayerService.getMusicList() != null &&
                            newPosition < musicPlayerService.getMusicList().size()) {
                        musicPlayerService.playMusic(newPosition);
                    }

                    context.unbindService(this);
                }

                @Override
                public void onServiceDisconnected(ComponentName name) {
                }
            }, Context.BIND_AUTO_CREATE);

            // 启动播放界面
            Intent intent = new Intent(context, PlayMusicActivity.class);
            intent.putExtra("musicList", (java.io.Serializable) musicList);
            intent.putExtra("currentPosition", position);
            context.startActivity(intent);
            ((Activity) context).overridePendingTransition(R.anim.slide_up_in, 0);
        });

        // 为 play_button 添加点击事件监听器
        ImageView playButton = songView.findViewById(R.id.play_button);
        playButton.setOnClickListener(v -> {
            Intent serviceIntent = new Intent(context, MusicPlayerService.class);
            context.bindService(serviceIntent, new ServiceConnection() {
                @Override
                public void onServiceConnected(ComponentName name, IBinder service) {
                    MusicPlayerService.LocalBinder binder = (MusicPlayerService.LocalBinder) service;
                    MusicPlayerService musicPlayerService = binder.getService();

                    // 添加单个音乐
                    musicPlayerService.addMusic(musicList.get(position));

                    // 播放添加的音乐
                    if (musicPlayerService.getMusicList() != null) {
                        musicPlayerService.playMusic(musicPlayerService.getMusicList().size() - 1);
                    }

                    context.unbindService(this);
                }

                @Override
                public void onServiceDisconnected(ComponentName name) {
                }
            }, Context.BIND_AUTO_CREATE);

        });
    }
}