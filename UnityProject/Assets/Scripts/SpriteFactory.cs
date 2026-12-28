using UnityEngine;

// Ve sprite bang code (Texture2D) de project khong can file anh ngoai.
// Moi loai trai mot mau + hinh dang rieng, nhan vat cam gio ve don gian
// kieu hoc sinh tu ve.
public static class SpriteFactory
{
    static Sprite Make(int w, int h, System.Func<int, int, Color> pixel)
    {
        Texture2D tex = new Texture2D(w, h, TextureFormat.RGBA32, false);
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++)
                tex.SetPixel(x, y, pixel(x, y));
        tex.Apply();
        return Sprite.Create(tex, new Rect(0, 0, w, h), new Vector2(0.5f, 0.5f), 100f);
    }

    static bool InCircle(int x, int y, float cx, float cy, float r)
    {
        float dx = x - cx, dy = y - cy;
        return dx * dx + dy * dy <= r * r;
    }

    // type: 0 tao,1 cam,2 chuoi,3 nho,4 dua hau,5 dau,6 tao vang,7 bom,8 tim,9 sao
    public static Sprite Fruit(int type)
    {
        Color[] body = {
            new Color(0.85f,0.18f,0.16f), new Color(0.95f,0.55f,0.10f),
            new Color(0.98f,0.85f,0.20f), new Color(0.45f,0.25f,0.70f),
            new Color(0.20f,0.65f,0.30f), new Color(0.90f,0.25f,0.35f),
            new Color(0.98f,0.80f,0.15f), new Color(0.15f,0.15f,0.18f),
            new Color(0.92f,0.30f,0.40f), new Color(0.98f,0.80f,0.15f)};
        return Make(96, 96, (x, y) =>
        {
            Color clear = new Color(0, 0, 0, 0);
            if (type == 9) // sao vang
            {
                float dx = x - 48, dy = y - 48;
                float ang = Mathf.Atan2(dy, dx);
                float r = 20 + 22 * Mathf.Abs(Mathf.Cos(ang * 2.5f));
                return dx * dx + dy * dy <= r * r ? body[type] : clear;
            }
            if (type == 8) // tim
            {
                bool heart = InCircle(x, y, 32, 58, 17) || InCircle(x, y, 64, 58, 17)
                    || (y < 58 && y > 14 && Mathf.Abs(x - 48) < (y - 10) * 0.75f);
                return heart ? body[type] : clear;
            }
            if (type == 2) // chuoi cong
            {
                float dx = x - 48, dy = y - 40;
                float d = Mathf.Sqrt(dx * dx + dy * dy);
                bool banana = d > 24 && d < 42 && y < 78 && x > 14 && x < 84;
                return banana ? body[type] : clear;
            }
            if (type == 3) // chum nho
            {
                int[,] grapes = { {48,66},{32,52},{64,52},{40,36},{56,36},{48,20} };
                for (int i = 0; i < 6; i++)
                    if (InCircle(x, y, grapes[i, 0], grapes[i, 1], 15)) return body[type];
                if (InCircle(x, y, 56, 84, 9)) return new Color(0.25f, 0.6f, 0.25f);
                return clear;
            }
            // trai tron: tao, cam, dua hau, dau, tao vang, bom
            if (!InCircle(x, y, 48, 44, 36)) return clear;
            if (type == 4 && (x % 18) < 6) return new Color(0.12f, 0.45f, 0.20f);
            if (type == 5 && (x * 7 + y * 13) % 29 < 3) return Color.white;
            if (InCircle(x, y, 34, 58, 9)) return Color.Lerp(body[type], Color.white, 0.45f);
            return body[type];
        });
    }

    // Cau be doi mu cam gio, ve don gian
    public static Sprite Kid()
    {
        return Make(180, 240, (x, y) =>
        {
            Color clear = new Color(0, 0, 0, 0);
            // gio
            if (y > 128 && y < 168 && x > 30 && x < 150)
            {
                float t = (168f - y) / 40f;
                if (x > 30 + t * 18 && x < 150 - t * 18)
                    return (x % 16 < 3 || y % 12 < 3)
                        ? new Color(0.55f, 0.38f, 0.20f) : new Color(0.72f, 0.52f, 0.30f);
            }
            // dau
            if (InCircle(x, y, 90, 104, 34)) return new Color(0.98f, 0.80f, 0.62f);
            // mu
            if (y > 122 && y < 146 && x > 44 && x < 136 && InCircle(x, y, 90, 104, 52))
                return new Color(0.20f, 0.55f, 0.85f);
            if (y >= 118 && y <= 126 && x > 38 && x < 142) return new Color(0.15f, 0.42f, 0.70f);
            // mat
            if (InCircle(x, y, 78, 102, 4) || InCircle(x, y, 102, 102, 4)) return Color.black;
            // than ao
            if (y > 30 && y <= 76 && x > 58 && x < 122) return new Color(0.90f, 0.45f, 0.20f);
            // tay giu gio
            if (y > 76 && y < 132 && ((x > 44 && x < 62) || (x > 118 && x < 136)))
                return new Color(0.98f, 0.80f, 0.62f);
            // quan + chan
            if (y > 8 && y <= 32 && ((x > 62 && x < 86) || (x > 94 && x < 118)))
                return new Color(0.25f, 0.35f, 0.65f);
            if (y <= 10 && ((x > 56 && x < 88) || (x > 92 && x < 124)))
                return new Color(0.35f, 0.22f, 0.14f);
            return clear;
        });
    }

    public static Sprite Rect(Color c)
    {
        return Make(8, 8, (x, y) => c);
    }
}
