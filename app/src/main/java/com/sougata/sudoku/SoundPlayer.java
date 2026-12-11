package com.sougata.sudoku;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;

import com.sougata.GlobalStore;

import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class SoundPlayer {
    private static final String SOUND_ERASE = "sounds/erase.mp3";
    private static final String SOUND_COMPLETE = "sounds/complete.mp3";
    private static final String SOUND_NOTE = "sounds/note.mp3";
    private static final String SOUND_CORRECT = "sounds/correct.mp3";
    private static final String SOUND_INVALID = "sounds/invalid.mp3";
    private static final String SOUND_NOTE_SWITCH = "sounds/note_switch.mp3";
    private static final String SOUND_CLICK = "sounds/click_button.mp3";

    private static final SoundPlayer instance = new SoundPlayer();

    private final SoundPool soundPool;
    private final Map<String, Integer> soundIds = new HashMap<>();
    private final Set<Integer> loadedSounds = new HashSet<>();
    private final GlobalStore globalStore = GlobalStore.getInstance();
    private boolean isInitialized = false;
    private int pendingSoundId = -1;

    private SoundPlayer() {
        AudioAttributes audioAttributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        soundPool = new SoundPool.Builder()
                .setMaxStreams(4)
                .setAudioAttributes(audioAttributes)
                .build();
        soundPool.setOnLoadCompleteListener((sp, sampleId, status) -> {
            if (status == 0) {
                loadedSounds.add(sampleId);
                if (pendingSoundId == sampleId) {
                    pendingSoundId = -1;
                    sp.play(sampleId, 1f, 1f, 1, 0, 1f);
                }
            }
        });
    }

    public static SoundPlayer getInstance() {
        return instance;
    }

    /**
     * Preloads all game sound effects asynchronously into the SoundPool.
     */
    public synchronized void preload(Context context) {
        if (isInitialized) {
            return;
        }
        isInitialized = true;
        Context appContext = context.getApplicationContext();
        String[] assetPaths = {
                SOUND_ERASE,
                SOUND_COMPLETE,
                SOUND_NOTE,
                SOUND_CORRECT,
                SOUND_INVALID,
                SOUND_NOTE_SWITCH,
                SOUND_CLICK
        };
        for (String path : assetPaths) {
            try (AssetFileDescriptor afd = appContext.getAssets().openFd(path)) {
                int soundId = soundPool.load(afd, 1);
                soundIds.put(path, soundId);
            } catch (IOException ignored) {
            }
        }
    }

    private void playSound(Context context, String assetPath) {
        if (!globalStore.getSound()) {
            return;
        }
        preload(context);
        Integer soundId = soundIds.get(assetPath);
        if (soundId == null) {
            return;
        }
        if (loadedSounds.contains(soundId)) {
            soundPool.play(soundId, 1f, 1f, 1, 0, 1f);
        } else {
            pendingSoundId = soundId;
        }
    }

    public void playErase(Context context) {
        playSound(context, SOUND_ERASE);
    }

    public void playGameComplete(Context context) {
        playSound(context, SOUND_COMPLETE);
    }

    public void playNotePlaced(Context context) {
        playSound(context, SOUND_NOTE);
    }

    public void playCorrect(Context context) {
        playSound(context, SOUND_CORRECT);
        if (globalStore.isVibrate()) {
            Vibrator vibrator;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                VibratorManager vibratorManager = (VibratorManager) context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
                vibrator = vibratorManager != null ? vibratorManager.getDefaultVibrator() : null;
            } else {
                vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
            }
            if (vibrator != null && vibrator.hasVibrator()) {
                vibrator.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE));
            }
        }
    }

    public void playInvalid(Context context) {
        playSound(context, SOUND_INVALID);
    }

    public void playNoteSwitch(Context context) {
        playSound(context, SOUND_NOTE_SWITCH);
    }

    public void playButtonClick(Context context) {
        playSound(context, SOUND_CLICK);
    }
}
