package com.truongconghuy.catchfruit;

import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;

// Am thanh + nhac nen tu tong hop, khong can file mp3.
// Nhac nen duoc render san thanh MOT vong lap duy nhat roi phat lap,
// nen cac not khong bao gio chong len nhau nhu cach phat tung not rieng.
// Giai dieu ngu cung, not thua, am mem va nho de nghe chill:
// - Sanh: cham, thua, nhu nhac cho o menu.
// - Trong tran: nhanh hon mot chut nhung van nhe, khong don dap.
class SoundManager {
    static final int MUSIC_OFF = 0, MUSIC_MENU = 1, MUSIC_GAME = 2;
    private static final int RATE = 22050;

    private int musicMode = MUSIC_OFF;
    private AudioTrack musicTrack;

    // ---------- hieu ung ngan ----------
    void tone(int freq, int ms) { tone(freq, ms, 5200); }

    void tone(final int freq, final int ms, final int volume) {
        new Thread(new Runnable() {
            public void run() {
                try {
                    int n = RATE * ms / 1000;
                    short[] buf = new short[n];
                    for (int i = 0; i < n; i++) {
                        double env = Math.exp(-3.0 * i / n);
                        double v = Math.sin(2 * Math.PI * freq * i / RATE)
                                + 0.15 * Math.sin(4 * Math.PI * freq * i / RATE);
                        buf[i] = (short) (v * volume * 0.85 * env);
                    }
                    AudioTrack at = new AudioTrack(AudioManager.STREAM_MUSIC, RATE,
                            AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT,
                            n * 2, AudioTrack.MODE_STATIC);
                    at.write(buf, 0, n);
                    at.play();
                    Thread.sleep(ms + 40);
                    at.release();
                } catch (Exception ignored) {
                }
            }
        }).start();
    }

    // ---------- nhac nen ----------
    synchronized void startMusic(int mode) {
        if (musicMode == mode && musicTrack != null) return;
        stopMusicLocked();
        musicMode = mode;
        if (mode == MUSIC_OFF) return;
        try {
            short[] loop = renderLoop(mode);
            musicTrack = new AudioTrack(AudioManager.STREAM_MUSIC, RATE,
                    AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT,
                    loop.length * 2, AudioTrack.MODE_STATIC);
            musicTrack.write(loop, 0, loop.length);
            musicTrack.setLoopPoints(0, loop.length, -1);
            musicTrack.setVolume(0.55f);
            musicTrack.play();
        } catch (Exception e) {
            musicTrack = null;
            musicMode = MUSIC_OFF;
        }
    }

    synchronized void stopMusic() { stopMusicLocked(); musicMode = MUSIC_OFF; }

    private void stopMusicLocked() {
        if (musicTrack != null) {
            try { musicTrack.pause(); musicTrack.flush(); musicTrack.release(); }
            catch (Exception ignored) { }
            musicTrack = null;
        }
    }

    void setTempo(int ms) { /* nhac giu nhip chill co dinh, khong tang theo cap */ }
    int getMusicMode() { return musicMode; }

    // Tron cac not vao mot vong lap: moi not co duong bao mem (attack cham,
    // decay dai) va am luong thap, tong the khong bao gio vuot nguong on.
    private short[] renderLoop(int mode) {
        final double C3 = 130.8, F2 = 87.3, G2 = 98.0, A2 = 110.0;
        final double C4 = 261.6, D4 = 293.7, E4 = 329.6, G4 = 392.0, A4 = 440.0;
        final double C5 = 523.3, D5 = 587.3, E5 = 659.3, G5 = 784.0, A5 = 880.0;
        double step;
        double[] melody;
        double[] bassAt;   // moc thoi gian (theo step) cua not tram
        double[] bassNote;
        if (mode == MUSIC_MENU) {
            step = 0.58; // cham, thua
            melody = new double[]{E5, 0, G5, 0, A5, 0, G5, E5, D5, 0, E5, 0, C5, 0, 0, 0};
            bassAt = new double[]{0, 4, 8, 12};
            bassNote = new double[]{C3, A2, F2, G2};
        } else {
            step = 0.34; // nhanh hon sanh nhung van nhe
            melody = new double[]{C5, 0, E5, G5, 0, E5, A5, 0, G5, 0, E5, D5, 0, E5, 0, 0,
                                  C5, 0, E5, G5, 0, A5, G5, 0, E5, 0, D5, E5, 0, 0, 0, 0};
            bassAt = new double[]{0, 4, 8, 12, 16, 20, 24, 28};
            bassNote = new double[]{C3, A2, F2, G2, C3, A2, F2, G2};
        }
        int total = (int) (melody.length * step * RATE);
        float[] mix = new float[total];
        // dem hop am rat nho o duoi, fade hai dau de lap lien mach
        double[] pad = {C4, E4, G4};
        for (double f : pad) addNote(mix, f, 0, melody.length * step, 0.028, 1.6);
        for (int i = 0; i < melody.length; i++)
            if (melody[i] > 0) addNote(mix, melody[i], i * step, 1.15, 0.16, 0.035);
        for (int i = 0; i < bassAt.length; i++)
            addNote(mix, bassNote[i], bassAt[i] * step, step * 4, 0.11, 0.08);
        // chuan hoa nhe, giu am luong tong thap
        float peak = 0;
        for (float v : mix) peak = Math.max(peak, Math.abs(v));
        float gain = peak > 0 ? Math.min(1f, 0.42f / peak) : 1f;
        short[] out = new short[total];
        for (int i = 0; i < total; i++) out[i] = (short) (mix[i] * gain * 32767);
        return out;
    }

    private void addNote(float[] mix, double freq, double startSec, double durSec,
                         double amp, double attackSec) {
        int start = (int) (startSec * RATE);
        int len = (int) (durSec * RATE);
        for (int i = 0; i < len; i++) {
            int idx = start + i;
            if (idx >= mix.length) break;
            double t = i / (double) RATE;
            double attack = Math.min(1.0, t / attackSec);
            double decay = Math.exp(-2.4 * t / durSec);
            double tail = Math.min(1.0, (durSec - t) / 0.12); // tat mem o cuoi not
            double env = attack * decay * Math.max(0, tail);
            double v = Math.sin(2 * Math.PI * freq * t)
                    + 0.12 * Math.sin(4 * Math.PI * freq * t);
            mix[idx] += (float) (v * amp * env);
        }
    }
}
