import { useEffect, useRef } from 'react'
import { MultiPassRenderer, loadTextureFromURL, type ITextureHandle } from './GLUtils'
import { buildSmoothCorners } from './smoothShapeUtils'
import { buildRectangleContour, MAX_CONTOUR_POINTS, type RectangleGeometry } from './contourUtils'
import VertexShader from './shaders/vertex.glsl'
import FragmentBgShader from './shaders/fragment-bg.glsl'
import FragmentBgVblurShader from './shaders/fragment-bg-vblur.glsl'
import FragmentBgHblurShader from './shaders/fragment-bg-hblur.glsl'
import FragmentMainShader from './shaders/fragment-main.glsl'

// 高斯核：与原仓库 utils/index.ts 的实现一致。
function computeGaussianKernelByRadius(radius: number): number[] {
  if (radius <= 0) return [1]
  const sigma = radius / 3.0
  const kernel: number[] = []
  let sum = 0
  for (let i = 0; i <= radius; i++) {
    const weight = Math.exp(-0.5 * (i * i) / (sigma * sigma))
    kernel.push(weight)
    sum += i === 0 ? weight : weight * 2
  }
  return kernel.map((w) => w / sum)
}

// 原作者调优后的默认参数（Controls.tsx 默认值）。
const P = {
  shapeRadius: 50,
  shapeSmoothing: 100,
  mergeRate: 0.05,
  refThickness: 20,
  refDistance: 0.05,
  refFactor: 1.4,
  refDispersion: 7,
  blurRadius: 0,
  glareAngle: 0,
  glareFactor: 90,
  glareRange: 30,
  glareHardness: 20,
  glareConvergence: 50,
  glareOppositeFactor: 80,
  refFresnelFactor: 20,
  refFresnelRange: 30,
  refFresnelHardness: 20,
  darkEdgeFactor: 60,
  darkEdgeWidth: 1,
  darkEdgeSoftness: 50,
  darkEdgeFade: 0,
  darkEdgeRange: 75,
  darkEdgeLighting: 0,
  shadowExpand: 0,
  shadowFactor: 50,
  shadowPosition: { x: 0, y: 0 },
  tint: { r: 255, g: 255, b: 255, a: 0 },
}

type Props = {
  /** 背景图地址（同源），玻璃将透出并折射这张图。 */
  backgroundUrl: string
  /** 玻璃圆角半径（px），对齐登录框圆角。 */
  radius?: number
  /** WebGL 渲染器成功初始化时回调，用于隐藏 CSS 降级毛玻璃。 */
  onReady?: (ready: boolean) => void
}

/**
 * 液态玻璃渲染层：铺满父容器，渲染背景图 + 中心液态玻璃。
 * 父容器需 position: relative，且本组件作为背景层（z-index 低于内容）。
 * WebGL2 / EXT_color_buffer_float 不可用时静默降级（不渲染，露出底层 CSS 毛玻璃）。
 */
export default function LiquidGlass({ backgroundUrl, radius = 28, onReady }: Props) {
  const canvasRef = useRef<HTMLCanvasElement>(null)

  useEffect(() => {
    const canvas = canvasRef.current
    if (!canvas) return

    // 能力检测：不支持则静默降级（保留 CSS 毛玻璃）。
    const gl = canvas.getContext('webgl2')
    if (!gl || !gl.getExtension('EXT_color_buffer_float')) {
      onReady?.(false)
      return
    }

    let renderer: MultiPassRenderer
    try {
      renderer = new MultiPassRenderer(canvas, [
        { name: 'bgPass', shader: { vertex: VertexShader, fragment: FragmentBgShader } },
        { name: 'vBlurPass', shader: { vertex: VertexShader, fragment: FragmentBgVblurShader }, inputs: { u_prevPassTexture: 'bgPass' } },
        { name: 'hBlurPass', shader: { vertex: VertexShader, fragment: FragmentBgHblurShader }, inputs: { u_prevPassTexture: 'vBlurPass' } },
        { name: 'mainPass', shader: { vertex: VertexShader, fragment: FragmentMainShader }, inputs: { u_blurredBg: 'hBlurPass', u_bg: 'bgPass' }, outputToScreen: true },
      ])
    } catch {
      onReady?.(false)
      return
    }
    onReady?.(true)

    let disposed = false
    let raf = 0
    let texture: ITextureHandle | null = null
    let textureRatio = 1
    let textureReady = false
    let blurWeights = computeGaussianKernelByRadius(P.blurRadius)

    const dpr = Math.min(window.devicePixelRatio || 1, 2)

    const resize = () => {
      const rect = canvas.getBoundingClientRect()
      const w = Math.max(1, Math.round(rect.width * dpr))
      const h = Math.max(1, Math.round(rect.height * dpr))
      if (canvas.width !== w || canvas.height !== h) {
        canvas.width = w
        canvas.height = h
        renderer.resize(w, h)
        renderer.setUniform('u_resolution', [w, h])
      }
    }

    // 加载背景纹理（同源图）。
    loadTextureFromURL(gl, backgroundUrl).then(({ texture: tex, ratio }) => {
      if (disposed) return
      texture = tex
      textureRatio = ratio
      textureReady = true
    }).catch(() => { /* 降级：保留 CSS 毛玻璃 */ })

    // 玻璃几何：铺满容器，圆角对齐登录框。
    let corners = buildSmoothCorners({ width: 1, height: 1, radius: 0, smoothing: 1 })
    let contour = buildRectangleContour({ width: 1, height: 1, radius: 0, smoothing: 1 })
    let lastGeomKey = ''

    const render = () => {
      raf = requestAnimationFrame(render)
      resize()
      const rect = canvas.getBoundingClientRect()
      const w = canvas.width
      const h = canvas.height
      if (w < 2 || h < 2) return

      // 坐标系：u_shapeWidth/Height/Radius 与 contour 用 CSS 像素；
      // u_resolution / u_mouseSpring 用设备像素（左下角原点）。
      // 玻璃中心 u_mouseSpring 固定在 canvas 中心 [w/2, h/2]，铺满登录框。
      const g: RectangleGeometry = {
        width: rect.width,
        height: rect.height,
        radius,
        smoothing: P.shapeSmoothing / 100,
      }
      const key = Object.values(g).join(',')
      if (key !== lastGeomKey) {
        corners = buildSmoothCorners(g)
        contour = buildRectangleContour(g)
        lastGeomKey = key
      }

      gl.clearColor(0, 0, 0, 0)
      gl.clear(gl.COLOR_BUFFER_BIT | gl.DEPTH_BUFFER_BIT)

      renderer.setUniforms({
        u_resolution: [w, h],
        u_dpr: dpr,
        u_blurWeights: blurWeights,
        u_blurRadius: P.blurRadius,
        u_mouse: [w / 2, h / 2],
        u_mouseSpring: [w / 2, h / 2],
        u_shapeWidth: g.width,
        u_shapeHeight: g.height,
        u_shapeRadius: radius,
        u_cornerHorizontal: corners.horizontal,
        u_cornerVertical: corners.vertical,
        u_mergeRate: P.mergeRate,
        u_glareAngle: (P.glareAngle * Math.PI) / 180,
        u_showShape1: 0,
      })

      renderer.render({
        bgPass: {
          u_bgType: 11,
          u_bgTexture: texture ?? undefined,
          u_bgTextureRatio: textureReady ? textureRatio : undefined,
          u_bgTextureReady: textureReady ? 1 : 0,
          u_shadowExpand: P.shadowExpand,
          u_shadowFactor: P.shadowFactor / 100,
          u_shadowPosition: [-P.shadowPosition.x, -P.shadowPosition.y],
        },
        mainPass: {
          u_tint: [P.tint.r / 255, P.tint.g / 255, P.tint.b / 255, P.tint.a],
          u_refThickness: P.refThickness,
          u_refDistance: P.refDistance,
          u_refFactor: P.refFactor,
          u_refDispersion: P.refDispersion,
          u_refFresnelRange: P.refFresnelRange,
          u_refFresnelHardness: P.refFresnelHardness / 100,
          u_refFresnelFactor: P.refFresnelFactor / 100,
          u_darkEdgeWidth: P.darkEdgeWidth,
          u_darkEdgeFactor: P.darkEdgeFactor / 100,
          u_darkEdgeSoftness: P.darkEdgeSoftness,
          u_darkEdgeFade: P.darkEdgeFade / 100,
          u_darkEdgeRange: P.darkEdgeRange / 100,
          u_darkEdgeLighting: P.darkEdgeLighting / 100,
          u_contourCount: contour.count,
          u_contourPoints: contour.points,
          u_glareRange: P.glareRange,
          u_glareHardness: P.glareHardness / 100,
          u_glareConvergence: P.glareConvergence / 100,
          u_glareOppositeFactor: P.glareOppositeFactor / 100,
          u_glareFactor: P.glareFactor / 100,
          u_blurEdge: 1,
          STEP: 9,
        },
      })
    }
    raf = requestAnimationFrame(render)

    return () => {
      disposed = true
      cancelAnimationFrame(raf)
      if (texture) gl.deleteTexture(texture as WebGLTexture)
      renderer.dispose()
    }
  }, [backgroundUrl, radius])

  return <canvas ref={canvasRef} className="liquid-glass-canvas" aria-hidden="true" />
}
