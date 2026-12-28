package com.truongconghuy.catchfruit;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.Window;
import android.view.WindowManager;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Hung Trai Cay (Catch the Fruit) - game mobile 2D hoan chinh.
 * Menu / Huong dan / Choi / Tam dung / Ket thuc, diem cao luu may,
 * combo, mang, dong ho, bom, trai vang, am thanh, hieu ung hat.
 */
public class MainActivity extends Activity {
    private GameView view;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        view = new GameView(this);
        setContentView(view);
    }

    @Override protected void onPause() { super.onPause(); if (view != null) view.pauseGame(); }
    @Override protected void onResume() { super.onResume(); if (view != null) view.resumeGame(); }

    // ------------------------------------------------------------------
    static class GameView extends SurfaceView implements SurfaceHolder.Callback, Runnable {
        static final int MENU = 0, PLAY = 1, PAUSE = 2, OVER = 3, HELP = 4;
        static final float W = 720f;
        static final int[] POINTS = {10, 10, 15, 20, 30, 15, 50, 0, 0, 0};
        static final String[] NAMES = {"Táo", "Cam", "Chuối", "Nho", "Dưa hấu", "Dâu", "Táo vàng", "Bom", "Tim", "Sao x2"};
        // Rank theo diem cua mot van: Đồng -> Thách Đấu
        static final int[] RANK_AT = {0, 500, 1200, 2200, 3500, 5000, 7000};
        static final String[] RANK_NAME = {"Đồng", "Bạc", "Vàng", "Bạch Kim", "Kim Cương", "Cao Thủ", "Thách Đấu"};
        static final int[] RANK_COLOR = {
            Color.rgb(176, 115, 64), Color.rgb(150, 160, 170), Color.rgb(232, 170, 30),
            Color.rgb(90, 190, 200), Color.rgb(70, 140, 235), Color.rgb(150, 80, 220), Color.rgb(225, 55, 55)};

        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Random rnd = new Random();
        private final List<Fruit> fruits = new ArrayList<Fruit>();
        private final List<Particle> parts = new ArrayList<Particle>();
        private final List<FloatText> texts = new ArrayList<FloatText>();
        private final SharedPreferences prefs;
        private final SoundManager sound = new SoundManager();

        private Thread thread;
        private volatile boolean running;
        private int state = MENU;
        private float H = 1280f, scale = 1f, time = 0f;
        private float basketX = W / 2, basketTarget = W / 2, basketTilt = 0, squash = 0;
        private int score, combo, bestCombo, lives, caughtCount, level, highScore, bestRankScore;
        private float spawnTimer, elapsed, shake, flashRed, starTimer;
        private boolean newRecord, soundOn = true, dragging;
        private float dragOffset;

        // nut bam (toa do logic)
        private final RectF btnPlay = new RectF(190, 905, 530, 1015);
        private final RectF btnHelp = new RectF(190, 1035, 530, 1135);
        private final RectF btnBack = new RectF(190, 1060, 530, 1160);
        private final RectF btnAgain = new RectF(160, 885, 560, 995);
        private final RectF btnMenu = new RectF(160, 1015, 560, 1115);
        private final RectF btnPause = new RectF(628, 24, 700, 96);
        private final RectF btnSound = new RectF(544, 24, 616, 96);
        private final RectF btnResume = new RectF(160, 560, 560, 680);
        private final RectF btnRestart = new RectF(160, 710, 560, 810);
        private final RectF btnQuit = new RectF(160, 840, 560, 940);

        GameView(Context c) {
            super(c);
            getHolder().addCallback(this);
            setFocusable(true);
            prefs = c.getSharedPreferences("catchfruit", Context.MODE_PRIVATE);
            highScore = prefs.getInt("high", 0);
            bestRankScore = prefs.getInt("bestRank", 0);
            soundOn = prefs.getBoolean("sound", true);
        }

        public void surfaceCreated(SurfaceHolder h) { running = true; thread = new Thread(this); thread.start(); }
        public void surfaceChanged(SurfaceHolder h, int f, int w, int ht) { }
        public void surfaceDestroyed(SurfaceHolder h) { running = false; joinThread(); }
        void pauseGame() { if (state == PLAY) state = PAUSE; sound.stopMusic(); }
        void resumeGame() { }
        private void joinThread() {
            if (thread != null) { try { thread.join(500); } catch (InterruptedException e) { } thread = null; }
        }

        private void startGame() {
            fruits.clear(); parts.clear(); texts.clear();
            score = 0; combo = 0; bestCombo = 0; lives = 3; caughtCount = 0; level = 1;
            spawnTimer = 0.4f; elapsed = 0; shake = 0; flashRed = 0; starTimer = 0;
            basketX = basketTarget = W / 2; newRecord = false;
            state = PLAY;
            tone(660, 90); tone(880, 120);
        }

        private void endGame() {
            state = OVER;
            if (score > highScore) {
                highScore = score; newRecord = true;
                prefs.edit().putInt("high", highScore).apply();
            }
            if (score > bestRankScore) {
                bestRankScore = score;
                prefs.edit().putInt("bestRank", bestRankScore).apply();
            }
            tone(392, 160); tone(330, 160); tone(262, 260);
        }

        private void spawn() {
            Fruit f = new Fruit();
            float roll = rnd.nextFloat();
            if (roll < 0.10f) f.type = 7;                       // bom
            else if (roll < 0.14f) f.type = 6;                  // tao vang
            else if (roll < 0.17f) f.type = 8;                  // tim
            else if (roll < 0.20f) f.type = 9;                  // dong ho
            else f.type = rnd.nextInt(6);                       // trai thuong
            f.r = (f.type == 4) ? 46 : 38;
            f.x = 60 + rnd.nextFloat() * (W - 120);
            f.y = -60;
            float base = 300 + level * 58;
            f.vy = base + rnd.nextFloat() * 150;
            f.vx = (rnd.nextFloat() - 0.5f) * 40;
            f.rot = rnd.nextFloat() * 360;
            f.vr = (rnd.nextFloat() - 0.5f) * 90;
            fruits.add(f);
        }

        private void burst(float x, float y, int color, int n) {
            for (int i = 0; i < n; i++) {
                Particle q = new Particle();
                q.x = x; q.y = y;
                double a = rnd.nextDouble() * Math.PI * 2;
                float sp = 90 + rnd.nextFloat() * 260;
                q.vx = (float) Math.cos(a) * sp; q.vy = (float) Math.sin(a) * sp - 120;
                q.maxLife = q.life = 0.45f + rnd.nextFloat() * 0.4f;
                q.r = 5 + rnd.nextFloat() * 8; q.color = color;
                parts.add(q);
            }
        }

        private void floatText(float x, float y, String t, int color) {
            FloatText ft = new FloatText(); ft.x = x; ft.y = y; ft.text = t; ft.color = color; ft.life = 0.9f;
            texts.add(ft);
        }

        private int fruitColor(int type) {
            switch (type) {
                case 0: return Color.rgb(220, 40, 50);
                case 1: return Color.rgb(245, 140, 30);
                case 2: return Color.rgb(250, 205, 40);
                case 3: return Color.rgb(130, 70, 190);
                case 4: return Color.rgb(40, 160, 80);
                case 5: return Color.rgb(235, 60, 90);
                case 6: return Color.rgb(255, 190, 30);
                default: return Color.rgb(60, 60, 70);
            }
        }

        private void update(float dt) {
            time += dt;
            // Nhac sanh o menu, nhac nhanh trong tran, tam dung thi tat
            if (!soundOn || state == PAUSE) sound.stopMusic();
            else if (state == PLAY) {
                sound.setTempo(265 - level * 9);
                sound.startMusic(SoundManager.MUSIC_GAME);
            } else sound.startMusic(SoundManager.MUSIC_MENU);
            if (shake > 0) shake = Math.max(0, shake - dt * 2.2f);
            if (flashRed > 0) flashRed = Math.max(0, flashRed - dt * 1.8f);
            if (squash > 0) squash = Math.max(0, squash - dt * 5f);
            // hat + chu bay luon cap nhat
            for (Iterator<Particle> it = parts.iterator(); it.hasNext();) {
                Particle q = it.next(); q.life -= dt;
                if (q.life <= 0) { it.remove(); continue; }
                q.vy += 620 * dt; q.x += q.vx * dt; q.y += q.vy * dt;
            }
            for (Iterator<FloatText> it = texts.iterator(); it.hasNext();) {
                FloatText ft = it.next(); ft.life -= dt; ft.y -= 85 * dt;
                if (ft.life <= 0) it.remove();
            }
            if (state != PLAY) return;

            elapsed += dt;
            if (starTimer > 0) starTimer = Math.max(0, starTimer - dt);
            // Cap do theo DIEM: cu 400 diem len 1 cap, trai roi nhanh ro ret
            // va ra day hon. Chi mot dieu kien ket thuc duy nhat: het mang.
            int newLevel = 1 + score / 400;
            if (newLevel > level) {
                level = newLevel;
                floatText(W / 2, 300, "CẤP " + level + " — NHANH HƠN!", Color.rgb(220, 90, 20));
                tone(880, 110); tone(1174, 150);
            }

            // gio dua theo muc tieu, nghieng theo van toc
            float prev = basketX;
            basketX += (basketTarget - basketX) * Math.min(1f, dt * 14f);
            basketX = clamp(basketX, 95, W - 95);
            float vel = dt > 0 ? (basketX - prev) / dt : 0;
            basketTilt += (clamp(vel / 2600f, -0.28f, 0.28f) - basketTilt) * Math.min(1f, dt * 10f);

            spawnTimer -= dt;
            float interval = Math.max(0.34f, 0.92f - level * 0.055f);
            if (spawnTimer <= 0) { spawn(); spawnTimer = interval * (0.75f + rnd.nextFloat() * 0.5f); }

            float basketY = H - 285;
            for (Iterator<Fruit> it = fruits.iterator(); it.hasNext();) {
                Fruit f = it.next();
                f.vy += (110 + level * 22) * dt; // trong luc tang theo cap
                f.x += f.vx * dt; f.y += f.vy * dt; f.rot += f.vr * dt;
                if (f.x < 45) { f.x = 45; f.vx = Math.abs(f.vx); }
                if (f.x > W - 45) { f.x = W - 45; f.vx = -Math.abs(f.vx); }

                boolean overBasket = Math.abs(f.x - basketX) < 88 && f.y + f.r * 0.55f >= basketY && f.y < basketY + 70;
                if (overBasket && f.vy > 0) {
                    it.remove(); onCatch(f, basketY); continue;
                }
                if (f.y - f.r > H - 95) {
                    it.remove();
                    if (f.type <= 6) { // lam roi trai thuong/vang: mat combo + 1 mang
                        combo = 0; lives--;
                        burst(f.x, H - 105, fruitColor(f.type), 10);
                        floatText(f.x, H - 190, "Rơi mất! -1 ♥", Color.rgb(200, 40, 40));
                        tone(196, 180);
                        if (lives <= 0) { endGame(); return; }
                    }
                }
            }
        }

        private void onCatch(Fruit f, float basketY) {
            squash = 1f;
            if (f.type == 7) { // bom
                lives--; combo = 0; shake = 1f; flashRed = 0.85f;
                burst(f.x, basketY, Color.rgb(255, 120, 30), 34);
                burst(f.x, basketY, Color.rgb(70, 70, 80), 20);
                floatText(basketX, basketY - 110, "BÙM! -1 ♥", Color.rgb(220, 40, 30));
                tone(90, 320);
                if (lives <= 0) endGame();
                return;
            }
            if (f.type == 8) {
                if (lives < 5) lives++;
                floatText(basketX, basketY - 110, "+1 ♥", Color.rgb(235, 60, 110));
                burst(f.x, basketY, Color.rgb(255, 120, 170), 18); tone(1046, 140);
                return;
            }
            if (f.type == 9) {
                starTimer = 10f;
                floatText(basketX, basketY - 110, "SAO x2 ĐIỂM!", Color.rgb(230, 150, 0));
                burst(f.x, basketY, Color.rgb(255, 200, 50), 24); tone(1046, 110); tone(1568, 150);
                return;
            }
            combo++; bestCombo = Math.max(bestCombo, combo); caughtCount++;
            int mult = 1 + Math.min(4, combo / 10); // combo 10+ -> x2 ... toi da x5
            int gain = POINTS[f.type] * mult * (starTimer > 0 ? 2 : 1);
            score += gain;
            burst(f.x, basketY, fruitColor(f.type), f.type == 6 ? 30 : 16);
            floatText(f.x, basketY - 95, "+" + gain + (mult > 1 ? "  x" + mult : ""),
                    f.type == 6 ? Color.rgb(230, 150, 0) : Color.rgb(35, 130, 55));
            tone(f.type == 6 ? 1318 : 720 + Math.min(500, combo * 28), 85);
        }

        private int rankIndex(int sc) {
            int idx = 0;
            for (int i = 0; i < RANK_AT.length; i++) if (sc >= RANK_AT[i]) idx = i;
            return idx;
        }

        private void drawRankChip(Canvas c, float cx, float cy, int sc, boolean big) {
            int idx = rankIndex(sc);
            float w = big ? 340 : 196, h = big ? 64 : 46;
            RectF r = new RectF(cx - w / 2, cy - h / 2, cx + w / 2, cy + h / 2);
            p.setColor(RANK_COLOR[idx]); c.drawRoundRect(r, h / 2, h / 2, p);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(4); p.setColor(Color.WHITE);
            c.drawRoundRect(r, h / 2, h / 2, p); p.setStyle(Paint.Style.FILL);
            text(c, "★ RANK " + RANK_NAME[idx].toUpperCase(), cx, cy + (big ? 14 : 10),
                    big ? 36 : 26, Color.WHITE, true, Paint.Align.CENTER);
        }

        private float clamp(float v, float lo, float hi) { return Math.max(lo, Math.min(hi, v)); }

        // ---------------- ve ----------------
        public void run() {
            long last = System.nanoTime();
            while (running) {
                long now = System.nanoTime();
                float dt = Math.min(0.05f, (now - last) / 1e9f);
                last = now;
                update(dt);
                Canvas c = null;
                try {
                    c = getHolder().lockCanvas();
                    if (c != null) render(c);
                } finally {
                    if (c != null) getHolder().unlockCanvasAndPost(c);
                }
                try { Thread.sleep(8); } catch (InterruptedException e) { }
            }
        }

        private void render(Canvas c) {
            int cw = getWidth(), ch = getHeight();
            if (cw == 0 || ch == 0) return;
            scale = cw / W; H = ch / scale;
            c.save();
            c.scale(scale, scale);
            if (shake > 0) c.translate((rnd.nextFloat() - 0.5f) * 26 * shake, (rnd.nextFloat() - 0.5f) * 18 * shake);
            drawBackground(c);
            if (state == MENU) drawMenu(c);
            else if (state == HELP) drawHelp(c);
            else {
                for (Fruit f : fruits) drawFruit(c, f);
                drawBasket(c);
                drawHud(c);
                if (state == PAUSE) drawPause(c);
                if (state == OVER) drawOver(c);
            }
            drawParticles(c);
            drawTexts(c);
            if (flashRed > 0) { p.setColor(Color.argb((int) (110 * flashRed), 220, 30, 30)); c.drawRect(0, 0, W, H, p); }
            c.restore();
        }

        private void drawBackground(Canvas c) {
            p.setShader(new LinearGradient(0, 0, 0, H, Color.rgb(168, 216, 234), Color.rgb(238, 246, 220), Shader.TileMode.CLAMP));
            c.drawRect(0, 0, W, H, p); p.setShader(null);
            // mat troi
            p.setColor(Color.rgb(255, 214, 64)); c.drawCircle(625, 120, 52, p);
            p.setColor(Color.argb(70, 255, 224, 110)); c.drawCircle(625, 120, 74, p);
            // may troi
            p.setColor(Color.argb(235, 255, 255, 255));
            for (int i = 0; i < 4; i++) {
                float cx = ((time * (14 + i * 6) + i * 230) % (W + 260)) - 130;
                float cy = 90 + i * 95;
                c.drawCircle(cx, cy, 34, p); c.drawCircle(cx + 38, cy + 6, 27, p); c.drawCircle(cx - 38, cy + 8, 25, p);
            }
            // doi + co
            p.setColor(Color.rgb(150, 198, 120)); c.drawOval(new RectF(-260, H - 330, 430, H + 60), p);
            p.setColor(Color.rgb(122, 184, 102)); c.drawOval(new RectF(330, H - 290, 1010, H + 60), p);
            p.setColor(Color.rgb(96, 168, 84)); c.drawRect(0, H - 105, W, H, p);
            // cay hai ben
            drawTree(c, 52, H - 105); drawTree(c, W - 52, H - 105);
            // hang rao go phia sau, cot cao thap khong deu nhu tu dong
            p.setColor(Color.rgb(176, 132, 84));
            for (int i = 0; i < 9; i++) {
                float fx = 30 + i * 82, fh = 62 + (i * 23) % 22;
                c.drawRoundRect(new RectF(fx, H - 105 - fh, fx + 15, H - 95), 6, 6, p);
            }
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(9); p.setColor(Color.rgb(190, 146, 96));
            c.drawLine(0, H - 150, W, H - 162, p); c.drawLine(0, H - 122, W, H - 112, p);
            p.setStyle(Paint.Style.FILL);
            // net co ve tay tren mat dat
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(4); p.setColor(Color.rgb(70, 140, 66));
            for (int i = 0; i < 40; i++) {
                float gx = (i * 97) % 710 + 5, gy = H - 18 - (i * 41) % 78;
                c.drawLine(gx, gy, gx - 5, gy - 17, p); c.drawLine(gx + 7, gy, gx + 13, gy - 14, p);
            }
            p.setStyle(Paint.Style.FILL);
            // hoa co dinh theo hat giong
            for (int i = 0; i < 26; i++) {
                float fx = (i * 173) % 700 + 10, fy = H - 88 + (i * 37) % 70;
                p.setColor(i % 3 == 0 ? Color.rgb(255, 120, 160) : (i % 3 == 1 ? Color.WHITE : Color.rgb(255, 220, 80)));
                c.drawCircle(fx, fy, 5, p);
            }
        }

        private void drawTree(Canvas c, float x, float groundY) {
            p.setColor(Color.rgb(120, 78, 40));
            c.drawRect(x - 13, groundY - 190, x + 13, groundY, p);
            p.setColor(Color.rgb(55, 150, 70));
            c.drawCircle(x, groundY - 250, 78, p); c.drawCircle(x - 55, groundY - 205, 55, p); c.drawCircle(x + 55, groundY - 205, 55, p);
            p.setColor(Color.rgb(220, 50, 60));
            for (int i = 0; i < 7; i++) c.drawCircle(x - 55 + (i * 37) % 115, groundY - 285 + (i * 29) % 95, 9, p);
        }

        private void text(Canvas c, String s, float x, float y, float size, int color, boolean bold, Paint.Align align) {
            p.setColor(color); p.setTextSize(size); p.setTextAlign(align);
            p.setTypeface(bold ? Typeface.create("casual", Typeface.BOLD) : Typeface.DEFAULT);
            p.setShadowLayer(3, 0, 2, Color.argb(90, 0, 0, 0));
            c.drawText(s, x, y, p);
            p.clearShadowLayer();
        }

        private void button(Canvas c, RectF r, String label, int fill) {
            // nut lam bang tam go: van go + dinh o 4 goc, vien nau dam nhu ve tay
            p.setColor(Color.argb(80, 60, 40, 20));
            c.drawRoundRect(new RectF(r.left + 4, r.top + 8, r.right + 4, r.bottom + 8), 22, 22, p);
            p.setColor(Color.rgb(196, 138, 78)); c.drawRoundRect(r, 22, 22, p);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(3); p.setColor(Color.rgb(160, 105, 52));
            for (int i = 1; i <= 2; i++) {
                float yy = r.top + (r.bottom - r.top) * i / 3f;
                Path wp = new Path(); wp.moveTo(r.left + 14, yy);
                wp.quadTo(r.centerX(), yy + 5, r.right - 14, yy - 3); c.drawPath(wp, p);
            }
            p.setStrokeWidth(5); p.setColor(Color.rgb(110, 70, 35)); c.drawRoundRect(r, 22, 22, p);
            p.setStyle(Paint.Style.FILL); p.setColor(Color.rgb(90, 60, 30));
            c.drawCircle(r.left + 20, r.centerY(), 6, p); c.drawCircle(r.right - 20, r.centerY(), 6, p);
            text(c, label, r.centerX(), r.centerY() + 15, 42, Color.rgb(255, 248, 225), true, Paint.Align.CENTER);
        }

        private void panel(Canvas c, RectF r) {
            p.setColor(Color.argb(238, 255, 252, 244)); c.drawRoundRect(r, 36, 36, p);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(5); p.setColor(Color.rgb(150, 100, 45));
            c.drawRoundRect(r, 36, 36, p); p.setStyle(Paint.Style.FILL);
        }

        private void drawMenu(Canvas c) {
            text(c, "HỨNG TRÁI CÂY", W / 2, 300, 76, Color.rgb(35, 110, 45), true, Paint.Align.CENTER);
            text(c, "CATCH THE FRUIT", W / 2, 355, 34, Color.rgb(160, 95, 30), true, Paint.Align.CENTER);
            for (int i = 0; i < 6; i++) {
                Fruit f = new Fruit(); f.type = i; f.r = 40;
                f.x = 110 + i * 100; f.y = 480 + (float) Math.sin(time * 2.4 + i) * 16;
                drawFruit(c, f);
            }
            // gio minh hoa
            float saveX = basketX; basketX = W / 2;
            drawBasketAt(c, W / 2, 545);
            basketX = saveX;
            button(c, btnPlay, "CHƠI NGAY", Color.rgb(60, 170, 70));
            button(c, btnHelp, "HƯỚNG DẪN", Color.rgb(240, 150, 40));
            text(c, "Điểm cao nhất: " + highScore, W / 2, 1195, 34, Color.rgb(90, 60, 25), true, Paint.Align.CENTER);
            drawRankChip(c, W / 2, 868, bestRankScore, false);
            p.setColor(Color.argb(215, 255, 252, 244)); c.drawRoundRect(btnSound, 20, 20, p);
            text(c, soundOn ? "♪" : "✕", btnSound.centerX(), btnSound.centerY() + 16, 44,
                    soundOn ? Color.rgb(60, 150, 70) : Color.rgb(180, 60, 60), true, Paint.Align.CENTER);
            text(c, "Trương Công Huy • VTC Academy", W / 2, H - 42, 27, Color.WHITE, true, Paint.Align.CENTER);
        }

        private void drawHelp(Canvas c) {
            panel(c, new RectF(55, 170, 665, 1010));
            text(c, "HƯỚNG DẪN CHƠI", W / 2, 265, 46, Color.rgb(35, 110, 45), true, Paint.Align.CENTER);
            String[] lines = {
                "• Kéo ngón tay để di chuyển giỏ.",
                "• Hứng trái cây để ghi điểm:",
                "   Táo/Cam 10 • Chuối/Dâu 15",
                "   Nho 20 • Dưa hấu 30 • Táo vàng 50",
                "• Hứng liên tiếp để tăng COMBO,",
                "   điểm nhân tối đa x5.",
                "• Tránh BOM: mất 1 mạng.",
                "• Làm rơi trái cây: mất 1 mạng.",
                "• Tim +1 mạng • Sao vàng x2 điểm 10 giây.",
                "• Bạn có 3 mạng, chơi đến khi hết mạng.",
                "• Điểm càng cao, cấp càng cao, trái rơi càng nhanh!",
            };
            for (int i = 0; i < lines.length; i++)
                text(c, lines[i], 105, 350 + i * 58, 31, Color.rgb(60, 50, 40), false, Paint.Align.LEFT);
            button(c, btnBack, "QUAY LẠI", Color.rgb(60, 170, 70));
        }

        private void drawHud(Canvas c) {
            p.setColor(Color.argb(205, 255, 252, 244));
            c.drawRoundRect(new RectF(18, 18, 300, 104), 24, 24, p);
            text(c, "Điểm: " + score, 42, 74, 40, Color.rgb(50, 90, 35), true, Paint.Align.LEFT);
            // thoi gian
            p.setColor(Color.argb(205, 255, 252, 244));
            c.drawRoundRect(new RectF(312, 18, 532, 104), 24, 24, p);
            int mm = (int) elapsed / 60, ss = (int) elapsed % 60;
            text(c, mm + ":" + (ss < 10 ? "0" : "") + ss, 422, 74, 40, Color.rgb(35, 110, 170), true, Paint.Align.CENTER);
            // mang + cap do + combo
            StringBuilder hearts = new StringBuilder();
            for (int i = 0; i < Math.max(0, lives); i++) hearts.append("♥ ");
            text(c, hearts.toString(), 30, 158, 40, Color.rgb(230, 50, 80), true, Paint.Align.LEFT);
            text(c, "Cấp " + level, 690, 158, 32, Color.rgb(90, 60, 25), true, Paint.Align.RIGHT);
            drawRankChip(c, 116, 205, score, false);
            if (starTimer > 0)
                text(c, "SAO x2  " + (int) Math.ceil(starTimer) + "s", W / 2, 218, 38, Color.rgb(230, 150, 0), true, Paint.Align.CENTER);
            else if (combo >= 3)
                text(c, "COMBO x" + combo, W / 2, 218, 38, Color.rgb(235, 120, 20), true, Paint.Align.CENTER);
            // nut tam dung / am thanh
            p.setColor(Color.argb(215, 255, 252, 244));
            c.drawRoundRect(btnSound, 20, 20, p); c.drawRoundRect(btnPause, 20, 20, p);
            text(c, soundOn ? "♪" : "✕", btnSound.centerX(), btnSound.centerY() + 16, 44,
                    soundOn ? Color.rgb(60, 150, 70) : Color.rgb(180, 60, 60), true, Paint.Align.CENTER);
            p.setColor(Color.rgb(90, 70, 40));
            c.drawRoundRect(new RectF(btnPause.centerX() - 20, btnPause.centerY() - 20, btnPause.centerX() - 6, btnPause.centerY() + 20), 5, 5, p);
            c.drawRoundRect(new RectF(btnPause.centerX() + 6, btnPause.centerY() - 20, btnPause.centerX() + 20, btnPause.centerY() + 20), 5, 5, p);
        }

        private void drawPause(Canvas c) {
            p.setColor(Color.argb(150, 20, 30, 20)); c.drawRect(0, 0, W, H, p);
            panel(c, new RectF(105, 380, 615, 1010));
            text(c, "TẠM DỪNG", W / 2, 500, 54, Color.rgb(35, 110, 45), true, Paint.Align.CENTER);
            button(c, btnResume, "TIẾP TỤC", Color.rgb(60, 170, 70));
            button(c, btnRestart, "CHƠI LẠI", Color.rgb(240, 150, 40));
            button(c, btnQuit, "VỀ MENU", Color.rgb(120, 130, 140));
        }

        private void drawOver(Canvas c) {
            p.setColor(Color.argb(140, 20, 30, 20)); c.drawRect(0, 0, W, H, p);
            panel(c, new RectF(80, 270, 640, 1160));
            text(c, "HẾT MẠNG!", W / 2, 385, 60, Color.rgb(200, 70, 35), true, Paint.Align.CENTER);
            if (newRecord) text(c, "★ KỶ LỤC MỚI! ★", W / 2, 445, 38, Color.rgb(235, 150, 0), true, Paint.Align.CENTER);
            text(c, "Điểm của bạn", W / 2, 515, 34, Color.rgb(110, 90, 60), false, Paint.Align.CENTER);
            text(c, String.valueOf(score), W / 2, 605, 92, Color.rgb(35, 110, 45), true, Paint.Align.CENTER);
            drawRankChip(c, W / 2, 670, score, true);
            int idx = rankIndex(score);
            if (idx < RANK_AT.length - 1) {
                float from = RANK_AT[idx], to = RANK_AT[idx + 1];
                float frac = Math.max(0f, Math.min(1f, (score - from) / (to - from)));
                p.setColor(Color.rgb(225, 218, 200));
                c.drawRoundRect(new RectF(170, 718, 550, 744), 13, 13, p);
                p.setColor(RANK_COLOR[idx + 1]);
                if (frac > 0.02f) c.drawRoundRect(new RectF(170, 718, 170 + 380 * frac, 744), 13, 13, p);
                text(c, "Còn " + (RANK_AT[idx + 1] - score) + " điểm nữa lên rank " + RANK_NAME[idx + 1],
                        W / 2, 788, 29, Color.rgb(90, 75, 55), false, Paint.Align.CENTER);
            } else {
                text(c, "Rank cao nhất của game!", W / 2, 760, 31, Color.rgb(200, 60, 50), true, Paint.Align.CENTER);
            }
            text(c, "Trái đã hứng: " + caughtCount + "   •   Combo cao nhất: x" + bestCombo + "   •   Cấp " + level,
                    W / 2, 832, 28, Color.rgb(70, 60, 45), false, Paint.Align.CENTER);
            button(c, btnAgain, "CHƠI LẠI", Color.rgb(60, 170, 70));
            button(c, btnMenu, "VỀ MENU", Color.rgb(120, 130, 140));
        }

        private void drawParticles(Canvas c) {
            for (Particle q : parts) {
                p.setColor(q.color); p.setAlpha((int) (255 * Math.max(0, q.life / q.maxLife)));
                c.drawCircle(q.x, q.y, q.r, p);
            }
            p.setAlpha(255);
        }

        private void drawTexts(Canvas c) {
            for (FloatText ft : texts) {
                p.setAlpha((int) (255 * Math.min(1f, ft.life / 0.5f)));
                text(c, ft.text, ft.x, ft.y, 40, ft.color, true, Paint.Align.CENTER);
            }
            p.setAlpha(255);
        }

        private void drawBasket(Canvas c) { drawBasketAt(c, basketX, H - 285); }


        // Cau be cam gio: dau, mu luoi trai, ao xanh, tay gio len cam gio,
        // chan buoc khi gio di chuyen nhanh (nhin vao basketTilt de biet dang chay)
        private void drawKid(Canvas c, float x, float basketY) {
            float groundY = basketY + 285;
            float run = Math.min(1f, Math.abs(basketTilt) * 4.5f);
            float step = (float) Math.sin(time * 13) * 26 * run;
            float bob = Math.abs((float) Math.sin(time * 13)) * 7 * run;
            float hipY = groundY - 72 - bob;
            p.setColor(Color.argb(60, 40, 90, 40));
            c.drawOval(new RectF(x - 78, groundY - 14, x + 78, groundY + 8), p);
            p.setStyle(Paint.Style.STROKE); p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeWidth(21); p.setColor(Color.rgb(70, 90, 160));
            c.drawLine(x - 8, hipY, x - 20 + step, groundY - 14, p);
            c.drawLine(x + 10, hipY, x + 22 - step, groundY - 14, p);
            p.setStyle(Paint.Style.FILL); p.setColor(Color.rgb(200, 70, 55));
            c.drawOval(new RectF(x - 44 + step, groundY - 22, x + 2 + step, groundY - 2), p);
            c.drawOval(new RectF(x + 2 - step, groundY - 22, x + 48 - step, groundY - 2), p);
            Path shirt = new Path();
            shirt.moveTo(x - 42, hipY + 8); shirt.lineTo(x - 34, hipY - 54);
            shirt.quadTo(x, hipY - 68, x + 36, hipY - 54); shirt.lineTo(x + 44, hipY + 8);
            shirt.quadTo(x, hipY + 20, x - 42, hipY + 8); shirt.close();
            p.setColor(Color.rgb(64, 160, 110)); c.drawPath(shirt, p);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(4); p.setColor(Color.rgb(45, 120, 82));
            c.drawPath(shirt, p); p.setStyle(Paint.Style.FILL);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(19); p.setColor(Color.rgb(255, 205, 160));
            c.drawLine(x - 34, hipY - 46, x - 82, basketY + 34, p);
            c.drawLine(x + 36, hipY - 46, x + 84, basketY + 34, p);
            p.setStyle(Paint.Style.FILL);
            float headY = hipY - 92;
            p.setColor(Color.rgb(255, 214, 170)); c.drawCircle(x, headY, 43, p);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(4); p.setColor(Color.rgb(190, 140, 95));
            c.drawCircle(x, headY, 43, p); p.setStyle(Paint.Style.FILL);
            float capDir = basketTilt >= 0 ? 1 : -1;
            p.setColor(Color.rgb(232, 92, 60));
            c.drawArc(new RectF(x - 45, headY - 50, x + 45, headY + 6), 180, 180, true, p);
            c.drawOval(new RectF(x + capDir * 18 - 34, headY - 26, x + capDir * 18 + 58, headY - 8), p);
            p.setColor(Color.rgb(45, 38, 32));
            c.drawCircle(x - 15, headY + 4, 5, p); c.drawCircle(x + 16, headY + 4, 5, p);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(5); p.setColor(Color.rgb(160, 80, 55));
            c.drawArc(new RectF(x - 14, headY + 8, x + 16, headY + 34), 15, 150, false, p);
            p.setStyle(Paint.Style.FILL); p.setColor(Color.argb(130, 255, 140, 140));
            c.drawCircle(x - 28, headY + 18, 9, p); c.drawCircle(x + 29, headY + 18, 9, p);
        }

        private void drawBasketAt(Canvas c, float x, float y) {
            drawKid(c, x, y);
            c.save();
            c.translate(x, y);
            c.rotate((float) Math.toDegrees(basketTilt));
            float sx = 1f + squash * 0.10f, sy = 1f - squash * 0.13f;
            c.scale(sx, sy);
            // than gio hinh thang
            Path body = new Path();
            body.moveTo(-92, 0); body.lineTo(92, 0); body.lineTo(70, 105); body.lineTo(-70, 105); body.close();
            p.setColor(Color.rgb(178, 112, 48)); c.drawPath(body, p);
            // nan doc
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(6); p.setColor(Color.rgb(130, 78, 32));
            for (int i = -3; i <= 3; i++) c.drawLine(i * 26, 4, i * 20, 102, p);
            // nan ngang
            for (int i = 1; i <= 3; i++) {
                float yy = i * 27, half = 92 - i * 6;
                c.drawLine(-half, yy, half, yy, p);
            }
            p.setStyle(Paint.Style.FILL);
            // mieng gio
            p.setColor(Color.rgb(215, 150, 70));
            c.drawRoundRect(new RectF(-102, -20, 102, 14), 16, 16, p);
            p.setColor(Color.rgb(120, 72, 30));
            c.drawOval(new RectF(-92, -17, 92, 8), p);
            c.restore();
        }

        private void drawFruit(Canvas c, Fruit f) {
            float r = f.r;
            if (state == PLAY && f.y < H - 120) {
                p.setColor(Color.argb(45, 40, 80, 40));
                c.drawOval(new RectF(f.x - r * 0.8f, H - 118, f.x + r * 0.8f, H - 96), p);
            }
            c.save(); c.translate(f.x, f.y); c.rotate(f.rot);
            switch (f.type) {
                case 0: case 6: { // tao / tao vang
                    if (f.type == 6) { p.setColor(Color.argb(90, 255, 210, 60)); c.drawCircle(0, 0, r + 16, p); }
                    p.setColor(fruitColor(f.type)); c.drawCircle(-r * 0.32f, r * 0.12f, r * 0.78f, p);
                    c.drawCircle(r * 0.32f, r * 0.12f, r * 0.78f, p);
                    p.setColor(Color.rgb(110, 70, 30)); p.setStrokeWidth(7); p.setStyle(Paint.Style.STROKE);
                    c.drawLine(0, -r * 0.55f, 6, -r * 1.05f, p); p.setStyle(Paint.Style.FILL);
                    p.setColor(Color.rgb(60, 175, 75));
                    c.save(); c.rotate(-28, 22, -r * 0.9f);
                    c.drawOval(new RectF(4, -r * 1.12f, 46, -r * 0.68f), p); c.restore();
                    p.setColor(Color.argb(150, 255, 255, 255)); c.drawCircle(-r * 0.42f, -r * 0.25f, r * 0.22f, p);
                    break;
                }
                case 1: { // cam
                    p.setColor(fruitColor(1)); c.drawCircle(0, 0, r, p);
                    p.setColor(Color.rgb(60, 175, 75)); c.drawOval(new RectF(-6, -r - 14, 34, -r + 8), p);
                    p.setColor(Color.argb(90, 255, 255, 255));
                    for (int i = 0; i < 8; i++) c.drawCircle(-r * 0.5f + (i % 4) * r * 0.33f, -r * 0.3f + (i / 4) * r * 0.55f, 4, p);
                    p.setColor(Color.argb(150, 255, 255, 255)); c.drawCircle(-r * 0.4f, -r * 0.42f, r * 0.2f, p);
                    break;
                }
                case 2: { // chuoi
                    p.setStyle(Paint.Style.STROKE); p.setStrokeCap(Paint.Cap.ROUND);
                    p.setStrokeWidth(30); p.setColor(Color.rgb(250, 205, 40));
                    Path bp = new Path(); bp.moveTo(-42, -30); bp.quadTo(-6, 42, 46, -22);
                    c.drawPath(bp, p);
                    p.setStrokeWidth(9); p.setColor(Color.rgb(225, 170, 25));
                    Path bp2 = new Path(); bp2.moveTo(-42, -30); bp2.quadTo(-6, 42, 46, -22);
                    c.drawPath(bp2, p);
                    p.setStyle(Paint.Style.FILL);
                    p.setColor(Color.rgb(110, 80, 30)); c.drawCircle(-44, -34, 9, p); c.drawCircle(48, -26, 9, p);
                    break;
                }
                case 3: { // nho
                    p.setColor(Color.rgb(60, 160, 80)); c.drawOval(new RectF(-8, -r - 16, 38, -r + 6), p);
                    p.setColor(fruitColor(3));
                    float[][] pts = {{-24, -18}, {0, -24}, {24, -18}, {-32, 6}, {-11, 2}, {11, 2}, {32, 6}, {-20, 27}, {0, 30}, {20, 27}, {0, 50}};
                    for (float[] q : pts) c.drawCircle(q[0], q[1], 17, p);
                    p.setColor(Color.argb(130, 255, 255, 255));
                    for (float[] q : pts) c.drawCircle(q[0] - 6, q[1] - 6, 5, p);
                    break;
                }
                case 4: { // dua hau
                    p.setColor(fruitColor(4)); c.drawOval(new RectF(-r, -r * 0.82f, r, r * 0.82f), p);
                    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(9); p.setColor(Color.rgb(25, 115, 55));
                    for (int i = -2; i <= 2; i++) {
                        Path sp = new Path(); sp.moveTo(i * 20, -r * 0.78f);
                        sp.quadTo(i * 30, 0, i * 20, r * 0.78f); c.drawPath(sp, p);
                    }
                    p.setStyle(Paint.Style.FILL);
                    p.setColor(Color.argb(140, 255, 255, 255)); c.drawCircle(-r * 0.45f, -r * 0.4f, 10, p);
                    break;
                }
                case 5: { // dau
                    Path hp = new Path();
                    hp.moveTo(0, r * 1.05f);
                    hp.cubicTo(-r * 1.15f, r * 0.25f, -r * 0.75f, -r * 0.75f, 0, -r * 0.45f);
                    hp.cubicTo(r * 0.75f, -r * 0.75f, r * 1.15f, r * 0.25f, 0, r * 1.05f);
                    p.setColor(fruitColor(5)); c.drawPath(hp, p);
                    p.setColor(Color.rgb(60, 175, 75));
                    for (int i = -2; i <= 2; i++) {
                        c.save(); c.rotate(i * 26, 0, -r * 0.45f);
                        c.drawOval(new RectF(-9, -r * 0.95f, 9, -r * 0.4f), p); c.restore();
                    }
                    p.setColor(Color.rgb(255, 235, 190));
                    for (int i = 0; i < 9; i++) c.drawCircle(-22 + (i % 3) * 22, -8 + (i / 3) * 24, 4, p);
                    break;
                }
                case 7: { // bom
                    p.setColor(Color.rgb(45, 48, 58)); c.drawCircle(0, 6, r, p);
                    p.setColor(Color.rgb(90, 95, 110)); c.drawRect(-13, -r - 6, 13, -r + 16, p);
                    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(6); p.setColor(Color.rgb(150, 110, 60));
                    Path fp = new Path(); fp.moveTo(0, -r - 6); fp.quadTo(22, -r - 34, 40, -r - 26);
                    c.drawPath(fp, p); p.setStyle(Paint.Style.FILL);
                    p.setColor(Color.rgb(255, 170, 30)); c.drawCircle(42, -r - 26, 10, p);
                    p.setColor(Color.rgb(255, 90, 30)); c.drawCircle(42, -r - 26, 5, p);
                    p.setColor(Color.argb(160, 255, 255, 255)); c.drawCircle(-r * 0.4f, -r * 0.3f, 11, p);
                    text(c, "!", 0, 24, 46, Color.WHITE, true, Paint.Align.CENTER);
                    break;
                }
                case 8: { // tim
                    p.setColor(Color.argb(80, 255, 120, 170)); c.drawCircle(0, 0, r + 14, p);
                    Path hp = new Path();
                    hp.moveTo(0, r * 0.95f);
                    hp.cubicTo(-r * 1.25f, r * 0.1f, -r * 0.7f, -r * 0.95f, 0, -r * 0.35f);
                    hp.cubicTo(r * 0.7f, -r * 0.95f, r * 1.25f, r * 0.1f, 0, r * 0.95f);
                    p.setColor(Color.rgb(240, 60, 110)); c.drawPath(hp, p);
                    p.setColor(Color.argb(170, 255, 255, 255)); c.drawCircle(-r * 0.42f, -r * 0.35f, 9, p);
                    break;
                }
                default: { // sao vang x2 diem
                    p.setColor(Color.argb(90, 255, 205, 60)); c.drawCircle(0, 0, r + 16, p);
                    Path sp = new Path();
                    for (int i = 0; i < 10; i++) {
                        double a = -Math.PI / 2 + i * Math.PI / 5;
                        float rr = (i % 2 == 0) ? r + 6 : r * 0.48f;
                        float px = (float) Math.cos(a) * rr, py = (float) Math.sin(a) * rr;
                        if (i == 0) sp.moveTo(px, py); else sp.lineTo(px, py);
                    }
                    sp.close();
                    p.setColor(Color.rgb(255, 190, 35)); c.drawPath(sp, p);
                    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(4); p.setColor(Color.rgb(205, 140, 20));
                    c.drawPath(sp, p); p.setStyle(Paint.Style.FILL);
                    p.setColor(Color.rgb(120, 80, 10));
                    c.drawCircle(-9, -3, 4, p); c.drawCircle(10, -3, 4, p);
                    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(4); p.setColor(Color.rgb(160, 105, 20));
                    c.drawArc(new RectF(-10, 2, 11, 20), 15, 150, false, p);
                    p.setStyle(Paint.Style.FILL);
                    break;
                }
            }
            c.restore();
        }

        // ---------------- cham ----------------
        @Override public boolean onTouchEvent(MotionEvent e) {
            float x = e.getX() / scale, y = e.getY() / scale;
            int a = e.getActionMasked();
            if (a == MotionEvent.ACTION_DOWN) {
                if (state == MENU) {
                    if (btnSound.contains(x, y)) {
                        soundOn = !soundOn;
                        prefs.edit().putBoolean("sound", soundOn).apply();
                        if (!soundOn) sound.stopMusic();
                        return true;
                    }
                    if (btnPlay.contains(x, y)) { startGame(); return true; }
                    if (btnHelp.contains(x, y)) { state = HELP; tone(660, 70); return true; }
                } else if (state == HELP) {
                    if (btnBack.contains(x, y)) { state = MENU; tone(660, 70); return true; }
                } else if (state == PLAY) {
                    if (btnPause.contains(x, y)) { state = PAUSE; tone(520, 70); return true; }
                    if (btnSound.contains(x, y)) {
                        soundOn = !soundOn;
                        prefs.edit().putBoolean("sound", soundOn).apply();
                        if (soundOn) tone(880, 80);
                        return true;
                    }
                    dragging = true; dragOffset = basketTarget - x;
                    basketTarget = clamp(x + dragOffset, 95, W - 95);
                    return true;
                } else if (state == PAUSE) {
                    if (btnResume.contains(x, y)) { state = PLAY; return true; }
                    if (btnRestart.contains(x, y)) { startGame(); return true; }
                    if (btnQuit.contains(x, y)) { state = MENU; fruits.clear(); return true; }
                } else if (state == OVER) {
                    if (btnAgain.contains(x, y)) { startGame(); return true; }
                    if (btnMenu.contains(x, y)) { state = MENU; fruits.clear(); return true; }
                }
            } else if (a == MotionEvent.ACTION_MOVE && state == PLAY && dragging) {
                basketTarget = clamp(x + dragOffset, 95, W - 95);
                return true;
            } else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) {
                dragging = false;
            }
            return true;
        }

        private void tone(int freq, int ms) { if (soundOn) sound.tone(freq, ms); }
    }
}
