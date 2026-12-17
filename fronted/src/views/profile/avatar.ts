import type { Avatar } from '@/api/personalInfo'

// 仅上传预览中显示的方形缩略图，原文件始终留在设备上。
export async function cropAvatar(file: File): Promise<Avatar> {
  if (!['image/jpeg', 'image/png', 'image/webp'].includes(file.type)) {
    throw new Error('请选择 JPG、PNG 或 WebP 图片。')
  }
  if (file.size > 5 * 1024 * 1024) throw new Error('图片太大，请选择 5 MB 以内的图片。')
  const image = await createImageBitmap(file, { imageOrientation: 'from-image' })
  try {
    const size = Math.min(image.width, image.height)
    const canvas = document.createElement('canvas')
    canvas.width = canvas.height = 320
    const context = canvas.getContext('2d')
    if (!context) throw new Error('无法预览这张图片。')
    context.fillStyle = '#eae5f7'
    context.fillRect(0, 0, 320, 320)
    context.drawImage(image, (image.width-size)/2, (image.height-size)/2, size, size, 0, 0, 320, 320)
    return canvas.toDataURL('image/jpeg', 0.9) as Avatar
  } finally {
    image.close()
  }
}
