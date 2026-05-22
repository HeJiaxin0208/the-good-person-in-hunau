package com.gamecode.common;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 游戏音频管理器
 * 负责管理所有BGM和音效的播放
 */
public class bgm {
    private static bgm instance;

    // 音频通道
    private Clip bgmClip;           // BGM通道
    private Clip effectClip;        // 音效通道
    private Clip currentBgm;        // 当前播放的BGM

    // 音频缓存
    private Map<String, Clip> audioCache = new HashMap<>();

    // 音频文件路径常量 - 修改为.wav格式
    public static final String START_GAME_BGM = "D:\\我的\\课设代码-终极不改版\\课设代码\\src\\com\\gamecode\\main\\BGM及音效\\开始游戏.wav";
    public static final String MAIN_MENU_BGM = "D:\\我的\\课设代码-终极不改版\\课设代码\\src\\com\\gamecode\\main\\BGM及音效\\关卡外.wav";
    public static final String LEVEL1_BGM = "D:\\我的\\课设代码-终极不改版\\课设代码\\src\\com\\gamecode\\main\\BGM及音效\\第一关.wav";
    public static final String LEVEL2_BGM = "D:\\我的\\课设代码-终极不改版\\课设代码\\src\\com\\gamecode\\main\\BGM及音效\\第二关.wav";
    public static final String LEVEL2_ELIMINATION_SOUND = "D:\\我的\\课设代码-终极不改版\\课设代码\\src\\com\\gamecode\\main\\BGM及音效\\第二关音效.wav";
    public static final String LEVEL3_BGM = "D:\\我的\\课设代码-终极不改版\\课设代码\\src\\com\\gamecode\\main\\BGM及音效\\第三关.wav";
    public static final String LEVEL3_ERROR = "D:\\我的\\课设代码-终极不改版\\课设代码\\src\\com\\gamecode\\main\\BGM及音效\\第三关点错.wav";
    public static final String VICTORY_SOUND = "D:\\我的\\课设代码-终极不改版\\课设代码\\src\\com\\gamecode\\main\\BGM及音效\\每关胜利.wav";
    public static final String DEFEAT_SOUND = "D:\\我的\\课设代码-终极不改版\\课设代码\\src\\com\\gamecode\\main\\BGM及音效\\每关失败.wav";
    public static final String CERTIFICATE_SOUND = "D:\\我的\\课设代码-终极不改版\\课设代码\\src\\com\\gamecode\\main\\BGM及音效\\获得奖状.wav";

    private bgm() {
        // 私有构造函数，实现单例模式
    }

    public static bgm getInstance() {
        if (instance == null) {
            instance = new bgm();
        }
        return instance;
    }

    /**
     * 加载音频文件
     */
    private Clip loadAudio(String filePath) {
        if (audioCache.containsKey(filePath)) {
            return audioCache.get(filePath);
        }

        try {
            File audioFile = new File(filePath);
            if (!audioFile.exists()) {
                System.err.println("音频文件不存在: " + filePath);
                return null;
            }

            AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(audioFile);
            Clip clip = AudioSystem.getClip();
            clip.open(audioInputStream);

            audioCache.put(filePath, clip);
            return clip;
        } catch (UnsupportedAudioFileException e) {
            System.err.println("不支持的音频格式: " + filePath);
            System.err.println("建议使用WAV格式的音频文件");
            return null;
        } catch (IOException | LineUnavailableException e) {
            System.err.println("加载音频文件失败: " + filePath);
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 播放BGM（循环播放）
     */
    public void playBGM(String filePath) {
        stopBGM(); // 停止当前BGM

        currentBgm = loadAudio(filePath);
        if (currentBgm != null) {
            currentBgm.setFramePosition(0);
            currentBgm.loop(Clip.LOOP_CONTINUOUSLY);
            System.out.println("开始播放BGM: " + filePath);
        }
    }

    /**
     * 播放音效（单次播放）
     */
    public void playEffect(String filePath) {
        Clip effectClip = loadAudio(filePath);
        if (effectClip != null) {
            effectClip.setFramePosition(0);
            effectClip.start();
            System.out.println("播放音效: " + filePath);
        }
    }

    /**
     * 播放开始游戏音效序列
     * 先播放开始音效，然后自动播放主菜单BGM
     */
    public void playStartGameSequence() {
        // 先播放开始游戏音效
        Clip startClip = loadAudio(START_GAME_BGM);
        if (startClip != null) {
            startClip.setFramePosition(0);
            startClip.start();

            // 添加监听器，音效播放完后自动播放主菜单BGM
            startClip.addLineListener(new LineListener() {
                @Override
                public void update(LineEvent event) {
                    if (event.getType() == LineEvent.Type.STOP) {
                        // 开始游戏音效播放完毕，播放主菜单BGM
                        playBGM(MAIN_MENU_BGM);
                        startClip.removeLineListener(this);
                    }
                }
            });

            System.out.println("开始播放游戏启动音效序列");
        } else {
            // 如果开始音效加载失败，直接播放主菜单BGM
            playBGM(MAIN_MENU_BGM);
        }
    }

    /**
     * 停止当前BGM
     */
    public void stopBGM() {
        if (currentBgm != null && currentBgm.isRunning()) {
            currentBgm.stop();
            currentBgm.setFramePosition(0);
        }
    }

    /**
     * 暂停BGM
     */
    public void pauseBGM() {
        if (currentBgm != null && currentBgm.isRunning()) {
            currentBgm.stop();
        }
    }

    /**
     * 继续播放BGM
     */
    public void resumeBGM() {
        if (currentBgm != null && !currentBgm.isRunning()) {
            currentBgm.start();
        }
    }

    /**
     * 设置BGM音量
     */
    public void setBGMVolume(float volume) {
        if (currentBgm != null) {
            try {
                FloatControl volumeControl = (FloatControl) currentBgm.getControl(FloatControl.Type.MASTER_GAIN);
                float dB = (float) (Math.log(volume) / Math.log(10.0) * 20.0);
                volumeControl.setValue(dB);
            } catch (Exception e) {
                System.err.println("设置音量失败: " + e.getMessage());
            }
        }
    }

    /**
     * 播放关卡BGM
     */
    public void playLevelBGM(int level) {
        String bgmPath;
        switch (level) {
            case 0: // 第一关
                bgmPath = LEVEL1_BGM;
                break;
            case 1: // 第二关
                bgmPath = LEVEL2_BGM;
                break;
            case 2: // 第三关
                bgmPath = LEVEL3_BGM;
                break;
            default:
                return;
        }
        playBGM(bgmPath);
    }

    /**
     * 播放第二关消除音效
     */
    public void playLevel2Elimination() {
        playEffect(LEVEL2_ELIMINATION_SOUND);
    }

    /**
     * 播放第三关错误音效
     */
    public void playLevel3Error() {
        playEffect(LEVEL3_ERROR);
    }

    /**
     * 播放胜利音效
     */
    public void playVictory() {
        stopBGM(); // 停止关卡BGM
        playEffect(VICTORY_SOUND);
    }

    /**
     * 播放失败音效
     */
    public void playDefeat() {
        stopBGM(); // 停止关卡BGM
        playEffect(DEFEAT_SOUND);
    }

    /**
     * 播放获得奖状音效
     */
    public void playCertificate() {
        playEffect(CERTIFICATE_SOUND);
    }

    /**
     * 释放所有音频资源
     */
    public void dispose() {
        stopBGM();
        for (Clip clip : audioCache.values()) {
            if (clip != null) {
                clip.close();
            }
        }
        audioCache.clear();
    }
}