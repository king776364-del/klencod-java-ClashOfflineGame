package com.example.clashofflinegame;

import android.content.Context;
import android.media.AudioManager;
import android.media.SoundPool;

public class SoundManager {
    private SoundPool soundPool;
    private int clickSoundId;
    private int errorSoundId;
    private int rewardSoundId;

    public SoundManager(Context context) {
        soundPool = new SoundPool(5, AudioManager.STREAM_MUSIC, 0);
        // يجب إضافة ملفات الصوت في مجلد res/raw
        clickSoundId = soundPool.load(context, R.raw.click, 1);
        errorSoundId = soundPool.load(context, R.raw.error, 1);
        rewardSoundId = soundPool.load(context, R.raw.reward, 1);
    }

    public void playClick() { soundPool.play(clickSoundId, 1, 1, 1, 0, 1); }
    public void playError() { soundPool.play(errorSoundId, 1, 1, 1, 0, 1); }
    public void playReward() { soundPool.play(rewardSoundId, 1, 1, 1, 0, 1); }
}
