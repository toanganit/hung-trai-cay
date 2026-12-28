using UnityEngine;
using UnityEngine.UI;
using System.Collections.Generic;

// GameManager: quan ly trang thai game (menu / choi / tam dung / ket thuc),
// diem, combo, cap do, rank, sinh trai roi va giao dien UI.
// Logic: chi thua khi het mang, dong ho dem len thoi gian da choi,
// cu 400 diem len 1 cap, trai roi nhanh va day hon.
public class GameManager : MonoBehaviour
{
    enum State { Menu, Help, Play, Pause, Over }
    State state = State.Menu;

    static readonly int[] POINTS = { 10, 15, 20, 25, 30, 40, 50, 0, 0, 0 };
    static readonly int[] RANK_AT = { 0, 500, 1200, 2200, 3500, 5000, 7000 };
    static readonly string[] RANK_NAME =
        { "Đồng", "Bạc", "Vàng", "Bạch Kim", "Kim Cương", "Cao Thủ", "Thách Đấu" };
    static readonly Color[] RANK_COLOR = {
        new Color(0.69f,0.45f,0.25f), new Color(0.59f,0.63f,0.67f),
        new Color(0.91f,0.67f,0.12f), new Color(0.35f,0.75f,0.78f),
        new Color(0.27f,0.55f,0.92f), new Color(0.59f,0.31f,0.86f),
        new Color(0.88f,0.22f,0.22f) };

    int score, combo, bestCombo, lives, caughtCount, level, highScore, bestRankScore;
    float playTime, spawnTimer, starTimer, bannerTimer;
    bool newRecord;

    SoundManager sound;
    BasketController basket;
    List<GameObject> falling = new List<GameObject>();

    Text scoreText, timeText, livesText, levelText, rankText, comboText, bannerText;
    Text menuHighText, menuRankText, overScoreText, overRankText, overNextText, overStatsText;
    GameObject menuPanel, helpPanel, pausePanel, overPanel, hudRoot;
    Font font;

    void Awake()
    {
        Camera cam = Camera.main;
        cam.orthographic = true;
        cam.orthographicSize = 6.4f;
        cam.transform.position = new Vector3(0, 0, -10);
        cam.backgroundColor = new Color(0.62f, 0.83f, 0.95f);
        Screen.orientation = ScreenOrientation.Portrait;
        font = Resources.GetBuiltinResource<Font>("LegacyRuntime.ttf");
        if (font == null) font = Resources.GetBuiltinResource<Font>("Arial.ttf");
        sound = gameObject.AddComponent<SoundManager>();
        sound.soundOn = PlayerPrefs.GetInt("sound", 1) == 1;
        highScore = PlayerPrefs.GetInt("high", 0);
        bestRankScore = PlayerPrefs.GetInt("bestRank", 0);
        BuildBackground();
        BuildKid();
        BuildUI();
        ShowMenu();
    }

    // ---------- dung canh ----------
    GameObject RectSprite(string name, Color c, Vector3 pos, Vector3 scale, int order)
    {
        GameObject go = new GameObject(name);
        SpriteRenderer sr = go.AddComponent<SpriteRenderer>();
        sr.sprite = SpriteFactory.Rect(c);
        sr.sortingOrder = order;
        go.transform.position = pos;
        go.transform.localScale = scale; // sprite 8px @100ppu = 0.08 don vi
        return go;
    }

    void BuildBackground()
    {
        RectSprite("Sky", new Color(0.62f, 0.83f, 0.95f),
            new Vector3(0, 0, 5), new Vector3(95, 165, 1), -10);
        RectSprite("Grass", new Color(0.42f, 0.72f, 0.35f),
            new Vector3(0, -5.9f, 4), new Vector3(95, 14, 1), -9);
        // hang rao go
        for (int i = 0; i < 9; i++)
        {
            float x = -3.4f + i * 0.85f;
            float h = 0.85f + (i % 3) * 0.09f;
            RectSprite("Fence", new Color(0.72f, 0.55f, 0.36f),
                new Vector3(x, -5.15f + h / 2f, 3), new Vector3(2.2f, h / 0.08f, 1), -8);
        }
        RectSprite("FenceBar", new Color(0.64f, 0.47f, 0.30f),
            new Vector3(0, -4.85f, 3), new Vector3(95, 1.6f, 1), -7);
        // may
        float[,] clouds = { { -2.2f, 5.2f }, { 1.8f, 5.7f }, { 0.2f, 4.6f } };
        for (int i = 0; i < 3; i++)
        {
            GameObject cloud = new GameObject("Cloud");
            SpriteRenderer sr = cloud.AddComponent<SpriteRenderer>();
            sr.sprite = SpriteFactory.Fruit(0);
            sr.color = new Color(1, 1, 1, 0.85f);
            sr.sortingOrder = -9;
            cloud.transform.position = new Vector3(clouds[i, 0], clouds[i, 1], 4);
            cloud.transform.localScale = new Vector3(2.6f, 1.1f, 1);
        }
    }

    void BuildKid()
    {
        GameObject kid = new GameObject("Kid");
        SpriteRenderer sr = kid.AddComponent<SpriteRenderer>();
        sr.sprite = SpriteFactory.Kid();
        sr.sortingOrder = 5;
        kid.transform.position = new Vector3(0, -4.55f, 0);
        kid.transform.localScale = Vector3.one * 0.62f;
        basket = kid.AddComponent<BasketController>();
        // vung hung trai o mieng gio
        GameObject zone = new GameObject("BasketZone");
        zone.transform.SetParent(kid.transform);
        zone.transform.localPosition = new Vector3(0, 0.95f, 0);
        BoxCollider2D col = zone.AddComponent<BoxCollider2D>();
        col.isTrigger = true;
        col.size = new Vector2(1.7f, 0.55f);
        Rigidbody2D rb = zone.AddComponent<Rigidbody2D>();
        rb.bodyType = RigidbodyType2D.Kinematic;
    }

    // ---------- UI ----------
    Text MakeText(Transform parent, string content, int size, Color color,
                  Vector2 pos, TextAnchor anchor = TextAnchor.MiddleCenter)
    {
        GameObject go = new GameObject("Text");
        go.transform.SetParent(parent, false);
        Text t = go.AddComponent<Text>();
        t.font = font; t.text = content; t.fontSize = size; t.color = color;
        t.alignment = anchor; t.fontStyle = FontStyle.Bold;
        RectTransform rt = go.GetComponent<RectTransform>();
        rt.anchorMin = rt.anchorMax = new Vector2(0.5f, 0.5f);
        rt.anchoredPosition = pos;
        rt.sizeDelta = new Vector2(680, 90);
        return t;
    }

    Button MakeButton(Transform parent, string label, Color color, Vector2 pos,
                      UnityEngine.Events.UnityAction onClick)
    {
        GameObject go = new GameObject("Button_" + label);
        go.transform.SetParent(parent, false);
        Image img = go.AddComponent<Image>();
        img.color = color;
        Button btn = go.AddComponent<Button>();
        btn.onClick.AddListener(onClick);
        RectTransform rt = go.GetComponent<RectTransform>();
        rt.anchorMin = rt.anchorMax = new Vector2(0.5f, 0.5f);
        rt.anchoredPosition = pos;
        rt.sizeDelta = new Vector2(380, 104);
        MakeText(go.transform, label, 42, Color.white, Vector2.zero);
        return btn;
    }

    GameObject MakePanel(Transform parent)
    {
        GameObject panel = new GameObject("Panel");
        panel.transform.SetParent(parent, false);
        RectTransform rt = panel.AddComponent<RectTransform>();
        rt.anchorMin = Vector2.zero; rt.anchorMax = Vector2.one;
        rt.offsetMin = rt.offsetMax = Vector2.zero;
        return panel;
    }

    void BuildUI()
    {
        GameObject canvasGo = new GameObject("Canvas");
        Canvas canvas = canvasGo.AddComponent<Canvas>();
        canvas.renderMode = RenderMode.ScreenSpaceOverlay;
        CanvasScaler scaler = canvasGo.AddComponent<CanvasScaler>();
        scaler.uiScaleMode = CanvasScaler.ScaleMode.ScaleWithScreenSize;
        scaler.referenceResolution = new Vector2(720, 1280);
        canvasGo.AddComponent<GraphicRaycaster>();
        Transform root = canvasGo.transform;

        // HUD
        hudRoot = MakePanel(root);
        scoreText = MakeText(hudRoot.transform, "0", 56, new Color(0.14f, 0.43f, 0.18f),
            new Vector2(-190, 560), TextAnchor.MiddleLeft);
        timeText = MakeText(hudRoot.transform, "0:00", 40, new Color(0.35f, 0.28f, 0.16f),
            new Vector2(0, 560));
        levelText = MakeText(hudRoot.transform, "Cấp 1", 36, new Color(0.35f, 0.28f, 0.16f),
            new Vector2(230, 560), TextAnchor.MiddleRight);
        livesText = MakeText(hudRoot.transform, "Mạng: 3", 38, new Color(0.85f, 0.25f, 0.30f),
            new Vector2(-190, 500), TextAnchor.MiddleLeft);
        rankText = MakeText(hudRoot.transform, "Rank Đồng", 34, RANK_COLOR[0],
            new Vector2(-190, 448), TextAnchor.MiddleLeft);
        comboText = MakeText(hudRoot.transform, "", 40, new Color(0.90f, 0.45f, 0.10f),
            new Vector2(60, 448));
        bannerText = MakeText(hudRoot.transform, "", 54, new Color(0.90f, 0.45f, 0.10f),
            new Vector2(0, 300));
        MakeButton(hudRoot.transform, "II", new Color(0.55f, 0.45f, 0.32f),
            new Vector2(300, 448), PauseGame).GetComponent<RectTransform>().sizeDelta =
            new Vector2(84, 84);

        // Menu (sanh)
        menuPanel = MakePanel(root);
        MakeText(menuPanel.transform, "HỨNG TRÁI CÂY", 76, new Color(0.16f, 0.48f, 0.20f),
            new Vector2(0, 430));
        MakeText(menuPanel.transform, "Catch the Fruit", 40, new Color(0.45f, 0.38f, 0.25f),
            new Vector2(0, 355));
        menuRankText = MakeText(menuPanel.transform, "", 38, RANK_COLOR[0], new Vector2(0, 120));
        MakeButton(menuPanel.transform, "CHƠI", new Color(0.24f, 0.67f, 0.27f),
            new Vector2(0, -40), StartGame);
        MakeButton(menuPanel.transform, "HƯỚNG DẪN", new Color(0.85f, 0.60f, 0.20f),
            new Vector2(0, -185), () => { state = State.Help; RefreshPanels(); });
        MakeButton(menuPanel.transform, "ÂM THANH: BẬT/TẮT", new Color(0.47f, 0.51f, 0.55f),
            new Vector2(0, -330), ToggleSound);
        menuHighText = MakeText(menuPanel.transform, "", 36, new Color(0.35f, 0.28f, 0.16f),
            new Vector2(0, -450));
        MakeText(menuPanel.transform, "Trương Công Huy - VTC Academy", 30, Color.white,
            new Vector2(0, -590));

        // Huong dan
        helpPanel = MakePanel(root);
        MakeText(helpPanel.transform, "HƯỚNG DẪN", 56, new Color(0.16f, 0.48f, 0.20f),
            new Vector2(0, 470));
        MakeText(helpPanel.transform,
            "Kéo ngón tay để chạy hứng trái.\n\n" +
            "Trái thường 10-40 điểm, táo vàng 50.\n" +
            "Combo càng dài điểm nhân càng cao (tối đa x5).\n" +
            "Sao vàng nhân đôi điểm trong 10 giây.\n\n" +
            "Làm rơi trái hoặc hứng bom: mất 1 mạng.\n" +
            "Tim: thêm 1 mạng (tối đa 5).\n\n" +
            "Chỉ thua khi hết mạng. Điểm càng cao\n" +
            "cấp càng cao, trái rơi càng nhanh.\n" +
            "Leo rank: Đồng, Bạc, Vàng, Bạch Kim,\n" +
            "Kim Cương, Cao Thủ, Thách Đấu.",
            36, new Color(0.25f, 0.22f, 0.16f), new Vector2(0, 60))
            .GetComponent<RectTransform>().sizeDelta = new Vector2(660, 760);
        MakeButton(helpPanel.transform, "QUAY LẠI", new Color(0.47f, 0.51f, 0.55f),
            new Vector2(0, -470), ShowMenu);

        // Tam dung
        pausePanel = MakePanel(root);
        MakeText(pausePanel.transform, "TẠM DỪNG", 60, new Color(0.16f, 0.48f, 0.20f),
            new Vector2(0, 240));
        MakeButton(pausePanel.transform, "TIẾP TỤC", new Color(0.24f, 0.67f, 0.27f),
            new Vector2(0, 60), ResumeGame);
        MakeButton(pausePanel.transform, "VỀ MENU", new Color(0.47f, 0.51f, 0.55f),
            new Vector2(0, -85), ShowMenu);

        // Ket thuc
        overPanel = MakePanel(root);
        MakeText(overPanel.transform, "HẾT MẠNG!", 66, new Color(0.78f, 0.27f, 0.14f),
            new Vector2(0, 430));
        overScoreText = MakeText(overPanel.transform, "0", 96,
            new Color(0.14f, 0.43f, 0.18f), new Vector2(0, 300));
        overRankText = MakeText(overPanel.transform, "", 48, RANK_COLOR[0], new Vector2(0, 190));
        overNextText = MakeText(overPanel.transform, "", 34,
            new Color(0.35f, 0.30f, 0.22f), new Vector2(0, 120));
        overStatsText = MakeText(overPanel.transform, "", 34,
            new Color(0.27f, 0.24f, 0.18f), new Vector2(0, 30));
        MakeButton(overPanel.transform, "CHƠI LẠI", new Color(0.24f, 0.67f, 0.27f),
            new Vector2(0, -140), StartGame);
        MakeButton(overPanel.transform, "VỀ MENU", new Color(0.47f, 0.51f, 0.55f),
            new Vector2(0, -285), ShowMenu);
    }

    void RefreshPanels()
    {
        menuPanel.SetActive(state == State.Menu);
        helpPanel.SetActive(state == State.Help);
        pausePanel.SetActive(state == State.Pause);
        overPanel.SetActive(state == State.Over);
        hudRoot.SetActive(state == State.Play || state == State.Pause);
        basket.canMove = state == State.Play;
        sound.PlayMusic(state == State.Play ? 2 : state == State.Pause ? 0 : 1);
    }

    // ---------- luong game ----------
    void ShowMenu()
    {
        state = State.Menu;
        ClearFalling();
        menuHighText.text = "Điểm cao nhất: " + highScore;
        int idx = RankIndex(bestRankScore);
        menuRankText.text = "Rank cao nhất: " + RANK_NAME[idx];
        menuRankText.color = RANK_COLOR[idx];
        RefreshPanels();
    }

    void StartGame()
    {
        score = 0; combo = 0; bestCombo = 0; lives = 3;
        caughtCount = 0; level = 1; playTime = 0;
        spawnTimer = 0.4f; starTimer = 0; newRecord = false;
        ClearFalling();
        state = State.Play;
        Time.timeScale = 1f;
        RefreshPanels();
        UpdateHUD();
    }

    void PauseGame()
    {
        if (state != State.Play) return;
        state = State.Pause;
        Time.timeScale = 0f;
        RefreshPanels();
    }

    void ResumeGame()
    {
        if (state != State.Pause) return;
        state = State.Play;
        Time.timeScale = 1f;
        RefreshPanels();
    }

    void ToggleSound()
    {
        sound.soundOn = !sound.soundOn;
        PlayerPrefs.SetInt("sound", sound.soundOn ? 1 : 0);
        PlayerPrefs.Save();
        RefreshPanels();
    }

    void EndGame()
    {
        state = State.Over;
        if (score > highScore)
        {
            highScore = score; newRecord = true;
            PlayerPrefs.SetInt("high", highScore);
        }
        if (score > bestRankScore)
        {
            bestRankScore = score;
            PlayerPrefs.SetInt("bestRank", bestRankScore);
        }
        PlayerPrefs.Save();
        overScoreText.text = score.ToString();
        int idx = RankIndex(score);
        overRankText.text = "★ RANK " + RANK_NAME[idx].ToUpper() + " ★";
        overRankText.color = RANK_COLOR[idx];
        overNextText.text = idx < RANK_AT.Length - 1
            ? "Còn " + (RANK_AT[idx + 1] - score) + " điểm nữa lên rank " + RANK_NAME[idx + 1]
            : "Rank cao nhất của game!";
        overStatsText.text = (newRecord ? "KỶ LỤC MỚI!  " : "")
            + "Trái đã hứng: " + caughtCount + "  •  Combo x" + bestCombo + "  •  Cấp " + level;
        sound.Tone(392, 0.25f); sound.Tone(330, 0.25f); sound.Tone(262, 0.4f);
        RefreshPanels();
    }

    void ClearFalling()
    {
        foreach (GameObject go in falling) if (go != null) Destroy(go);
        falling.Clear();
    }

    int RankIndex(int sc)
    {
        int idx = 0;
        for (int i = 0; i < RANK_AT.Length; i++) if (sc >= RANK_AT[i]) idx = i;
        return idx;
    }

    void Update()
    {
        if (state != State.Play) return;
        playTime += Time.deltaTime;
        if (starTimer > 0) starTimer -= Time.deltaTime;
        if (bannerTimer > 0)
        {
            bannerTimer -= Time.deltaTime;
            if (bannerTimer <= 0) bannerText.text = "";
        }
        spawnTimer -= Time.deltaTime;
        if (spawnTimer <= 0)
        {
            SpawnFruit();
            spawnTimer = Mathf.Max(0.38f, 0.95f - level * 0.05f)
                * Random.Range(0.8f, 1.2f);
        }
        UpdateHUD();
    }

    void SpawnFruit()
    {
        int roll = Random.Range(0, 100);
        int type;
        if (roll < 62) type = Random.Range(0, 6);       // trai thuong
        else if (roll < 68) type = 6;                    // tao vang
        else if (roll < 82) type = 7;                    // bom
        else if (roll < 90) type = 8;                    // tim
        else type = 9;                                   // sao x2
        GameObject go = new GameObject("Fruit");
        SpriteRenderer sr = go.AddComponent<SpriteRenderer>();
        sr.sprite = SpriteFactory.Fruit(type);
        sr.sortingOrder = 4;
        go.transform.position = new Vector3(Random.Range(-3.1f, 3.1f), 6.9f, 0);
        go.transform.localScale = Vector3.one * 0.85f;
        Rigidbody2D rb = go.AddComponent<Rigidbody2D>();
        rb.gravityScale = 0.45f + level * 0.06f;
        rb.linearVelocity = new Vector2(0, -(1.1f + level * 0.16f));
        rb.angularVelocity = Random.Range(-90f, 90f);
        CircleCollider2D col = go.AddComponent<CircleCollider2D>();
        col.isTrigger = true;
        col.radius = 0.38f;
        Fruit fruit = go.AddComponent<Fruit>();
        fruit.type = type;
        fruit.points = POINTS[type];
        fruit.game = this;
        falling.Add(go);
    }

    public void OnFruitCaught(Fruit fruit)
    {
        if (state != State.Play) return;
        if (fruit.type == 7) // bom
        {
            lives--; combo = 0;
            sound.Tone(110, 0.35f, 0.5f);
            Handheld.Vibrate();
            if (lives <= 0) { EndGame(); return; }
        }
        else if (fruit.type == 8) // tim
        {
            lives = Mathf.Min(5, lives + 1);
            sound.Tone(880, 0.18f);
        }
        else if (fruit.type == 9) // sao x2
        {
            starTimer = 10f;
            sound.Tone(1046, 0.2f);
        }
        else
        {
            combo++;
            bestCombo = Mathf.Max(bestCombo, combo);
            caughtCount++;
            int mult = 1 + Mathf.Min(4, combo / 10);
            int gain = fruit.points * mult * (starTimer > 0 ? 2 : 1);
            score += gain;
            sound.Tone(520 + Mathf.Min(combo, 24) * 18, 0.12f);
            int newLevel = 1 + score / 400;
            if (newLevel > level)
            {
                level = newLevel;
                bannerText.text = "CẤP " + level + " - NHANH HƠN!";
                bannerTimer = 1.6f;
                sound.Tone(784, 0.22f);
            }
        }
        UpdateHUD();
    }

    public void OnFruitMissed(Fruit fruit)
    {
        if (state != State.Play) return;
        if (fruit.type <= 6) // roi trai thuong / tao vang
        {
            lives--; combo = 0;
            sound.Tone(196, 0.25f);
            if (lives <= 0) { EndGame(); return; }
        }
        UpdateHUD();
    }

    void UpdateHUD()
    {
        scoreText.text = score.ToString();
        int sec = (int)playTime;
        timeText.text = (sec / 60) + ":" + (sec % 60).ToString("00");
        livesText.text = "Mạng: " + lives;
        levelText.text = "Cấp " + level;
        int idx = RankIndex(score);
        rankText.text = "Rank " + RANK_NAME[idx];
        rankText.color = RANK_COLOR[idx];
        comboText.text = starTimer > 0
            ? "SAO x2 " + Mathf.CeilToInt(starTimer) + "s"
            : combo >= 5 ? "COMBO x" + combo : "";
    }

    void OnApplicationPause(bool paused)
    {
        if (paused && state == State.Play) PauseGame();
    }
}
