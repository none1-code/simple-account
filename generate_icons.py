from PIL import Image
import os

# 源图片路径
source_image = r"E:\Android_program\simple accounting book\app\src\main\res\drawable\1.jpg"
res_path = r"E:\Android_program\simple accounting book\app\src\main\res"

# 定义不同尺寸
sizes = {
    "mipmap-mdpi": 48,
    "mipmap-hdpi": 72,
    "mipmap-xhdpi": 96,
    "mipmap-xxhdpi": 144,
    "mipmap-xxxhdpi": 192
}

# 打开源图片
img = Image.open(source_image)

# 为每个尺寸生成图标
for folder_name, size in sizes.items():
    output_path = os.path.join(res_path, folder_name)
    
    # 调整大小（正方形）
    resized_img = img.resize((size, size), Image.LANCZOS)
    
    # 保存 ic_launcher.png
    launcher_path = os.path.join(output_path, "ic_launcher.png")
    resized_img.save(launcher_path, "PNG")
    print(f"已生成: {launcher_path}")
    
    # 创建圆形版本 ic_launcher_round.png
    round_img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    mask = Image.new("L", (size, size), 0)
    from PIL import ImageDraw
    draw = ImageDraw.Draw(mask)
    draw.ellipse((0, 0, size, size), fill=255)
    
    round_img.paste(resized_img.convert("RGBA"), (0, 0), mask)
    round_path = os.path.join(output_path, "ic_launcher_round.png")
    round_img.save(round_path, "PNG")
    print(f"已生成: {round_path}")

print("\n✅ 所有图标生成完成！")
