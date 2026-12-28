using UnityEngine;

// Mot vat pham roi: dung Rigidbody2D + Collider2D trigger (bai Physics 2D).
// Cham gio thi GameManager xu ly diem/mang, roi xuong dat thi mat mang.
public class Fruit : MonoBehaviour
{
    public int type;          // 0-6 trai, 7 bom, 8 tim, 9 sao x2
    public int points;
    public GameManager game;
    bool resolved;

    void Update()
    {
        if (!resolved && transform.position.y < -5.9f)
        {
            resolved = true;
            game.OnFruitMissed(this);
            Destroy(gameObject);
        }
    }

    void OnTriggerEnter2D(Collider2D other)
    {
        if (resolved || !other.name == "BasketZone") return;
        resolved = true;
        game.OnFruitCaught(this);
        Destroy(gameObject);
    }
}
