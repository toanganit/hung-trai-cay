using UnityEngine;

// Am thanh tu tong hop bang AudioClip (bai Sound): khong can file mp3.
// Nhac sanh va nhac trong tran la hai vong lap dai 35-40 giay,
// giai dieu ngu cung not thua, tong tram, am luong nho cho chill.
public class SoundManager : MonoBehaviour
{
    public bool soundOn = true;
    AudioSource musicSource;
    AudioSource sfxSource;
    AudioClip menuClip, gameClip;
    int currentMusic; // 0 tat, 1 sanh, 2 trong tran
    const int RATE = 22050;

    void Awake()
    {
        musicSource = gameObject.AddComponent<AudioSource>();
        musicSource.loop = true;
        musicSource.volume = 0.45f;
        sfxSource = gameObject.AddComponent<AudioSource>();
        menuClip = RenderLoop(true);
        gameClip = RenderLoop(false);
    }

    public void PlayMusic(int mode)
    {
        if (!soundOn) mode = 0;
        if (mode == currentMusic) return;
        currentMusic = mode;
        if (mode == 0) { musicSource.Stop(); return; }
        musicSource.clip = mode == 1 ? menuClip : gameClip;
        musicSource.Play();
    }

    public void Tone(int freq, float seconds, float volume = 0.35f)
    {
        if (!soundOn) return;
        int n = (int)(RATE * seconds);
        float[] data = new float[n];
        for (int i = 0; i < n; i++)
        {
            float t = i / (float)RATE;
            float env = Mathf.Exp(-3f * i / n);
            data[i] = (Mathf.Sin(2 * Mathf.PI * freq * t)
                + 0.12f * Mathf.Sin(4 * Mathf.PI * freq * t)) * volume * env;
        }
        AudioClip clip = AudioClip.Create("sfx", n, 1, RATE, false);
        clip.SetData(data, 0);
        sfxSource.PlayOneShot(clip);
    }

    AudioClip RenderLoop(bool menu)
    {
        const float F2 = 87.3f, G2 = 98f, A2 = 110f, C3 = 130.8f;
        const float F3 = 174.6f, G3 = 196f, A3 = 220f, B3 = 246.9f;
        const float C4 = 261.6f, D4 = 293.7f, E4 = 329.6f, F4 = 349.2f,
                    G4 = 392f, A4 = 440f, C5 = 523.3f;
        float step;
        float[] melody;
        if (menu)
        {
            step = 0.62f;
            melody = new float[]{
                E4,0,G4,0, A4,0,G4,E4, D4,0,E4,0, C4,0,0,0,
                E4,0,A4,0, G4,0,E4,0, D4,0,E4,0, 0,0,0,0,
                F4,0,A4,0, G4,0,F4,E4, D4,0,F4,0, E4,0,0,0,
                D4,0,G4,0, A4,0,G4,E4, D4,0,E4,0, C4,0,0,0};
        }
        else
        {
            step = 0.38f;
            melody = new float[]{
                E4,0,G4,0, A4,0,G4,0, E4,0,D4,0, E4,0,0,0,
                A4,0,G4,0, E4,0,D4,0, C4,0,D4,0, E4,0,0,0,
                F4,0,A4,0, G4,0,F4,0, E4,0,D4,0, F4,0,E4,0,
                G4,0,A4,0, C5,0,A4,0, G4,0,E4,0, D4,0,E4,0,
                E4,0,G4,0, A4,0,G4,0, E4,0,D4,0, C4,0,0,0,
                D4,0,E4,0, G4,0,A4,0, G4,0,E4,0, D4,0,C4,0};
        }
        float[][] pads = {
            new float[]{C4, E4, G4}, new float[]{A3, C4, E4},
            new float[]{F3, A3, C4}, new float[]{G3, B3, D4}};
        float[] roots = { C3, A2, F2, G2 };
        float[] fifths = { G3, E4, C4, D4 };
        int total = (int)(melody.Length * step * RATE);
        float[] mix = new float[total];
        int sections = melody.Length / 16;
        for (int sec = 0; sec < sections; sec++)
        {
            int chord = sec % 4;
            float t0 = sec * 16 * step;
            foreach (float f in pads[chord]) AddNote(mix, f, t0, 16 * step, 0.020f, 1.8f);
            AddNote(mix, roots[chord], t0, 8 * step, 0.075f, 0.10f);
            AddNote(mix, fifths[chord] / 2f, t0 + 8 * step, 8 * step, 0.055f, 0.10f);
        }
        for (int i = 0; i < melody.Length; i++)
            if (melody[i] > 0) AddNote(mix, melody[i], i * step, 1.5f, 0.105f, 0.05f);
        float peak = 0f;
        foreach (float v in mix) peak = Mathf.Max(peak, Mathf.Abs(v));
        float gain = peak > 0 ? Mathf.Min(1f, 0.30f / peak) : 1f;
        for (int i = 0; i < total; i++) mix[i] *= gain;
        AudioClip clip = AudioClip.Create(menu ? "music_menu" : "music_game",
            total, 1, RATE, false);
        clip.SetData(mix, 0);
        return clip;
    }

    void AddNote(float[] mix, float freq, float startSec, float durSec,
                 float amp, float attackSec)
    {
        int start = (int)(startSec * RATE);
        int len = (int)(durSec * RATE);
        for (int i = 0; i < len; i++)
        {
            int idx = start + i;
            if (idx >= mix.Length) break;
            float t = i / (float)RATE;
            float attack = Mathf.Min(1f, t / attackSec);
            float decay = Mathf.Exp(-2.4f * t / durSec);
            float tail = Mathf.Max(0f, Mathf.Min(1f, (durSec - t) / 0.12f));
            float env = attack * decay * tail;
            float v = Mathf.Sin(2 * Mathf.PI * freq * t)
                + 0.05f * Mathf.Sin(4 * Mathf.PI * freq * t);
            mix[idx] += v * amp * env;
        }
    }
}
