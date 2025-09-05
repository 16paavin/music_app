package com.example.music_wangfengcheng.musiclist;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.music_wangfengcheng.JsonParser.MusicInfo;
import com.example.music_wangfengcheng.R;
import com.example.music_wangfengcheng.playbackbar.PlayBackBarFragment;
import com.example.music_wangfengcheng.playmusic.MusicPlayerService;
import com.example.music_wangfengcheng.playmusic.PlayMusicListeners;

import java.util.List;

public class MusicListAdapter extends RecyclerView.Adapter<MusicListAdapter.MusicViewHolder> {

    private Context context;
    private List<MusicInfo> musicList;
    private MusicPlayerService musicPlayerService;
    private OnItemClickListener onItemClickListener;
    private OnSongClickListener onSongClickListener;

    public MusicListAdapter(Context context, List<MusicInfo> musicList, MusicPlayerService musicPlayerService) {
        this.context = context;
        this.musicList = musicList;
        this.musicPlayerService = musicPlayerService;
    }

    public interface OnItemClickListener {
        void onItemCloseClick(int position);
    }

    public interface OnSongClickListener {
        void onSongClick(int position); // 新增点击事件接口
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.onItemClickListener = listener;
    }

    public void setOnSongClickListener(OnSongClickListener listener) {
        this.onSongClickListener = listener; // 设置歌曲点击事件监听器
    }

    @NonNull
    @Override
    public MusicViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_music_list, parent, false);
        return new MusicViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MusicViewHolder holder, int position) {
        MusicInfo musicInfo = musicList.get(position);
        holder.songName.setText(musicInfo.getMusicName());
        holder.songAuthor.setText(musicInfo.getAuthor());

        // 根据是否正在播放设置文字颜色
        if (musicPlayerService != null &&
                musicPlayerService.getCurrentMusicInfo() != null &&
                musicPlayerService.getCurrentMusicInfo().equals(musicInfo)) {
            holder.songName.setTextColor(context.getResources().getColor(R.color.blue));
            holder.songAuthor.setTextColor(context.getResources().getColor(R.color.blue));
        } else {
            holder.songName.setTextColor(context.getResources().getColor(R.color.black));
            holder.songAuthor.setTextColor(context.getResources().getColor(R.color.gray));
        }

        // 设置关闭按钮点击事件
        holder.ivClose.setOnClickListener(v -> {
            if (onItemClickListener != null) {
                onItemClickListener.onItemCloseClick(position);
            }
        });

        // 设置歌曲项点击事件
        holder.itemView.setOnClickListener(v -> {
            if (onSongClickListener != null) {
                onSongClickListener.onSongClick(position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return musicList.size();
    }

    public void updatePlayingSongColor(int position) {
        notifyItemChanged(position);
    }

    public static class MusicViewHolder extends RecyclerView.ViewHolder {
        TextView songName;
        TextView songAuthor;
        ImageView ivClose;

        public MusicViewHolder(@NonNull View itemView) {
            super(itemView);
            songName = itemView.findViewById(R.id.song_musicName);
            songAuthor = itemView.findViewById(R.id.song_author);
            ivClose = itemView.findViewById(R.id.iv_close);
        }
    }
}