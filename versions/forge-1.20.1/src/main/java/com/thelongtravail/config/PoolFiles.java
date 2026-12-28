package com.thelongtravail.config;

// 每份候选池按主题分节，初始化标记与候选保存在同一份文件。
public final class PoolFiles {
    public static final String EXPLORATION = "pools/exploration.toml";
    public static final String REWARDS = "pools/rewards.toml";
    public static final String EFFECTS = "pools/effects.toml";

    private PoolFiles() {}
}
