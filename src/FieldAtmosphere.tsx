import { useEffect, useRef, useState } from 'react'
import './field-atmosphere.css'

type IconName = 'wind' | 'drop' | 'rain' | 'music' | 'play' | 'pause' | 'restart' | 'repeat' | 'sound' | 'spark'
type ReadingKey = 'wind' | 'humidity' | 'rain'
type RevealKey = ReadingKey | 'music' | 'note'

function FieldIcon({ name, size = 20 }: { name: IconName; size?: number }) {
  const paths: Record<IconName, React.ReactNode> = {
    wind: <><path d="M3 8h12a3 3 0 1 0-2.7-4.2"/><path d="M2 12h17a2.5 2.5 0 1 1-2.4 3.2"/><path d="M4 16h7a2.5 2.5 0 1 1-2.3 3.5"/></>,
    drop: <path d="M12 3s-6 6.5-6 10.5a6 6 0 0 0 12 0C18 9.5 12 3 12 3Z"/>,
    rain: <><path d="M6.5 15.5A4 4 0 0 1 7 7.6a5.5 5.5 0 0 1 10.5 1.7 3.2 3.2 0 0 1 .3 6.2"/><path d="m8 18-1 2m6-2-1 2m6-2-1 2"/></>,
    music: <><path d="M9 18V5l10-2v13"/><circle cx="6.5" cy="18" r="2.5"/><circle cx="16.5" cy="16" r="2.5"/></>,
    play: <path d="m8 5 11 7-11 7V5Z" fill="currentColor" stroke="none"/>,
    pause: <><path d="M8 5v14M16 5v14" strokeWidth="2.5"/></>,
    restart: <><path d="M5 6v12M18.5 6 9 12l9.5 6V6Z"/></>,
    repeat: <><path d="M4 8h13l-2.5-2.5M20 16H7l2.5 2.5"/><path d="M20 8v3M4 16v-3"/></>,
    sound: <><path d="M4 10v4h3l4 3V7l-4 3H4ZM15 9a4 4 0 0 1 0 6M18 6a8 8 0 0 1 0 12"/></>,
    spark: <><path d="M12 3c.4 5.1 2.9 7.6 8 8-5.1.4-7.6 2.9-8 8-.4-5.1-2.9-7.6-8-8 5.1-.4 7.6-2.9 8-8Z"/><path d="M19 3v3m-1.5-1.5h3"/></>,
  }
  return <svg width={size} height={size} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.4" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">{paths[name]}</svg>
}

function formatTime(value: number) {
  const seconds = Number.isFinite(value) ? Math.floor(value) : 0
  return `${Math.floor(seconds / 60)}:${String(seconds % 60).padStart(2, '0')}`
}

const asset = (path: string) => `${import.meta.env.BASE_URL}${path}`

export default function FieldAtmosphere() {
  const audio = useRef<HTMLAudioElement>(null)
  const section = useRef<HTMLElement>(null)
  const [playing, setPlaying] = useState(false)
  const [loop, setLoop] = useState(true)
  const [time, setTime] = useState(0)
  const [duration, setDuration] = useState(0)
  const [audioError, setAudioError] = useState(false)
  const [revealed, setRevealed] = useState<Record<RevealKey, boolean>>({ wind: false, humidity: false, rain: false, music: false, note: false })
  const [readingProgress, setReadingProgress] = useState<Record<ReadingKey, number>>({ wind: 0, humidity: 0, rain: 0 })

  useEffect(() => {
    const element = section.current
    if (!element) return
    const frames: Partial<Record<ReadingKey, number>> = {}
    const started = new Set<RevealKey>()
    const reducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches
    const targets = element.querySelectorAll<HTMLElement>('[data-atmosphere-reveal]')

    function reveal(target: HTMLElement) {
      const key = target.dataset.atmosphereReveal as RevealKey
      if (started.has(key)) return
      started.add(key)
      setRevealed((previous) => ({ ...previous, [key]: true }))
      if (key === 'music' || key === 'note') return
      const readingKey: ReadingKey = key
      if (reducedMotion) {
        setReadingProgress((previous) => ({ ...previous, [readingKey]: 1 }))
        return
      }
      let startTime: number | null = null
      function animate(time: number) {
        if (startTime === null) startTime = time
        const progress = Math.min((time - startTime) / 1800, 1)
        setReadingProgress((previous) => ({ ...previous, [readingKey]: 1 - Math.pow(1 - progress, 3) }))
        if (progress < 1) frames[readingKey] = window.requestAnimationFrame(animate)
      }
      frames[readingKey] = window.requestAnimationFrame(animate)
    }

    if (reducedMotion || !('IntersectionObserver' in window)) {
      targets.forEach(reveal)
      return () => Object.values(frames).forEach((frame) => window.cancelAnimationFrame(frame))
    }
    const observer = new IntersectionObserver((entries) => {
      entries.forEach((entry) => {
        if (!entry.isIntersecting) return
        reveal(entry.target as HTMLElement)
        observer.unobserve(entry.target)
      })
    }, { threshold: 0.12, rootMargin: '0px 0px -5% 0px' })
    targets.forEach((target) => observer.observe(target))
    return () => {
      observer.disconnect()
      Object.values(frames).forEach((frame) => window.cancelAnimationFrame(frame))
    }
  }, [])

  async function toggleAudio() {
    const player = audio.current
    if (!player) return
    if (!player.paused) { player.pause(); return }
    try { await player.play(); setAudioError(false) } catch { setAudioError(true) }
  }

  return <section ref={section} className="field-atmosphere" id="field-atmosphere" aria-labelledby="atmosphere-title">
    <div style={{ background: "none", backgroundColor: "rgb(255, 255, 237)" }} className="atmosphere-inner">
      <div className="atmosphere-heading"><div><div className="atmosphere-eyebrow"><span /> FIELD ATMOSPHERE <i> / </i> 03</div><h2 id="atmosphere-title">倾听原野的呼吸<span>。</span></h2><p>风有方向，雨有痕迹。把自然此刻的轻声细语，留在这里。</p></div><div className="atmosphere-heading-side"><span>THE QUIET RHYTHM</span><span>OF THE WILD</span></div></div>
      <div className="atmosphere-grid bg-[rgb(255,_255,_255)]">
        <article style={{ filter: "none", boxShadow: "rgba(0, 0, 0, 0.25) 0px 4px 4px 0px inset, rgba(0, 0, 0, 0.25) 0px 4px 4px 0px inset, rgba(0, 0, 0, 0.25) 0px 4px 4px 0px inset", backdropFilter: "saturate(1.24) blur(4px) blur(4px)", borderStyle: "none", display: "grid" }} className="atmosphere-glass wind-card" data-atmosphere-reveal="wind" data-revealed={revealed.wind}><div className="atmosphere-card-head"><span className="atmosphere-icon"><FieldIcon name="wind" size={20} /></span><span>01 / WIND</span></div><div className="atmosphere-card-label">原野风速 <small>WIND SPEED</small></div><div className="wind-reading"><strong>{(3.2 * readingProgress.wind).toFixed(1)}</strong><span>m/s</span></div><p className="atmosphere-description">轻风正穿过草梢</p><div className="wind-illustration" aria-hidden="true"><svg viewBox="0 0 500 100" preserveAspectRatio="none"><path d="M-10 52 C75 18 115 92 198 56 S330 11 410 46 S478 69 510 53"/><path d="M-10 68 C65 35 120 108 206 73 S330 28 410 63 S480 87 510 69"/><path d="M-10 36 C75 2 125 77 205 40 S337 -4 420 30 S480 54 510 37"/></svg></div><div className="wind-bottom"><span>WIND DIRECTION</span><span>西南风 &nbsp; SW ↗</span></div></article>
        <article className="atmosphere-glass humidity-card" data-atmosphere-reveal="humidity" data-revealed={revealed.humidity}><div className="atmosphere-card-head"><span className="atmosphere-icon"><FieldIcon name="drop" size={20} /></span><span>02 / HUMIDITY</span></div><div className="atmosphere-card-label">空气湿度 <small>HUMIDITY</small></div><div className="humidity-content"><div><div className="small-reading"><strong>{Math.round(68 * readingProgress.humidity)}</strong><span>%</span></div><p className="atmosphere-description">空气清润</p></div><div className="humidity-ring" aria-hidden="true" style={{ '--humidity': `${68 * readingProgress.humidity}%` } as React.CSSProperties}><span><FieldIcon name="drop" size={18} /></span></div></div><div className="atmosphere-card-foot">MOISTURE IN THE AIR <span>·</span> 舒适</div></article>
        <article className="atmosphere-glass rain-card" data-atmosphere-reveal="rain" data-revealed={revealed.rain}><div className="atmosphere-card-head"><span className="atmosphere-icon"><FieldIcon name="rain" size={21} /></span><span>03 / RAINFALL</span></div><div className="atmosphere-card-label">降雨量 <small>RAINFALL</small></div><div className="small-reading"><strong>{(0.8 * readingProgress.rain).toFixed(1)}</strong><span>mm</span></div><p className="atmosphere-description">一场轻柔的小雨</p><div className="rain-chart" aria-hidden="true">{[20, 32, 24, 50, 36, 62, 42, 29, 48, 27, 18, 30].map((height, index) => <span key={index} style={{ height: `${height}%` }} />)}</div><div className="atmosphere-card-foot">RAINDROPS ON THE FIELD <span>·</span> 今日</div></article>
        <article className="atmosphere-glass music-card" data-atmosphere-reveal="music" data-revealed={revealed.music}><audio ref={audio} src={asset('audio/field-ambient.mp3')} preload="metadata" loop={loop} onPlay={() => setPlaying(true)} onPause={() => setPlaying(false)} onEnded={() => setPlaying(false)} onTimeUpdate={(event) => setTime(event.currentTarget.currentTime)} onLoadedMetadata={(event) => setDuration(event.currentTarget.duration)} onError={() => setAudioError(true)} /><div className="music-card-main"><div className="music-disc" aria-hidden="true"><div className="music-disc-lines"><FieldIcon name="music" size={23} /></div></div><div className="music-copy"><div className="music-overline"><FieldIcon name="spark" size={14} /> A LITTLE MOMENT FOR YOU</div><h3>把耳朵交给自然</h3><p>林间微光 <span> / </span> 原野纯音乐</p><div className="music-player"><button type="button" className="music-small-control" aria-label="从头播放" onClick={() => { if (audio.current) audio.current.currentTime = 0 }}><FieldIcon name="restart" size={17} /></button><button type="button" className="music-play" aria-label={playing ? '暂停音乐' : '播放音乐'} onClick={toggleAudio}><FieldIcon name={playing ? 'pause' : 'play'} size={18} /></button><button type="button" className={`music-small-control ${loop ? 'is-active' : ''}`} aria-label={loop ? '关闭循环播放' : '开启循环播放'} aria-pressed={loop} onClick={() => setLoop(!loop)}><FieldIcon name="repeat" size={18} /></button><div className="music-progress"><input aria-label="音乐播放进度" type="range" min="0" max={duration || 48} step="0.1" value={Math.min(time, duration || 48)} onChange={(event) => { if (audio.current) audio.current.currentTime = Number(event.target.value) }} style={{ '--progress': `${duration ? time / duration * 100 : 0}%` } as React.CSSProperties} /><div><span>{formatTime(time)}</span><span>{formatTime(duration || 48)}</span></div></div><span className="music-sound"><FieldIcon name="sound" size={17} /></span></div>{audioError && <p className="music-error" role="status">音乐暂时无法播放，请稍后重试。</p>}</div></div><div className="music-card-foot"><span>FIELD SOUNDS &nbsp; / &nbsp; 01</span><span>PAUSE. BREATHE. LISTEN.</span></div></article>
        <div className="atmosphere-note" data-atmosphere-reveal="note" data-revealed={revealed.note}><span className="note-line" /><p>自然不急，<br /><em>一切都有它的节奏。</em></p><small>LET NATURE SET THE PACE.</small><div className="atmosphere-data-note">气象数据为示例，非实时观测</div></div>
      </div>
    </div>
  </section>
}
