package com.example.music_wangfengcheng;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;
import com.bumptech.glide.Glide;
import com.example.music_wangfengcheng.playmusic.MusicPlayerService;
import com.example.music_wangfengcheng.playmusic.PlayMusicActivity;

import java.util.ArrayList;
import java.util.List;

public class Style2Handler {

    public void handleStyle2(Context context, View itemView, List<JsonParser.ModuleInfo> style2DataList) {

        ViewPager exclusiveSongsViewPager = itemView.findViewById(R.id.exclusive_songs_view_pager);
        exclusiveSongsViewPager.setPageMargin(20);

        exclusiveSongsViewPager.setPageTransformer(false, new ViewPager.PageTransformer() {
            @Override
            public void transformPage(@NonNull View page, float position) {
                float scaleFactor = Math.max(0.85f, 1 - Math.abs(position));

                page.setScaleX(scaleFactor);
                page.setScaleY(scaleFactor);
            }
        });

        List<JsonParser.MusicInfo> musicList = new ArrayList<>();
        for (JsonParser.ModuleInfo moduleInfo : style2DataList) {
            musicList.addAll(moduleInfo.getMusicList());
        }

        SongPagerAdapter adapter = new SongPagerAdapter(context, musicList);
        exclusiveSongsViewPager.setAdapter(adapter);
    }

    // 自定义适配器类
    private static class SongPagerAdapter extends PagerAdapter {
        private Context context;
        private List<JsonParser.MusicInfo> musicList;

        public SongPagerAdapter(Context context, List<JsonParser.MusicInfo> musicList) {
            this.context = context;
            this.musicList = musicList;
        }

        @Override
        public int getCount() {
            return musicList.size();
        }

        @Override
        public boolean isViewFromObject(View view, Object object) {
            return view == object;
        }

        @Override
        public Object instantiateItem(ViewGroup container, int position) {
            View view = View.inflate(context, R.layout.item_song, null);
            JsonParser.MusicInfo musicInfo = musicList.get(position);
            ImageView songCover = view.findViewById(R.id.song_coverUrl);
            TextView songTitle = view.findViewById(R.id.song_musicName);
            TextView songArtist = view.findViewById(R.id.song_author);
            ImageView playButton = view.findViewById(R.id.play_button);

            String coverUrl = musicInfo.getCoverUrl();
            coverUrl = coverUrl.replace("http://", "https://");
            Glide.with(context).load(coverUrl).into(songCover);
            songTitle.setText(musicInfo.getMusicName());
            songArtist.setText(musicInfo.getAuthor());

            view.setOnClickListener(v -> {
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

            container.addView(view);
            return view;
        }

        @Override
        public void destroyItem(ViewGroup container, int position, Object object) {
            container.removeView((View) object);
        }
    }
}