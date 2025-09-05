package com.example.music_wangfengcheng;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.music_wangfengcheng.playmusic.MusicPlayerService;
import com.example.music_wangfengcheng.playmusic.PlayMusicActivity;

import java.util.List;

public class Style3Handler {
    public void handleStyle3(Context context, View itemView, JsonParser.ModuleInfo moduleInfo) {
        List<JsonParser.MusicInfo> musicList = moduleInfo.getMusicList();
        if (!musicList.isEmpty()) {
            RecyclerView recyclerView = itemView.findViewById(R.id.exclusive_songs_recycler_view);
            recyclerView.setLayoutManager(new LinearLayoutManager(context));
            MusicAdapter adapter = new MusicAdapter(context, musicList);
            recyclerView.setAdapter(adapter);
        }
    }

    private static class MusicAdapter extends RecyclerView.Adapter<MusicAdapter.MusicViewHolder> {
        private Context context;
        private List<JsonParser.MusicInfo> musicList;

        public MusicAdapter(Context context, List<JsonParser.MusicInfo> musicList) {
            this.context = context;
            this.musicList = musicList;
        }

        @NonNull
        @Override
        public MusicViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(context).inflate(R.layout.item_song, parent, false);
            return new MusicViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull MusicViewHolder holder, int position) {
            JsonParser.MusicInfo musicInfo = musicList.get(position);

            TextView songTitle = holder.itemView.findViewById(R.id.song_musicName);
            if (songTitle != null) {
                songTitle.setText(musicInfo.getMusicName());
            }

            TextView songArtist = holder.itemView.findViewById(R.id.song_author);
            if (songArtist != null) {
                songArtist.setText(musicInfo.getAuthor());
            }

            ImageView songCover = holder.itemView.findViewById(R.id.song_coverUrl);
            if (songCover != null && musicInfo.getCoverUrl() != null) {
                String coverUrl = musicInfo.getCoverUrl();
                coverUrl= coverUrl.replace("http://", "https://");
                Glide.with(context).load(coverUrl).into(songCover);
            }

            holder.itemView.setOnClickListener(v -> {
                Intent serviceIntent = new Intent(context, MusicPlayerService.class);
                context.bindService(serviceIntent, new ServiceConnection() {
                    @Override
                    public void onServiceConnected(android.content.ComponentName name, android.os.IBinder service) {
                        MusicPlayerService.LocalBinder binder = (MusicPlayerService.LocalBinder) service;
                        MusicPlayerService musicPlayerService = binder.getService();
                        musicPlayerService.addMusicList(musicList);
                        context.unbindService(this);
                    }

                    @Override
                    public void onServiceDisconnected(android.content.ComponentName name) {
                    }
                }, Context.BIND_AUTO_CREATE);

                Intent intent = new Intent(context, PlayMusicActivity.class);
                intent.putExtra("musicList", (java.io.Serializable) musicList);
                intent.putExtra("currentPosition", position);
                context.startActivity(intent);
                ((Activity) context).overridePendingTransition(R.anim.slide_up_in, 0);
            });

            ImageView playButton = holder.itemView.findViewById(R.id.play_button);
            playButton.setOnClickListener(v -> {
                Intent serviceIntent = new Intent(context, MusicPlayerService.class);
                context.bindService(serviceIntent, new ServiceConnection() {
                    @Override
                    public void onServiceConnected(android.content.ComponentName name, android.os.IBinder service) {
                        MusicPlayerService.LocalBinder binder = (MusicPlayerService.LocalBinder) service;
                        MusicPlayerService musicPlayerService = binder.getService();
                        musicPlayerService.addMusic(musicInfo);
                        musicPlayerService.playMusic(musicPlayerService.getMusicList().size() - 1);
                        context.unbindService(this);
                    }

                    @Override
                    public void onServiceDisconnected(android.content.ComponentName name) {
                    }
                }, Context.BIND_AUTO_CREATE);

            });
        }

        @Override
        public int getItemCount() {
            return musicList.size();
        }

        public static class MusicViewHolder extends RecyclerView.ViewHolder {
            public MusicViewHolder(@NonNull View itemView) {
                super(itemView);
            }
        }
    }
}