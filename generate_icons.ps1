# 生成应用图标脚本
$sourceImage = "E:\Android_program\simple accounting book\app\src\main\res\drawable\1.jpg"
$resPath = "E:\Android_program\simple accounting book\app\src\main\res"

# 定义不同尺寸
$sizes = @{
    "mipmap-mdpi" = 48
    "mipmap-hdpi" = 72
    "mipmap-xhdpi" = 96
    "mipmap-xxhdpi" = 144
    "mipmap-xxxhdpi" = 192
}

# 加载源图片
Add-Type -AssemblyName System.Drawing
$originalImage = [System.Drawing.Image]::FromFile($sourceImage)

# 为每个尺寸生成图标
foreach ($folder in $sizes.Keys) {
    $size = $sizes[$folder]
    $outputPath = Join-Path $resPath $folder
    
    # 创建新尺寸的位图
    $newImage = New-Object System.Drawing.Bitmap($size, $size)
    $graphics = [System.Drawing.Graphics]::FromImage($newImage)
    
    # 高质量缩放
    $graphics.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::HighQuality
    $graphics.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $graphics.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
    
    # 绘制缩放后的图片
    $graphics.DrawImage($originalImage, 0, 0, $size, $size)
    
    # 保存为 ic_launcher.png
    $launcherPath = Join-Path $outputPath "ic_launcher.png"
    $newImage.Save($launcherPath, [System.Drawing.Imaging.ImageFormat]::Png)
    Write-Host "已生成: $launcherPath"
    
    # 保存为 ic_launcher_round.png（圆形）
    $roundPath = Join-Path $outputPath "ic_launcher_round.png"
    
    # 创建圆形蒙版
    $roundImage = New-Object System.Drawing.Bitmap($size, $size)
    $roundGraphics = [System.Drawing.Graphics]::FromImage($roundImage)
    $roundGraphics.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::HighQuality
    
    # 创建圆形路径
    $path = New-Object System.Drawing.Drawing2D.GraphicsPath
    $path.AddEllipse(0, 0, $size, $size)
    $roundGraphics.SetClip($path)
    
    # 绘制图片到圆形区域
    $roundGraphics.DrawImage($newImage, 0, 0)
    $roundImage.Save($roundPath, [System.Drawing.Imaging.ImageFormat]::Png)
    Write-Host "已生成: $roundPath"
    
    # 释放资源
    $graphics.Dispose()
    $roundGraphics.Dispose()
    $newImage.Dispose()
    $roundImage.Dispose()
}

# 释放原始图片
$originalImage.Dispose()

Write-Host "`n✅ 所有图标生成完成！" -ForegroundColor Green
