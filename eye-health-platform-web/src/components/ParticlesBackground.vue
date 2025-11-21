<template>
  <canvas ref="canvasRef" class="particles-canvas"></canvas>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'

const canvasRef = ref(null)
let animationId = null
let particles = []
let mouseX = 0
let mouseY = 0
let mouseRadius = 0
let isMouseMoving = false
let mouseMoveTimer = null

// 护眼绿色主题配色 - 多层渐变
const eyeHealthColors = [
  { r: 74, g: 222, b: 128, name: 'primary' },    // 主绿色
  { r: 34, g: 197, b: 94, name: 'dark' },        // 深绿色
  { r: 134, g: 239, b: 172, name: 'light' },     // 浅绿色
  { r: 52, g: 211, b: 153, name: 'accent' },     // 青绿色
  { r: 16, g: 185, b: 129, name: 'emerald' },    // 翠绿色
  { r: 110, g: 231, b: 183, name: 'mint' }       // 薄荷绿
]

// 粒子类
class Particle {
  constructor(x, y, type = 'normal') {
    this.x = x
    this.y = y
    this.type = type // 'normal', 'glow', 'trail'
    this.radius = type === 'glow' ? Math.random() * 4 + 2 : Math.random() * 2.5 + 0.8
    this.baseRadius = this.radius
    
    // 速度向量
    this.vx = (Math.random() - 0.5) * 0.5
    this.vy = (Math.random() - 0.5) * 0.5
    
    // 颜色
    const colorIndex = Math.floor(Math.random() * eyeHealthColors.length)
    this.color = eyeHealthColors[colorIndex]
    this.opacity = type === 'glow' ? Math.random() * 0.6 + 0.4 : Math.random() * 0.5 + 0.2
    this.baseOpacity = this.opacity
    
    // 动画参数
    this.pulse = Math.random() * Math.PI * 2
    this.pulseSpeed = Math.random() * 0.02 + 0.01
    this.rotation = Math.random() * Math.PI * 2
    this.rotationSpeed = (Math.random() - 0.5) * 0.02
    
    // 轨迹效果
    this.trail = []
    this.maxTrailLength = type === 'trail' ? 10 : 5
    
    // 鼠标交互相关
    this.distanceToMouse = 0
    this.angleToMouse = 0
  }
  
  update(ctx, canvas) {
    // 鼠标交互效果
    const dx = mouseX - this.x
    const dy = mouseY - this.y
    const distance = Math.sqrt(dx * dx + dy * dy)
    this.distanceToMouse = distance
    
    if (distance < mouseRadius && isMouseMoving) {
      const force = (mouseRadius - distance) / mouseRadius
      const angle = Math.atan2(dy, dx)
      
      // 排斥效果
      this.vx -= Math.cos(angle) * force * 0.05
      this.vy -= Math.sin(angle) * force * 0.05
      
      // 增大粒子
      this.radius = this.baseRadius + force * 2
      this.opacity = Math.min(1, this.baseOpacity + force * 0.5)
    } else {
      // 恢复原始大小
      this.radius += (this.baseRadius - this.radius) * 0.1
      this.opacity += (this.baseOpacity - this.opacity) * 0.1
    }
    
    // 脉冲效果
    this.pulse += this.pulseSpeed
    const pulseFactor = Math.sin(this.pulse) * 0.3 + 1
    
    // 更新位置
    this.x += this.vx * pulseFactor
    this.y += this.vy * pulseFactor
    
    // 边界检测和反弹
    if (this.x < 0 || this.x > canvas.width) {
      this.vx *= -1
      this.x = Math.max(0, Math.min(canvas.width, this.x))
    }
    if (this.y < 0 || this.y > canvas.height) {
      this.vy *= -1
      this.y = Math.max(0, Math.min(canvas.height, this.y))
    }
    
    // 添加速度衰减（模拟阻力）
    this.vx *= 0.99
    this.vy *= 0.99
    
    // 更新轨迹
    this.trail.push({ x: this.x, y: this.y })
    if (this.trail.length > this.maxTrailLength) {
      this.trail.shift()
    }
    
    // 更新旋转
    this.rotation += this.rotationSpeed
  }
  
  draw(ctx) {
    // 绘制轨迹
    if (this.trail.length > 1) {
      ctx.beginPath()
      ctx.moveTo(this.trail[0].x, this.trail[0].y)
      for (let i = 1; i < this.trail.length; i++) {
        const point = this.trail[i]
        const alpha = (i / this.trail.length) * this.opacity * 0.3
        ctx.lineTo(point.x, point.y)
        ctx.strokeStyle = `rgba(${this.color.r}, ${this.color.g}, ${this.color.b}, ${alpha})`
        ctx.lineWidth = 1
        ctx.stroke()
      }
    }
    
    // 绘制光晕（多层）
    const glowLayers = 3
    for (let i = glowLayers; i > 0; i--) {
      const glowRadius = this.radius * (i + 1) * 1.5
      const glowAlpha = (this.opacity / glowLayers) * (1 - i / glowLayers) * 0.4
      
      const glowGradient = ctx.createRadialGradient(
        this.x, this.y, 0,
        this.x, this.y, glowRadius
      )
      glowGradient.addColorStop(0, `rgba(${this.color.r}, ${this.color.g}, ${this.color.b}, ${glowAlpha})`)
      glowGradient.addColorStop(0.5, `rgba(${this.color.r}, ${this.color.g}, ${this.color.b}, ${glowAlpha * 0.5})`)
      glowGradient.addColorStop(1, 'transparent')
      
      ctx.fillStyle = glowGradient
      ctx.beginPath()
      ctx.arc(this.x, this.y, glowRadius, 0, Math.PI * 2)
      ctx.fill()
    }
    
    // 绘制粒子本体
    const pulseSize = this.radius * (Math.sin(this.pulse) * 0.2 + 1)
    
    // 外圈光晕
    const outerGradient = ctx.createRadialGradient(
      this.x, this.y, 0,
      this.x, this.y, pulseSize * 2
    )
    outerGradient.addColorStop(0, `rgba(${this.color.r}, ${this.color.g}, ${this.color.b}, ${this.opacity})`)
    outerGradient.addColorStop(0.6, `rgba(${this.color.r}, ${this.color.g}, ${this.color.b}, ${this.opacity * 0.6})`)
    outerGradient.addColorStop(1, 'transparent')
    
    ctx.fillStyle = outerGradient
    ctx.beginPath()
    ctx.arc(this.x, this.y, pulseSize * 2, 0, Math.PI * 2)
    ctx.fill()
    
    // 内核
    ctx.fillStyle = `rgba(${this.color.r}, ${this.color.g}, ${this.color.b}, ${this.opacity})`
    ctx.beginPath()
    ctx.arc(this.x, this.y, pulseSize, 0, Math.PI * 2)
    ctx.fill()
    
    // 高光点
    if (this.type === 'glow') {
      ctx.fillStyle = `rgba(255, 255, 255, ${this.opacity * 0.8})`
      ctx.beginPath()
      ctx.arc(this.x - pulseSize * 0.3, this.y - pulseSize * 0.3, pulseSize * 0.3, 0, Math.PI * 2)
      ctx.fill()
    }
  }
}

// 创建眼睛形状的粒子分布（呼应眼健康主题）
const createEyeShapeParticles = (canvas, count) => {
  const particles = []
  const centerX = canvas.width / 2
  const centerY = canvas.height / 2
  
  for (let i = 0; i < count; i++) {
    // 创建椭圆形分布（眼睛形状）
    const angle = (i / count) * Math.PI * 2
    const radiusX = canvas.width * 0.4 + Math.random() * canvas.width * 0.1
    const radiusY = canvas.height * 0.2 + Math.random() * canvas.height * 0.1
    
    const x = centerX + Math.cos(angle) * radiusX + (Math.random() - 0.5) * 100
    const y = centerY + Math.sin(angle) * radiusY + (Math.random() - 0.5) * 100
    
    const type = i % 10 === 0 ? 'glow' : (i % 7 === 0 ? 'trail' : 'normal')
    particles.push(new Particle(x, y, type))
  }
  
  return particles
}

const initParticles = () => {
  const canvas = canvasRef.value
  if (!canvas) return
  
  canvas.width = window.innerWidth
  canvas.height = window.innerHeight
  
  // 根据屏幕大小调整粒子数量
  const particleCount = Math.floor((window.innerWidth * window.innerHeight) / 8000)
  
  // 创建多种类型的粒子
  particles = []
  
  // 眼睛形状分布的核心粒子
  const eyeParticles = createEyeShapeParticles(canvas, Math.floor(particleCount * 0.3))
  particles.push(...eyeParticles)
  
  // 随机分布的粒子
  for (let i = 0; i < particleCount * 0.7; i++) {
    const x = Math.random() * canvas.width
    const y = Math.random() * canvas.height
    const type = i % 15 === 0 ? 'glow' : (i % 10 === 0 ? 'trail' : 'normal')
    particles.push(new Particle(x, y, type))
  }
}

const drawParticles = () => {
  const canvas = canvasRef.value
  const ctx = canvas.getContext('2d')
  
  if (!ctx) return
  
  // 创建渐变背景（模拟眼睛的深度感）
  const gradient = ctx.createRadialGradient(
    canvas.width / 2, canvas.height / 2, 0,
    canvas.width / 2, canvas.height / 2, Math.max(canvas.width, canvas.height) / 2
  )
  gradient.addColorStop(0, 'rgba(10, 14, 26, 0.98)')
  gradient.addColorStop(0.3, 'rgba(18, 24, 40, 0.95)')
  gradient.addColorStop(0.6, 'rgba(26, 33, 50, 0.92)')
  gradient.addColorStop(1, 'rgba(10, 14, 26, 0.98)')
  
  ctx.fillStyle = gradient
  ctx.fillRect(0, 0, canvas.width, canvas.height)
  
  // 绘制粒子之间的连线（形成动态网络）
  for (let i = 0; i < particles.length; i++) {
    const p1 = particles[i]
    
    // 只连接附近的粒子
    for (let j = i + 1; j < particles.length; j++) {
      const p2 = particles[j]
      const dx = p1.x - p2.x
      const dy = p1.y - p2.y
      const distance = Math.sqrt(dx * dx + dy * dy)
      
      if (distance < 150) {
        const opacity = (1 - distance / 150) * 0.2
        const lineGradient = ctx.createLinearGradient(p1.x, p1.y, p2.x, p2.y)
        
        // 根据距离动态调整颜色
        const color1 = p1.color
        const color2 = p2.color
        
        lineGradient.addColorStop(0, `rgba(${color1.r}, ${color1.g}, ${color1.b}, ${opacity})`)
        lineGradient.addColorStop(0.5, `rgba(${(color1.r + color2.r) / 2}, ${(color1.g + color2.g) / 2}, ${(color1.b + color2.b) / 2}, ${opacity * 0.8})`)
        lineGradient.addColorStop(1, `rgba(${color2.r}, ${color2.g}, ${color2.b}, ${opacity})`)
        
        ctx.strokeStyle = lineGradient
        ctx.lineWidth = 0.8
        ctx.beginPath()
        ctx.moveTo(p1.x, p1.y)
        ctx.lineTo(p2.x, p2.y)
        ctx.stroke()
      }
    }
  }
  
  // 更新和绘制粒子
  for (let i = 0; i < particles.length; i++) {
    particles[i].update(ctx, canvas)
    particles[i].draw(ctx)
  }
  
  // 鼠标光晕效果
  if (isMouseMoving && mouseRadius > 0) {
    const mouseGradient = ctx.createRadialGradient(
      mouseX, mouseY, 0,
      mouseX, mouseY, mouseRadius
    )
    mouseGradient.addColorStop(0, 'rgba(74, 222, 128, 0.3)')
    mouseGradient.addColorStop(0.5, 'rgba(74, 222, 128, 0.1)')
    mouseGradient.addColorStop(1, 'transparent')
    
    ctx.fillStyle = mouseGradient
    ctx.beginPath()
    ctx.arc(mouseX, mouseY, mouseRadius, 0, Math.PI * 2)
    ctx.fill()
  }
  
  animationId = requestAnimationFrame(drawParticles)
}

const handleResize = () => {
  initParticles()
}

const handleMouseMove = (e) => {
  mouseX = e.clientX
  mouseY = e.clientY
  mouseRadius = 150
  isMouseMoving = true
  
  // 清除之前的定时器
  if (mouseMoveTimer) {
    clearTimeout(mouseMoveTimer)
  }
  
  // 鼠标停止移动后逐渐减小影响范围
  mouseMoveTimer = setTimeout(() => {
    isMouseMoving = false
    const shrinkInterval = setInterval(() => {
      mouseRadius -= 5
      if (mouseRadius <= 0) {
        mouseRadius = 0
        clearInterval(shrinkInterval)
      }
    }, 16)
  }, 500)
}

const handleMouseLeave = () => {
  isMouseMoving = false
  mouseRadius = 0
  if (mouseMoveTimer) {
    clearTimeout(mouseMoveTimer)
  }
}

onMounted(() => {
  initParticles()
  drawParticles()
  window.addEventListener('resize', handleResize)
  window.addEventListener('mousemove', handleMouseMove)
  window.addEventListener('mouseleave', handleMouseLeave)
})

onBeforeUnmount(() => {
  if (animationId) {
    cancelAnimationFrame(animationId)
  }
  if (mouseMoveTimer) {
    clearTimeout(mouseMoveTimer)
  }
  window.removeEventListener('resize', handleResize)
  window.removeEventListener('mousemove', handleMouseMove)
  window.removeEventListener('mouseleave', handleMouseLeave)
})
</script>

<style scoped>
.particles-canvas {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 0;
  pointer-events: none;
  opacity: 0.85;
}
</style>