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
    void tone(int freq, int ms) { tone(freq, ms, 4000); }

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
            musicTrack.setVolume(0.45f);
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

    // Ban nhac dai 35-40 giay: 4 doan hop am C - Am - F - G, moi doan
    // mot cau giai dieu khac nhau nen nghe khong bi lap ngan. Tong tram,
    // not thua, am luong thap de nghe em tai.
    private short[] renderLoop(int mode) {
        final double F2 = 87.3, G2 = 98.0, A2 = 110.0, C3 = 130.8;
        final double F3 = 174.6, G3 = 196.0, A3 = 220.0, B3 = 246.9;
        final double C4 = 261.6, D4 = 293.7, E4 = 329.6, F4 = 349.2, G4 = 392.0, A4 = 440.0, C5 = 523.3;
        double step;
        double[] melody;
        if (mode == MUSIC_MENU) {
            step = 0.62; // 64 buoc ~ 40 giay
            melody = new double[]{
                E4,0,G4,0, A4,0,G4,E4, D4,0,E4,0, C4,0,0,0,
                E4,0,A4,0, G4,0,E4,0, D4,0,E4,0, 0,0,0,0,
                F4,0,A4,0, G4,0,F4,E4, D4,0,F4,0, E4,0,0,0,
                D4,0,G4,0, A4,0,G4,E4, D4,0,E4,0, C4,0,0,0};
        } else {
            step = 0.38; // 96 buoc ~ 36 giay, nhanh hon sanh mot chut
            melody = new double[]{
                E4,0,G4,0, A4,0,G4,0, E4,0,D4,0, E4,0,0,0,
                A4,0,G4,0, E4,0,D4,0, C4,0,D4,0, E4,0,0,0,
                F4,0,A4,0, G4,0,F4,0, E4,0,D4,0, F4,0,E4,0,
                G4,0,A4,0, C5,0,A4,0, G4,0,E4,0, D4,0,E4,0,
                E4,0,G4,0, A4,0,G4,0, E4,0,D4,0, C4,0,0,0,
                D4,0,E4,0, G4,0,A4,0, G4,0,E4,0, D4,0,C4,0};
        }
        // hop am dem + not tram theo tung doan 16 buoc: C, Am, F, G roi lap
        double[][] pads = {{C4, E4, G4}, {A3, C4, E4}, {F3, A3, C4}, {G3, B3, D4}};
        double[] roots = {C3, A2, F2, G2};
        double[] fifths = {G3, E4, C4, D4};
        int total = (int) (melody.length * step * RATE);
        float[] mix = new float[total];
        int sections = melody.length / 16;
        for (int sec = 0; sec < sections; sec++) {
            int chord = sec % 4;
            double t0 = sec * 16 * step;
            for (double f : pads[chord]) addNote(mix, f, t0, 16 * step, 0.020, 1.8);
            addNote(mix, roots[chord], t0, 8 * step, 0.075, 0.10);
            addNote(mix, fifths[chord] / 2, t0 + 8 * step, 8 * step, 0.055, 0.10);
        }
        for (int i = 0; i < melody.length; i++)
            if (melody[i] > 0) addNote(mix, melody[i], i * step, 1.5, 0.105, 0.05);
        float peak = 0;
        for (float v : mix) peak = Math.max(peak, Math.abs(v));
        float gain = peak > 0 ? Math.min(1f, 0.30f / peak) : 1f;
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
                    + 0.05 * Math.sin(4 * Math.PI * freq * t);
            mix[idx] += (float) (v * amp * env);
        }
    }
}
