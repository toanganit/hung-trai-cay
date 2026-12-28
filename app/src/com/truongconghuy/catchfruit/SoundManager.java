package com.truongconghuy.catchfruit;

import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;

// Am thanh + nhac nen tu tong hop bang song sin, khong can file mp3.
// - Nhac sanh: giai dieu cham, nhe, nghe nhu nhac cho o menu.
// - Nhac trong tran: nhanh hon, co bass chay theo, cang len cap cang don dap
//   (GameView truyen tempo theo cap do).
class SoundManager {
    static final int MUSIC_OFF = 0, MUSIC_MENU = 1, MUSIC_GAME = 2;

    private volatile int musicMode = MUSIC_OFF;
    private volatile int tempoMs = 250;
    private Thread musicThread;

    void tone(int freq, int ms) { tone(freq, ms, 9000); }

    void tone(final int freq, final int ms, final int volume) {
        new Thread(new Runnable() {
            public void run() { playTone(freq, ms, volume); }
        }).start();
    }

    private void playTone(int freq, int ms, int volume) {
        try {
            int rate = 22050, n = rate * ms / 1000;
            short[] buf = new short[n];
            for (int i = 0; i < n; i++) {
                double env = 1.0 - (double) i / n;
                // them hoa am bac 2 cho tieng day hon, bot chói
                double v = Math.sin(2 * Math.PI * freq * i / rate)
                        + 0.35 * Math.sin(4 * Math.PI * freq * i / rate);
                buf[i] = (short) (v * volume * 0.72 * env);
            }
            AudioTrack at = new AudioTrack(AudioManager.STREAM_MUSIC, rate,
                    AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT,
                    n * 2, AudioTrack.MODE_STATIC);
            at.write(buf, 0, n);
            at.play();
            Thread.sleep(ms + 40);
            at.release();
        } catch (Exception ignored) {
        }
    }

    synchronized void startMusic(int mode) {
        if (musicMode == mode && musicThread != null && musicThread.isAlive()) return;
        musicMode = mode;
        if (mode == MUSIC_OFF) return;
        musicThread = new Thread(new Runnable() {
            public void run() { musicLoop(); }
        });
        musicThread.setDaemon(true);
        musicThread.start();
    }

    synchronized void stopMusic() { musicMode = MUSIC_OFF; }
    void setTempo(int ms) { tempoMs = Math.max(150, ms); }
    int getMusicMode() { return musicMode; }

    private void musicLoop() {
        // not nhac: do re mi fa sol la si do (Hz)
        final int C4 = 262, D4 = 294, E4 = 330, F4 = 349, G4 = 392, A4 = 440, B4 = 494;
        final int C5 = 523, D5 = 587, E5 = 659, G5 = 784, A5 = 880;
        final int[] menuMelody = {E5, G5, A5, G5, E5, D5, E5, C5, D5, E5, G5, E5, D5, C5, 0, 0};
        final int[] menuBass   = {C4, 0, G4, 0, A4, 0, G4, 0, F4, 0, G4, 0, C4, 0, G4, 0};
        final int[] gameMelody = {C5, E5, G5, E5, A5, G5, E5, G5, D5, E5, G5, A5, G5, E5, D5, E5};
        final int[] gameBass   = {C4, G4, A4, G4, F4, G4, A4, B4, C4, G4, A4, G4, F4, E4, D4, G4};
        int step = 0;
        while (musicMode != MUSIC_OFF) {
            int mode = musicMode;
            int[] mel = (mode == MUSIC_MENU) ? menuMelody : gameMelody;
            int[] bass = (mode == MUSIC_MENU) ? menuBass : gameBass;
            int noteMs = (mode == MUSIC_MENU) ? 430 : tempoMs;
            int m = mel[step % mel.length];
            int b = bass[step % bass.length];
            if (m > 0) tone(m, noteMs + 120, 2600);
            if (b > 0) tone(b / 2, noteMs + 160, 3000);
            step++;
            try { Thread.sleep(noteMs); } catch (InterruptedException e) { return; }
        }
    }
}
