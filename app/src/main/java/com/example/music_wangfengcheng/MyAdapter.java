package com.example.music_wangfengcheng;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.ViewPager;

import java.util.ArrayList;
import java.util.List;

public class MyAdapter extends RecyclerView.Adapter<MyAdapter.MyViewHolder> {

    private Context context;
    private List<JsonParser.ModuleInfo> moduleList;
    private Style1Handler style1Handler;
    private Style2Handler style2Handler;
    private Style3Handler style3Handler;
    private Style4Handler style4Handler;

    public MyAdapter(Context context, List<JsonParser.ModuleInfo> moduleList) {
        this.context = context;
        this.moduleList = moduleList;
        style1Handler = new Style1Handler(context);
        style2Handler = new Style2Handler();
        style3Handler = new Style3Handler();
        style4Handler = new Style4Handler();
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layoutId = getLayoutIdByStyle(viewType);
        View view = LayoutInflater.from(context).inflate(layoutId, parent, false);
        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        JsonParser.ModuleInfo moduleInfo = moduleList.get(position);
        int style = moduleInfo.getStyle();
        switch (style) {
            case 1:
                style1Handler.handleStyle1(holder.itemView, moduleInfo.getMusicList());
                break;
            case 2:
                List<JsonParser.ModuleInfo> singleStyle2List = new ArrayList<>();
                singleStyle2List.add(moduleInfo);
                style2Handler.handleStyle2(context, holder.itemView, singleStyle2List);
                break;
            case 3:
                style3Handler.handleStyle3(context, holder.itemView, moduleInfo);
                break;
            case 4:
                style4Handler.handleStyle4(context, holder.itemView, moduleInfo);
                break;
            default:
                // 处理默认情况
                break;
        }
    }

    @Override
    public int getItemCount() {
        return moduleList.size();
    }

    @Override
    public int getItemViewType(int position) {
        return moduleList.get(position).getStyle();
    }

    private int getLayoutIdByStyle(int style) {
        switch (style) {
            case 1:
                return R.layout.item_1;
            case 2:
                return R.layout.item_2;
            case 3:
                return R.layout.item_3;
            case 4:
                return R.layout.item_4;
            default:
                return R.layout.item_song;
        }
    }

    public static class MyViewHolder extends RecyclerView.ViewHolder {
        ImageView songCover;
        TextView songTitle;
        TextView songArtist;
        ViewPager exclusiveSongsViewPager;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);

            songCover = itemView.findViewById(R.id.song_coverUrl);
            songTitle = itemView.findViewById(R.id.song_musicName);
            songArtist = itemView.findViewById(R.id.song_author);
            exclusiveSongsViewPager = itemView.findViewById(R.id.exclusive_songs_view_pager);
        }
    }

    public void updateStyle2DataList(List<JsonParser.ModuleInfo> newModuleList) {
        for (JsonParser.ModuleInfo moduleInfo : newModuleList) {
            if (moduleInfo.getStyle() == 2) {
                moduleList.add(moduleInfo);
            }
        }
        notifyDataSetChanged();
    }
}