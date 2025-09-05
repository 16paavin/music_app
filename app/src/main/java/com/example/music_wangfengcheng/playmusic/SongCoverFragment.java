package com.example.music_wangfengcheng.playmusic;

import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.palette.graphics.Palette;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.target.Target;
import com.bumptech.glide.request.transition.Transition;
import com.example.music_wangfengcheng.R;

public class SongCoverFragment extends Fragment {
    private static final String ARG_COVER_URL = "cover_url";
    private String coverUrl;
    private OnColorPaletteListener onColorPaletteListener;

    public interface OnColorPaletteListener {
        void onColorPaletteGenerated(int color);
    }

    public static SongCoverFragment newInstance(String coverUrl) {
        SongCoverFragment fragment = new SongCoverFragment();
        Bundle args = new Bundle();
        args.putString(ARG_COVER_URL, coverUrl);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            coverUrl = getArguments().getString(ARG_COVER_URL);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.song_cover, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        MyView myView = view.findViewById(R.id.my_view);
        if (coverUrl != null) {
            String coverUrl_2 = coverUrl.replace("http://", "https://");
            Log.d("SongCoverFragment", "Loading cover: " + coverUrl);

            Glide.with(this)
                    .asBitmap()
                    .load(coverUrl_2)
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .error(R.drawable.recordbackground)
                    .listener(new RequestListener<Bitmap>() {
                        @Override
                        public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Bitmap> target, boolean isFirstResource) {
                            Log.e("SongCoverFragment", "Glide load failed: " + e.getMessage());
                            return false;
                        }

                        @Override
                        public boolean onResourceReady(Bitmap resource, Object model, Target<Bitmap> target, DataSource dataSource, boolean isFirstResource) {
                            Log.d("SongCoverFragment", "Glide load success");
                            return false;
                        }
                    })
                    .into(new CustomTarget<Bitmap>() {
                        @Override
                        public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                            myView.setBitmap(resource);
                            generatePaletteAsync(resource);
                        }

                        @Override
                        public void onLoadCleared(@Nullable Drawable placeholder) {

                        }
                    });
        }
    }

    private void generatePaletteAsync(Bitmap bitmap) {
        Palette.from(bitmap).generate(new Palette.PaletteAsyncListener() {
            @Override
            public void onGenerated(@Nullable Palette palette) {
                if (palette != null) {
                    Palette.Swatch vibrant = palette.getVibrantSwatch();
                    int color = getResources().getColor(R.color.darker_gray);
                    if (vibrant != null) {
                        color = vibrant.getRgb();
                    }
                    if (onColorPaletteListener != null) {
                        onColorPaletteListener.onColorPaletteGenerated(color);
                    }
                }
            }
        });
    }

    public void setOnColorPaletteListener(OnColorPaletteListener listener) {
        this.onColorPaletteListener = listener;
    }

    public void updateCoverUrl(String newCoverUrl) {
        this.coverUrl = newCoverUrl;
        if (getView() != null) {
            MyView myView = getView().findViewById(R.id.my_view);
            if (coverUrl != null) {
                String coverUrl_2 = coverUrl.replace("http://", "https://");
                Log.d("SongCoverFragment", "Loading cover: " + coverUrl);

                Glide.with(this)
                        .asBitmap()
                        .load(coverUrl_2)
                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                        .error(R.drawable.recordbackground)
                        .listener(new RequestListener<Bitmap>() {
                            @Override
                            public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Bitmap> target, boolean isFirstResource) {
                                Log.e("SongCoverFragment", "Glide load failed: " + e.getMessage());
                                return false;
                            }

                            @Override
                            public boolean onResourceReady(Bitmap resource, Object model, Target<Bitmap> target, DataSource dataSource, boolean isFirstResource) {
                                Log.d("SongCoverFragment", "Glide load success");
                                return false;
                            }
                        })
                        .into(new CustomTarget<Bitmap>() {
                            @Override
                            public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                                myView.setBitmap(resource);
                                generatePaletteAsync(resource);
                            }

                            @Override
                            public void onLoadCleared(@Nullable Drawable placeholder) {

                            }
                        });
            }
        }
    }
}