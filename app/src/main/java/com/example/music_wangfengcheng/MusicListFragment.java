package com.example.music_wangfengcheng;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.AsyncTask;
import android.os.IBinder;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import com.example.music_wangfengcheng.playbackbar.PlayBackBarFragment;
import com.example.music_wangfengcheng.playmusic.MusicPlayerService;
import com.example.music_wangfengcheng.JsonParser.MusicInfo;
import com.example.music_wangfengcheng.JsonParser.ModuleInfo;

public class MusicListFragment extends Fragment {

    private static final String TAG = "MusicListFragment";
    private RecyclerView recyclerView;
    private MyAdapter adapter;
    private SwipeRefreshLayout swipeRefreshLayout;
    private int currentPage = 1;
    private List<ModuleInfo> allModuleList = new ArrayList<>();
    private boolean isLoading = false;
    private boolean hasRequestedBothPages = false;
    private MusicPlayerService musicPlayerService;
    private boolean isServiceBound = false;
    private boolean isDataLoaded = false;
    private boolean isFirstLoad = true;

    private ServiceConnection serviceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            Log.d(TAG, "Service connected successfully");
            MusicPlayerService.LocalBinder binder = (MusicPlayerService.LocalBinder) service;
            musicPlayerService = binder.getService();
            isServiceBound = true;

            if (isFirstLoad && isDataLoaded && allModuleList.size() > 0) {
                playRandomModule();
                isFirstLoad = false;
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            Log.d(TAG, "Service disconnected");
            isServiceBound = false;
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView called");
        View view = inflater.inflate(R.layout.fragment_music_list, container, false);

        recyclerView = view.findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));

        swipeRefreshLayout = view.findViewById(R.id.swipe_refresh_layout);
        swipeRefreshLayout.setOnRefreshListener(this::refreshData);

        fetchMusicData(currentPage);

        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                int visibleItemCount = layoutManager.getChildCount();
                int totalItemCount = layoutManager.getItemCount();
                int firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition();

                if (!isLoading && (visibleItemCount + firstVisibleItemPosition) >= totalItemCount
                        && firstVisibleItemPosition >= 0 &&!hasRequestedBothPages) {
                    loadMoreData();
                }
            }
        });

        addPlayBackBarFragment(view);

        // 绑定服务
        Intent serviceIntent = new Intent(getActivity(), MusicPlayerService.class);
        getActivity().bindService(serviceIntent, serviceConnection, Context.BIND_AUTO_CREATE);
        Log.d(TAG, "Service binding initiated");

        return view;
    }

    @Override
    public void onDestroyView() {
        Log.d(TAG, "onDestroyView called");
        // 解绑服务
        if (isServiceBound) {
            getActivity().unbindService(serviceConnection);
            isServiceBound = false;
            Log.d(TAG, "Service unbound");
        }
        super.onDestroyView();
    }

    private void addPlayBackBarFragment(View view) {
        Log.d(TAG, "Adding PlayBackBarFragment");
        View playbackBarContainer = view.findViewById(R.id.fragment_playbackbar);
        if (playbackBarContainer != null) {
            PlayBackBarFragment playBackBarFragment = new PlayBackBarFragment();
            FragmentManager fragmentManager = getChildFragmentManager();
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            fragmentTransaction.add(R.id.fragment_playbackbar, playBackBarFragment);
            fragmentTransaction.commit();
            Log.d(TAG, "PlayBackBarFragment added successfully");
        } else {
            Log.e(TAG, "Playback bar container not found");
        }
    }

    private void refreshData() {
        Log.d(TAG, "Refreshing data, currentPage: " + currentPage);
        currentPage = currentPage == 1 ? 2 : 1;
        allModuleList.clear();
        hasRequestedBothPages = false;
        fetchMusicData(currentPage);
    }

    private void loadMoreData() {
        Log.d(TAG, "Loading more data, currentPage: " + currentPage);
        isLoading = true;
        currentPage = currentPage == 1 ? 2 : 1;
        fetchMusicData(currentPage);
        if (currentPage == 2) {
            hasRequestedBothPages = true;
        }
    }

    private void fetchMusicData(int current) {
        Log.d(TAG, "Fetching music data for page: " + current);
        new FetchModuleDataTask().execute(current);
    }

    private class FetchModuleDataTask extends AsyncTask<Integer, Void, List<ModuleInfo>> {

        @Override
        protected void onPreExecute() {
            Log.d(TAG, "FetchModuleDataTask started");
            swipeRefreshLayout.setRefreshing(true);
        }

        @Override
        protected List<ModuleInfo> doInBackground(Integer... integers) {
            int current = integers[0];
            Log.d(TAG, "Fetching module data from JSON, page: " + current);
            return JsonParser.fetchModuleData(current, 5);
        }

        @Override
        protected void onPostExecute(List<ModuleInfo> moduleList) {
            Log.d(TAG, "FetchModuleDataTask completed");
            swipeRefreshLayout.setRefreshing(false);
            isLoading = false;

            if (moduleList != null && getActivity() != null) {
                Log.d(TAG, "Module data received, size: " + moduleList.size());
                allModuleList.addAll(moduleList);
                isDataLoaded = true; // 标记数据已加载

                if (adapter == null) {
                    Log.d(TAG, "Creating new adapter");
                    adapter = new MyAdapter(getActivity(), allModuleList);
                    recyclerView.setAdapter(adapter);
                } else {
                    Log.d(TAG, "Notifying adapter of data change");
                    adapter.notifyDataSetChanged();
                }

                // 只有首次加载且服务已绑定时才播放随机模块
                if (isFirstLoad && isServiceBound && allModuleList.size() > 0) {
                    playRandomModule();
                    isFirstLoad = false; // 标记首次加载已完成
                }
            } else {
                Log.e(TAG, "Module data is null or activity is null");
            }
        }
    }

    private void playRandomModule() {
        Log.d(TAG, "Playing random module, module list size: " + allModuleList.size());
        Random random = new Random();
        int randomIndex = random.nextInt(allModuleList.size());
        ModuleInfo randomModuleInfo = allModuleList.get(randomIndex);
        List<MusicInfo> musicInfoList = randomModuleInfo.getMusicList();

        Log.d(TAG, "Random module selected: " + randomModuleInfo.getStyle());
        if (musicInfoList != null && musicInfoList.size() > 0) {
            Log.d(TAG, "Music list size: " + musicInfoList.size());
            Log.d(TAG, "First music: " + musicInfoList.get(0).getMusicName());

            // 清空现有播放列表，只保留随机选择的模块
            if (musicPlayerService.getMusicList() != null) {
                musicPlayerService.clearMusicList();
            }

            musicPlayerService.addMusicList(musicInfoList);
            Log.d(TAG, "Music list added to service");

            musicPlayerService.playMusic(0);
            Log.d(TAG, "PlayMusic called with position 0");
        } else {
            Log.e(TAG, "Music list is null or empty");
        }
    }
}