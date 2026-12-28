using UnityEngine;

// Dieu khien nhan vat bang cam ung / chuot (bai Touch in Unity):
// keo ngang de chay theo, chan buoc theo toc do bang cach nhun nhe.
public class BasketController : MonoBehaviour
{
    public bool canMove;
    float targetX;
    float bobPhase;
    float lastX;

    void Start() { targetX = transform.position.x; lastX = targetX; }

    void Update()
    {
        if (canMove)
        {
            Vector3? pointer = null;
            if (Input.touchCount > 0) pointer = Input.GetTouch(0).position;
            else if (Input.GetMouseButton(0)) pointer = Input.mousePosition;
            if (pointer.HasValue)
            {
                Vector3 world = Camera.main.ScreenToWorldPoint(pointer.Value);
                targetX = Mathf.Clamp(world.x, -3.1f, 3.1f);
            }
        }
        Vector3 pos = transform.position;
        pos.x = Mathf.Lerp(pos.x, targetX, 1f - Mathf.Exp(-14f * Time.deltaTime));
        float speed = Mathf.Abs(pos.x - lastX) / Mathf.Max(Time.deltaTime, 0.001f);
        lastX = pos.x;
        bobPhase += speed * Time.deltaTime * 2.2f;
        pos.y = -4.55f + Mathf.Abs(Mathf.Sin(bobPhase)) * Mathf.Min(0.09f, speed * 0.02f);
        transform.position = pos;
        // quay mat theo huong chay
        float dir = targetX - pos.x;
        if (Mathf.Abs(dir) > 0.05f)
            transform.localScale = new Vector3(dir > 0 ? 1f : -1f, 1f, 1f);
    }
}
