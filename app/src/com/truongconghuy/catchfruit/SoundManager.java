package com.truongconghuy.catchfruit;

import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;

// Am thanh tu tong hop bang song sin, khong can file mp3.
// Moi hanh dong mot cao do khac nhau: hung trai tieng cao dan theo combo,
// bom tieng tram, tim/dong ho tieng cao.
class SoundManager {
    void tone(final int freq, final int ms) {
        new Thread(new Runnable() {
            public void run() {
                try {
                    int rate = 22050, n = rate * ms / 1000;
                    short[] buf = new short[n];
                    for (int i = 0; i < n; i++) {
                        double env = 1.0 - (double) i / n; // nho dan o cuoi cho do chat
                        buf[i] = (short) (Math.sin(2 * Math.PI * freq * i / rate) * 9000 * env);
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
        }).start();
    }
}
