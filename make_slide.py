from pptx import Presentation
from pptx.util import Inches, Pt
from pptx.dml.color import RGBColor
from pptx.enum.text import PP_ALIGN
from pptx.enum.shapes import MSO_SHAPE
import os
OUT=os.path.expanduser("~/workspace/catch-the-fruit/Bao-cao-ket-mon-Hung-Trai-Cay-Truong-Cong-Huy.pptx")
BG=RGBColor(0xFB,0xF7,0xEC); GOLD=RGBColor(0x2E,0x7D,0x32); WHITE=RGBColor(0x33,0x33,0x2E); MUTED=RGBColor(0x77,0x77,0x6E)
prs=Presentation(); prs.slide_width=Inches(13.333); prs.slide_height=Inches(7.5); BLANK=prs.slide_layouts[6]
def slide(title,kicker):
    s=prs.slides.add_slide(BLANK)
    r=s.shapes.add_shape(MSO_SHAPE.RECTANGLE,0,0,prs.slide_width,prs.slide_height)
    r.fill.solid(); r.fill.fore_color.rgb=BG; r.line.fill.background()
    tb=s.shapes.add_textbox(Inches(.6),Inches(.35),Inches(12),Inches(.4)); p=tb.text_frame.paragraphs[0]
    p.text=kicker; p.font.size=Pt(13); p.font.color.rgb=GOLD; p.font.bold=True
    tb=s.shapes.add_textbox(Inches(.6),Inches(.7),Inches(12.1),Inches(.9)); p=tb.text_frame.paragraphs[0]
    p.text=title; p.font.size=Pt(34); p.font.color.rgb=WHITE; p.font.bold=True
    bar=s.shapes.add_shape(MSO_SHAPE.RECTANGLE,Inches(.62),Inches(1.52),Inches(1.4),Inches(.06))
    bar.fill.solid(); bar.fill.fore_color.rgb=GOLD; bar.line.fill.background()
    return s
def bullets(s,items,x=.7,y=1.95,w=11.9,size=21,gap=12):
    tb=s.shapes.add_textbox(Inches(x),Inches(y),Inches(w),Inches(5.2)); tf=tb.text_frame; tf.word_wrap=True
    for i,(h,rest) in enumerate(items):
        p=tf.paragraphs[0] if i==0 else tf.add_paragraph(); p.space_after=Pt(gap); p.line_spacing=1.12
        r=p.add_run(); r.text="▸ "+h; r.font.size=Pt(size); r.font.color.rgb=GOLD; r.font.bold=True
        if rest:
            r2=p.add_run(); r2.text=rest; r2.font.size=Pt(size); r2.font.color.rgb=WHITE
def notes(s,t): s.notes_slide.notes_text_frame.text=t
def cap(s,t,x,y,w):
    tb=s.shapes.add_textbox(Inches(x),Inches(y),Inches(w),Inches(.4)); p=tb.text_frame.paragraphs[0]
    p.text=t; p.alignment=PP_ALIGN.CENTER; p.font.size=Pt(13); p.font.color.rgb=MUTED; p.font.italic=True

#1 title
s=prs.slides.add_slide(BLANK)
r=s.shapes.add_shape(MSO_SHAPE.RECTANGLE,0,0,prs.slide_width,prs.slide_height); r.fill.solid(); r.fill.fore_color.rgb=BG; r.line.fill.background()
s.shapes.add_picture("/tmp/fruitshots/menu.jpg",Inches(8.6),Inches(.35),height=Inches(6.8))
tb=s.shapes.add_textbox(Inches(.7),Inches(1.5),Inches(7.6),Inches(2.2)); tf=tb.text_frame; tf.word_wrap=True
p=tf.paragraphs[0]; p.text="HỨNG TRÁI CÂY"; p.font.size=Pt(54); p.font.color.rgb=WHITE; p.font.bold=True
p=tf.add_paragraph(); p.text="Catch the Fruit — game mobile 2D"; p.font.size=Pt(26); p.font.color.rgb=GOLD
p=tf.add_paragraph(); p.text="Báo cáo kết thúc môn"; p.font.size=Pt(24); p.font.color.rgb=WHITE
tb=s.shapes.add_textbox(Inches(.7),Inches(5.4),Inches(7.6),Inches(1)); p=tb.text_frame.paragraphs[0]
p.text="Trương Công Huy  •  VTC Academy"; p.font.size=Pt(22); p.font.color.rgb=WHITE
notes(s,"Kính chào thầy và các bạn. Em là Trương Công Huy. Sản phẩm kết môn của em là Hứng Trái Cây — Catch the Fruit, game mobile 2D đúng đề tài thầy gợi ý. Em sẽ trình bày nội dung đã học, cách áp dụng vào game, gameplay, build APK và kiểm thử.")
#2 overview
s=slide("Sản phẩm của em","TỔNG QUAN")
bullets(s,[("Thể loại: ","game hứng trái cây 2D trên điện thoại, màn hình dọc, chơi một tay bằng cảm ứng."),
("Mục tiêu: ","kéo giỏ hứng trái cây rơi, chơi đến khi hết mạng để ghi điểm cao nhất."),
("Hoàn chỉnh khép kín: ","menu → hướng dẫn → chơi → tạm dừng → kết thúc → chơi lại, có lưu điểm cao."),
("Công nghệ: ","Unity + C#, scene Main, script GameManager/BasketController/Fruit/SoundManager, Rigidbody2D + Collider2D, Canvas UI."),
("Nộp kèm: ","link repo Git chứa project Unity, slide báo cáo và APK cài trực tiếp trên Android.")])
notes(s,"Game nhỏ nhưng hoàn chỉnh trọn vòng đời: có menu, hướng dẫn, gameplay, tạm dừng, màn hình kết thúc và lưu điểm cao. Người chơi kéo giỏ hứng trái đến khi hết 3 mạng.")
#3 lessons
s=slide("Nội dung đã học trong môn (28 bài)","KIẾN THỨC NỀN TẢNG")
bullets(s,[("Bài 01–06 · Lập trình C#: ","Intro, Game Overview, C# cơ bản và OOP."),
("Bài 07–16 · Unity core: ","Introduction Unity, Tools, Scene, UI, Script, Sprite & Renderer, Prefab, GameOptions."),
("Bài 17–23 · Gameplay: ","Animation, GamePlay, Camera, Touch in Unity, Physics 2D, các bài Practice."),
("Bài 24–28 · Hoàn thiện: ","Review UI, Sound, Unity AdsMob, Deploy Store, Summary The Course.")],size=20,gap=14)
notes(s,"Môn gồm 28 bài chia 4 chặng: C# và OOP; Unity core; gameplay gồm animation, camera, touch, physics 2D; cuối cùng UI, sound, AdsMob, deploy và tổng kết. Phụ lục cuối slide có danh sách đầy đủ.")
#4 mapping
s=slide("Áp dụng kiến thức vào game","TỪ BÀI HỌC ĐẾN SẢN PHẨM")
bullets(s,[("OOP & Script (03–06, 12): ","mỗi trái cây/bom/vật phẩm là một đối tượng có vị trí, vận tốc, điểm số; quản lý trạng thái game Menu/Chơi/Tạm dừng/Kết thúc."),
("Scene / Sprite / Prefab (10, 14, 15): ","các màn hình game, sprite trái cây – giỏ – nền vườn, mẫu đối tượng rơi tái sử dụng liên tục."),
("Touch / Physics 2D / Camera (20–22): ","kéo giỏ theo ngón tay, trái rơi có trọng lực và va chạm với giỏ/mặt đất, khung hình dọc cố định vừa màn hình."),
("Animation / UI / Sound (17, 24, 25): ","trái xoay khi rơi, giỏ nghiêng theo hướng kéo, hiệu ứng hạt và chữ điểm bay; HUD điểm/thời gian/mạng; âm thanh khi hứng, nổ bom, kết thúc."),
("Deploy (27): ","build APK Android cài và chơi trực tiếp trên điện thoại.")],size=18,gap=10)
notes(s,"Mỗi nhóm bài đều có chỗ áp dụng cụ thể: OOP cho đối tượng và trạng thái game, sprite/prefab cho trái cây rơi, touch và physics 2D cho điều khiển và va chạm, animation/UI/sound cho trải nghiệm, và deploy để build APK.")
#5 gameplay rules
s=slide("Luật chơi & hệ thống điểm","GAMEPLAY")
bullets(s,[("Trái cây: ","Táo/Cam 10 điểm, Chuối/Dâu 15, Nho 20, Dưa hấu 30, Táo vàng 50."),
("Combo: ","hứng liên tiếp không rơi để nhân điểm, tối đa x5."),
("Nguy hiểm: ","hứng bom mất 1 mạng; làm rơi trái cây cũng mất 1 mạng. Có 3 mạng."),
("Vật phẩm hỗ trợ: ","Tim +1 mạng, Sao vàng nhân đôi điểm 10 giây."),
("Độ khó tăng dần: ","điểm càng cao cấp càng cao (400 điểm/cấp), trái rơi càng nhanh và dày hơn."),
("Rank theo điểm: ","Đồng → Bạc 500 → Vàng 1200 → Bạch Kim 2200 → Kim Cương 3500 → Cao Thủ 5000 → Thách Đấu 7000, có thanh tiến trình lên rank.")])
notes(s,"Luật chơi đơn giản nhưng có chiều sâu: 6 loại trái điểm khác nhau, combo nhân điểm tới x5, bom và rơi trái làm mất mạng, tim và sao x2 hỗ trợ, độ khó tăng theo điểm.")
#6 screenshots
s=slide("Hình ảnh chơi game trên mobile","GAMEPLAY")
for name,cp,x in [("menu.jpg","Menu chính",1.1),("gameplay.jpg","Đang chơi: HUD, combo, bom",4.95),("gameover.jpg","Kết thúc & điểm cao",8.8)]:
    s.shapes.add_picture("/tmp/fruitshots/"+name,Inches(x),Inches(1.8),height=Inches(4.7))
    cap(s,cp,x-.3,6.6,3.3)
notes(s,"Ba màn hình chính của game trên điện thoại: menu, gameplay với HUD điểm, thời gian, mạng, combo, và màn hình kết thúc hiện điểm cùng kỷ lục. Em có APK để thầy cài chơi thử trực tiếp.")
#7 controls/tech
s=slide("Điều khiển, hiệu ứng & âm thanh","TRẢI NGHIỆM MOBILE")
bullets(s,[("Điều khiển cảm ứng: ","kéo ngón tay, giỏ bám theo mượt và nghiêng theo hướng di chuyển; nút tạm dừng và bật/tắt âm thanh."),
("Hiệu ứng: ","hạt màu khi hứng trái, nổ khi chạm bom, rung màn hình, chữ điểm bay lên, giỏ nảy khi hứng."),
("Âm thanh: ","nhạc sảnh ở menu, nhạc trong trận nhẹ nhàng; tiếng hứng trái cao dần theo combo, bom, tim, sao x2, lên cấp."),
("Lưu trữ: ","điểm cao nhất và cài đặt âm thanh được lưu trên máy.")],size=20)
notes(s,"Phần trải nghiệm mobile gồm điều khiển kéo mượt, hiệu ứng hạt, rung khi nổ bom, âm thanh phản hồi theo hành động và lưu điểm cao trên máy.")
#8 build test
s=slide("Build APK & kiểm thử","DEPLOY")
bullets(s,[("APK bản nộp: ","Hung-Trai-Cay-CatchTheFruit.apk, cài trực tiếp trên Android (từ Android 8.0), màn hình dọc."),
("Đã kiểm tra: ","biên dịch, đóng gói, ký APK và xác minh chữ ký; rà soát toàn bộ luồng Menu → Chơi → Tạm dừng → Kết thúc → Chơi lại."),
("Kiểm thử chơi tay: ","nút bấm, kéo giỏ, hứng/rơi trái, bom, tim, sao x2, lên cấp, hết mạng, lưu điểm cao."),
("Repo Git: ","source code kèm hướng dẫn build để thầy kiểm tra.")],size=20)
notes(s,"Theo bài Deploy Store em build APK hoàn chỉnh, đã ký và xác minh. Em kiểm thử toàn bộ luồng chơi: nút bấm, điều khiển, các loại vật phẩm, điều kiện thắng thua và lưu điểm.")
#9 limitations
s=slide("Hạn chế & hướng phát triển","ĐÁNH GIÁ THẬT")
bullets(s,[("Chưa tích hợp AdsMob (Bài 26) ","và chưa phát hành lên store — mới dừng ở APK cài trực tiếp."),
("Hướng phát triển: ","thêm chế độ chơi, bảng xếp hạng online, vật phẩm mới, quảng cáo và phát hành store."),
("Bài học rút ra: ","game hoàn chỉnh cần khép kín vòng đời sản phẩm và kiểm thử trên thiết bị thật, dù quy mô nhỏ.")],size=21,gap=16)
notes(s,"Hạn chế em nói rõ: chưa AdsMob, chưa lên store, chưa online. Hướng phát triển là thêm chế độ, bảng xếp hạng, quảng cáo và phát hành. Bài học lớn nhất là làm sản phẩm khép kín và test trên máy thật.")
#10 conclusion
s=slide("Kết luận","TỔNG KẾT")
bullets(s,[("Đã vận dụng ","kiến thức toàn môn vào một game mobile hoàn chỉnh, chơi được thật."),
("Sản phẩm nộp kèm: ","repo github.com/toanganit/hung-trai-cay, slide báo cáo và APK."),
("Em cảm ơn thầy ","và các bạn đã lắng nghe. Em sẵn sàng demo trực tiếp và trả lời câu hỏi.")],size=22,gap=16)
notes(s,"Kết luận: sản phẩm vận dụng kiến thức toàn môn và có APK chạy thật. Em cảm ơn thầy và các bạn, xin phép demo trực tiếp trên điện thoại.")
#11 appendix
s=slide("Phụ lục: danh sách 28 bài đã học","PHỤ LỤC")
lessons=["01 Intro","02 Game Overview & Fake Programming","03 Programming with C# (1)","04 Programming with C# (2)","05 OOP with C# (1)","06 OOP with C# (2)","07 Introduction Unity","08 Tools","09 Game 4 In a Row & Target To Do","10 Scene","11 UI Unity","12 Script Unity","13 Practice 1","14 Sprite and Renderer","15 Prefab","16 GameOptions Unity","17 Animation (+ SelfStudy)","18 Practice 2","19 Reintroduce GamePlay","20 Camera","21 Touch in Unity","22 Physics 2D","23 Practice 3","24 Review UI","25 Sound","26 Unity AdsMob","27 Deploy Store","28 Summary The Course"]
for col in range(2):
    tb=s.shapes.add_textbox(Inches(.7+col*6.3),Inches(1.95),Inches(6.1),Inches(5.2)); tf=tb.text_frame; tf.word_wrap=True
    for i,name in enumerate(lessons[col*14:(col+1)*14]):
        p=tf.paragraphs[0] if i==0 else tf.add_paragraph(); p.space_after=Pt(7)
        r=p.add_run(); r.text="Lesson_"+name; r.font.size=Pt(17); r.font.color.rgb=WHITE
notes(s,"Phụ lục danh sách đầy đủ 28 bài theo đúng tên file slide của thầy.")
prs.save(OUT); print(OUT,os.path.getsize(OUT))
