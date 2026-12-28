# Hứng Trái Cây (Catch the Fruit) - Trương Công Huy, VTC Academy

Game mobile màn hình dọc làm bằng **Unity + C#** cho buổi kết môn.
Project Unity nằm ở thư mục `UnityProject/`:

- `UnityProject/Assets/Scenes/Main.unity` - scene chính (Main Camera + GameManager)
- `UnityProject/Assets/Scripts/GameManager.cs` - trạng thái game, điểm, combo, cấp, rank, UI
- `UnityProject/Assets/Scripts/BasketController.cs` - kéo cảm ứng/chuột điều khiển nhân vật
- `UnityProject/Assets/Scripts/Fruit.cs` - trái rơi bằng Rigidbody2D + Collider2D trigger
- `UnityProject/Assets/Scripts/SoundManager.cs` - nhạc sảnh/nhạc trong trận + hiệu ứng tự tổng hợp
- `UnityProject/Assets/Scripts/SpriteFactory.cs` - vẽ sprite trái cây/nhân vật bằng Texture2D

Cách mở: Unity Hub -> Add project -> chọn thư mục `UnityProject` -> mở scene
`Assets/Scenes/Main.unity` -> bấm Play. Build APK: File -> Build Settings ->
Android -> Build. APK chơi ngay nộp kèm riêng qua Drive.

Thư mục `app/` là bản Android native viết thêm để chơi thử nhanh trên điện thoại
khi chưa build Unity, logic giống hệt bản Unity.

---
Game kết thúc môn của em — Trương Công Huy, VTC Academy.
Thầy gợi ý làm game catch the fruit trên mobile nên em làm theo đúng đề tài này.

Cách chơi: kéo ngón tay cho cậu bé chạy qua lại hứng trái cây rơi, chơi đến khi hết 3 mạng.
Táo/cam 10 điểm, chuối/dâu 15, nho 20, dưa hấu 30, táo vàng 50.
Hứng liên tiếp thì combo nhân điểm (tối đa x5). Né bom, đừng để rơi trái,
nhặt tim để +1 mạng, sao vàng để nhân đôi điểm trong 10 giây.
Điểm càng cao cấp càng cao (cứ 400 điểm lên 1 cấp), trái rơi càng nhanh và dày hơn.
Điểm mỗi ván xếp rank: Đồng, Bạc (500), Vàng (1200), Bạch Kim (2200),
Kim Cương (3500), Cao Thủ (5000), Thách Đấu (7000). Rank cao nhất được lưu lại.
Có nhạc sảnh ở menu và nhạc trong trận nhẹ nhàng, tắt/bật bằng nút nốt nhạc.

## File trong repo
- `app/src/.../MainActivity.java` — vòng lặp game, vẽ, chạm, tính điểm
- `app/src/.../Models.java` — trái cây, hạt hiệu ứng, chữ điểm bay
- `app/src/.../SoundManager.java` — âm thanh tự tổng hợp, không dùng file mp3
- APK build sẵn và slide báo cáo em nộp kèm riêng (Android 8.0+)

## Ghi chú lúc làm
- Ban đầu giỏ đi theo tay bị giật, em sửa bằng cách cho giỏ đuổi theo vị trí
  chạm dần dần thay vì nhảy thẳng tới, nhìn mượt hơn hẳn.
- Bom lúc đầu ra nhiều quá chơi rất ức chế, em giảm tỉ lệ xuống khoảng 10%.
- Nhân vật cầm giỏ vẽ sau cùng, chân bước theo tốc độ chạy của giỏ.
- Chưa làm: quảng cáo AdsMob, bảng xếp hạng online, đưa lên store.
