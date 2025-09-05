package com.example.music_wangfengcheng;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;
import com.bumptech.glide.Glide;
import com.google.android.material.tabs.TabLayout;

import java.util.List;

import com.example.music_wangfengcheng.playmusic.MusicPlayerService;
import com.example.music_wangfengcheng.playmusic.PlayMusicActivity;

public class Style1Handler {
    private Context context;
    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable autoScrollRunnable;
    private static final int AUTO_SCROLL_DELAY = 3000;

    public Style1Handler(Context context) {
        this.context = context;
    }

    public void handleStyle1(View itemView, List<JsonParser.MusicInfo> musicList) {
        ViewPager bannerViewPager = itemView.findViewById(R.id.banner_view_pager);
        TabLayout indicatorTabLayout = itemView.findViewById(R.id.indicator_tab_layout);
        bannerViewPager.setAdapter(new SongPagerAdapter(context, musicList));

        // 将 TabLayout 和 ViewPager 关联起来
        indicatorTabLayout.setupWithViewPager(bannerViewPager, true);

        bannerViewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {}

            @Override
            public void onPageSelected(int position) {}

            @Override
            public void onPageScrollStateChanged(int state) {
                if (state == ViewPager.SCROLL_STATE_DRAGGING) {
                    handler.removeCallbacks(autoScrollRunnable);
                } else if (state == ViewPager.SCROLL_STATE_IDLE) {
                    startAutoScroll(bannerViewPager, musicList.size());
                }
            }
        });

        startAutoScroll(bannerViewPager, musicList.size());
    }

    private void startAutoScroll(ViewPager viewPager, int count) {
        if (autoScrollRunnable != null) {
            handler.removeCallbacks(autoScrollRunnable);
        }
        autoScrollRunnable = new Runnable() {
            @Override
            public void run() {
                int currentItem = viewPager.getCurrentItem();
                int nextItem = (currentItem + 1) % count;
                viewPager.setCurrentItem(nextItem, true);
                handler.postDelayed(this, AUTO_SCROLL_DELAY);
            }
        };
        handler.postDelayed(autoScrollRunnable, AUTO_SCROLL_DELAY);
    }

    public static class SongPagerAdapter extends PagerAdapter {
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
        public boolean isViewFromObject(@NonNull View view, @NonNull Object object) {
            return view == object;
        }

        @NonNull
        @Override
        public Object instantiateItem(@NonNull ViewGroup container, int position) {
            View itemView = LayoutInflater.from(context).inflate(R.layout.item_song, container, false);
            JsonParser.MusicInfo musicInfo = musicList.get(position);

            ImageView songCover = itemView.findViewById(R.id.song_coverUrl);
            TextView songTitle = itemView.findViewById(R.id.song_musicName);
            TextView songArtist = itemView.findViewById(R.id.song_author);

            String coverUrl = musicInfo.getCoverUrl();
            coverUrl = coverUrl.replace("http://", "https://");
            Glide.with(context).load(coverUrl).into(songCover);
            songTitle.setText(musicInfo.getMusicName());
            songArtist.setText(musicInfo.getAuthor());

            itemView.setOnClickListener(v -> {
                // 点击 item，将本模块的所有 musicInfo 加载进入歌曲列表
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

            ImageView playButton = itemView.findViewById(R.id.play_button);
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

            container.addView(itemView);
            return itemView;
        }

        @Override
        public void destroyItem(@NonNull ViewGroup container, int position, @NonNull Object object) {
            container.removeView((View) object);
        }
    }
}