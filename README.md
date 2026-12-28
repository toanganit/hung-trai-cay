# Game Hứng Trái Cây

Bài kết môn Unity của em - Trương Công Huy, VTC Academy.
Thầy gợi ý làm catch the fruit trên mobile nên em làm game này.

## Cách chơi
Kéo tay qua lại cho nhân vật chạy hứng trái cây rơi xuống.
Hứng trúng được điểm, để rơi mất 1 mạng, có 3 mạng thôi.
Bom thì né ra, hứng trúng cũng mất mạng.
Tim là +1 mạng, sao vàng nhân đôi điểm 10 giây.
Cứ 400 điểm lên 1 cấp, cấp càng cao trái rơi càng nhanh.
Hứng liên tiếp được combo nhân điểm, tối đa x5.

Điểm xếp rank: Đồng, Bạc 500, Vàng 1200, Bạch Kim 2200,
Kim Cương 3500, Cao Thủ 5000, Thách Đấu 7000.
Có nhạc ở menu với trong game, bấm nút nốt nhạc để tắt.

## Mở project
Mở Unity Hub, Add project rồi chọn thư mục UnityProject.
Mở scene Assets/Scenes/Main.unity rồi bấm Play là chơi được.
Build APK thì File > Build Settings > Android > Build.

## Script chính
- GameManager.cs: điểm, mạng, combo, cấp, rank, sinh trái cây
- BasketController.cs: kéo tay điều khiển nhân vật
- Fruit.cs: trái rơi, va chạm với giỏ
- SoundManager.cs: nhạc với tiếng hiệu ứng
- SpriteFactory.cs: vẽ hình trái cây, nhân vật

## Ghi chú
Lúc đầu giỏ chạy theo tay bị giật nên em cho nó đuổi theo từ từ.
Bom ra nhiều quá chơi bực nên em giảm xuống còn khoảng 10%.
Chưa làm được: quảng cáo, bảng xếp hạng online, đưa lên store.
APK với slide em nộp kèm riêng ạ.
