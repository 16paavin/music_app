package com.example.music_wangfengcheng;

import java.util.List;

public class ModuleInfo {
    private int moduleConfigId;
    private String moduleName;
    private int style;
    private List<MusicInfo> musicInfoList;

    public ModuleInfo(int moduleConfigId, String moduleName, int style, List<MusicInfo> musicInfoList) {
        this.moduleConfigId = moduleConfigId;
        this.moduleName = moduleName;
        this.style = style;
        this.musicInfoList = musicInfoList;
    }

    // Getter方法
    public int getModuleConfigId() { return moduleConfigId; }
    public String getModuleName() { return moduleName; }
    public int getStyle() { return style; }
    public List<MusicInfo> getMusicInfoList() { return musicInfoList; }
}