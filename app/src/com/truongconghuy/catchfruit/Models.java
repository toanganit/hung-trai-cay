package com.truongconghuy.catchfruit;

// Cac doi tuong trong game. Em tach rieng file nay cho de tim,
// thay vi de tat ca trong MainActivity nhu luc moi lam.

class Fruit {
    float x, y;        // vi tri
    float vx, vy;      // van toc ngang / doc
    float rot, vr;     // goc xoay va toc do xoay
    float r;           // ban kinh de tinh va cham voi gio
    int type;          // 0 tao, 1 cam, 2 chuoi, 3 nho, 4 dua hau, 5 dau,
                       // 6 tao vang, 7 bom, 8 tim, 9 dong ho
}

class Particle {
    float x, y, vx, vy;
    float life, maxLife, r;
    int color;
}

class FloatText {
    float x, y, life;
    String text;
    int color;
}
