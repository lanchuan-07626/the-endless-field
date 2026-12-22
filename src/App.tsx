import { lazy, Suspense, useEffect, useRef, useState, type CSSProperties, type FormEvent } from 'react'
import LiquidGlass from './liquidGlass/LiquidGlass'

const asset = (path: string) => `${import.meta.env.BASE_URL}${path}`

const FieldStory = lazy(() => import('./FieldStory'))

type IconName = 'leaf' | 'arrow' | 'eye' | 'wind' | 'sun' | 'flower' | 'mountain' | 'bird' | 'back'

function Icon({ name, size = 18 }: { name: IconName; size?: number }) {
  const paths: Record<IconName, React.ReactNode> = {
    leaf: <><path d="M19.5 4.5C12 4.5 5 7.3 5 14a5 5 0 0 0 5 5c6.7 0 9.5-7 9.5-14.5Z"/><path d="M4 20c2.5-4.5 6.3-7.6 11-10"/></>,
    arrow: <><path d="M4 12h15"/><path d="m14 7 5 5-5 5"/></>,
    eye: <><path d="M2.5 12s3.4-5.5 9.5-5.5 9.5 5.5 9.5 5.5-3.4 5.5-9.5 5.5S2.5 12 2.5 12Z"/><circle cx="12" cy="12" r="2.5"/></>,
    wind: <><path d="M3 8h12.5a3 3 0 1 0-2.8-4"/><path d="M2 12h17a2.5 2.5 0 1 1-2.4 3.3"/><path d="M4 16h7a2.5 2.5 0 1 1-2.3 3.5"/></>,
    sun: <><circle cx="12" cy="12" r="3.5"/><path d="M12 2v2M12 20v2M4.9 4.9l1.4 1.4m11.4 11.4 1.4 1.4M2 12h2m16 0h2M4.9 19.1l1.4-1.4M17.7 6.3l1.4-1.4"/></>,
    flower: <><circle cx="12" cy="12" r="2"/><path d="M12 10c-3-3-1-6 0-6s3 3 0 6ZM14 12c3-3 6-1 6 0s-3 3-6 0ZM12 14c3 3 1 6 0 6s-3-3 0-6ZM10 12c-3 3-6 1-6 0s3-3 6 0Z"/></>,
    mountain: <><path d="m2.5 19 6.8-11 3.5 5.5 2.2-3.5 6.5 9H2.5Z"/><path d="m7.8 10.4 1.5 1.3 1.4-1.2"/></>,
    bird: <><path d="M3 15c4-1 5-6 8-6 2.5 0 3 2 5 2l5-2-2 4c-2 4-5 5-8 4-3 0-5-2-8-2Z"/><path d="m9 11 4 3"/></>,
    back: <><path d="M20 12H5"/><path d="m10 7-5 5 5 5"/></>,
  }
  return <svg width={size} height={size} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.35" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">{paths[name]}</svg>
}

const categories = [
  { name: '全部', en: 'ALL', icon: 'leaf' },
  { name: '原野风光', en: 'LANDSCAPES', icon: 'mountain' },
  { name: '花草树木', en: 'BOTANICALS', icon: 'flower' },
  { name: '野生动物', en: 'WILDLIFE', icon: 'bird' },
] as const

const stories = [
  { category: '原野风光', en: 'LANDSCAPE', title: '山谷醒来的时候', text: '雾从山间缓缓升起，阳光落在柔软的草坡上。', date: '09. 18', image: 'meadow', number: '01' },
  { category: '花草树木', en: 'BOTANICAL', title: '野花自有它的去处', text: '在无人经过的小径旁，发现一整个春天。', date: '05. 24', image: 'flowers', number: '02' },
  { category: '野生动物', en: 'WILDLIFE', title: '林间来信', text: '放慢脚步，听见山雀与风的轻声交谈。', date: '06. 12', image: 'forest', number: '03' },
]

const fieldPoints = [
  { title: '远方的房屋', subtitle: 'THE CABIN', description: '山坡深处，一间小屋静静守候着四季与晨雾。', image: asset('images/sketch-house.png'), x: 530, y: 190, zoom: 2.8, distance: '远处 · 01' },
  { title: '一棵柏树', subtitle: 'THE CYPRESS', description: '风穿过枝叶，带来属于山野的轻声细语。', image: asset('images/sketch-cypress.png'), x: 1250, y: 290, zoom: 2.2, distance: '山间 · 02' },
  { title: '脚下的草坪', subtitle: 'THE MEADOW', description: '靠近一些，看见每一株草都在向着光生长。', image: asset('images/sketch-grass.png'), x: 1470, y: 640, zoom: 2, distance: '近处 · 03' },
] as const

const noise = (seed: number) => {
  const value = Math.sin(seed * 127.1 + 311.7) * 43758.5453
  return value - Math.floor(value)
}

const droplets = Array.from({ length: 160 }, (_, index) => ({
  x: noise(index * 7 + 1) * 99,
  y: noise(index * 7 + 2) * 97,
  size: 2.5 + Math.pow(noise(index * 7 + 3), 2) * 10,
  height: .75 + noise(index * 7 + 4) * .7,
  delay: 1150 + noise(index * 7 + 5) * 650,
  travel: 18 + noise(index * 7 + 6) * 50,
  radius: `${38 + noise(index + 11) * 22}% ${38 + noise(index + 29) * 22}% ${40 + noise(index + 47) * 20}% ${40 + noise(index + 71) * 20}%`,
}))

function MovingLandscape() {
  const reduceMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches
  return <svg className="landscape-art" viewBox="0 0 2048 1152" preserveAspectRatio="xMidYMid slice" aria-hidden="true">
    <defs>
      <filter id="wind-displacement" x="-5%" y="-5%" width="110%" height="110%">
        <feTurbulence type="fractalNoise" baseFrequency="0.006 0.012" numOctaves="2" seed="7" result="wind">
          {!reduceMotion && <animate attributeName="baseFrequency" values="0.006 0.012;0.009 0.015;0.006 0.012" dur="8s" repeatCount="indefinite" />}
        </feTurbulence>
        <feDisplacementMap in="SourceGraphic" in2="wind" scale="12" xChannelSelector="R" yChannelSelector="G">
          {!reduceMotion && <animate attributeName="scale" values="-10;14;-10" dur="7s" repeatCount="indefinite" />}
        </feDisplacementMap>
      </filter>
      <filter id="soft-tree-edges"><feGaussianBlur stdDeviation="15" /></filter>
      <mask id="tree-regions" maskUnits="userSpaceOnUse">
        <g fill="white" filter="url(#soft-tree-edges)">
          <ellipse cx="1245" cy="290" rx="42" ry="86" />
          <ellipse cx="1370" cy="248" rx="43" ry="93" />
          <ellipse cx="1475" cy="258" rx="35" ry="78" />
          <ellipse cx="1558" cy="242" rx="39" ry="88" />
          <ellipse cx="1675" cy="190" rx="59" ry="145" />
          <ellipse cx="1090" cy="365" rx="35" ry="69" />
          <ellipse cx="1006" cy="445" rx="38" ry="55" />
          <ellipse cx="925" cy="454" rx="23" ry="45" />
          <ellipse cx="1655" cy="568" rx="31" ry="53" />
          <ellipse cx="615" cy="575" rx="48" ry="41" />
        </g>
      </mask>
    </defs>
    <image href={asset('images/meadow.jpg')} width="2048" height="1152" />
    <image href={asset('images/meadow.jpg')} width="2048" height="1152" filter="url(#wind-displacement)" mask="url(#tree-regions)" />
  </svg>
}

function Brand({ dark = false }: { dark?: boolean }) {
  return <div className={`brand ${dark ? 'brand-dark' : ''}`}><span className="brand-mark"><Icon name="leaf" size={21} /></span><span className="brand-word">无尽原野<small>THE ENDLESS FIELD</small></span></div>
}

function App() {
  const [page, setPage] = useState<'login' | 'transition' | 'detail'>('login')
  const [mistPhase, setMistPhase] = useState<'idle' | 'forming' | 'drying' | 'clearing'>('idle')
  const [showPassword, setShowPassword] = useState(false)
  const [category, setCategory] = useState('全部')
  const [activePoint, setActivePoint] = useState<number | null>(0)
  const [cameraPoint, setCameraPoint] = useState<number | null>(null)
  const [travelTarget, setTravelTarget] = useState<number | null>(null)
  const [isTraveling, setIsTraveling] = useState(false)
  const [ripplePoint, setRipplePoint] = useState<number | null>(null)
  const [glassReady, setGlassReady] = useState(false)
  const travelTimers = useRef<number[]>([])

  useEffect(() => {
    if (page !== 'detail') return
    // 进入详情页先展示完整原野全景，由用户主动点击定位点再推进镜头。
    setActivePoint(null)
    setCameraPoint(null)
    setTravelTarget(null)
    setIsTraveling(false)
    setRipplePoint(null)
    travelTimers.current.forEach(window.clearTimeout)
    travelTimers.current = []
  }, [page])

  function travelTo(index: number) {
    if (isTraveling || (index === activePoint && cameraPoint !== null)) return
    const reduceMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches
    const leg = reduceMotion ? 20 : 1800
    setIsTraveling(true)
    setTravelTarget(index)
    if (cameraPoint === null) {
      setActivePoint(index)
      setCameraPoint(index)
      travelTimers.current.push(window.setTimeout(() => {
        setIsTraveling(false)
        setTravelTarget(null)
      }, leg))
      return
    }
    setCameraPoint(null)
    travelTimers.current.push(window.setTimeout(() => {
      setActivePoint(index)
      setCameraPoint(index)
    }, leg))
    travelTimers.current.push(window.setTimeout(() => {
      setIsTraveling(false)
      setTravelTarget(null)
    }, leg * 2))
  }

  function activatePoint(index: number) {
    if (isTraveling || ripplePoint !== null) return
    if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) {
      travelTo(index)
      return
    }
    setRipplePoint(index)
    travelTimers.current.push(window.setTimeout(() => travelTo(index), 620))
    travelTimers.current.push(window.setTimeout(() => setRipplePoint(null), 1100))
  }

  function returnToOverview() {
    if (isTraveling || ripplePoint !== null) return
    const reduceMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches
    setIsTraveling(true)
    setTravelTarget(null)
    setCameraPoint(null)
    travelTimers.current.push(window.setTimeout(() => {
      setActivePoint(null)
      setIsTraveling(false)
    }, reduceMotion ? 20 : 1800))
  }

  function enterField(event: FormEvent) {
    event.preventDefault()
    if (page !== 'login') return
    setPage('transition')
    setMistPhase('forming')
    const reduceMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches
    window.setTimeout(() => {
      setMistPhase('drying')
      window.setTimeout(() => {
        setPage('detail')
        setMistPhase('clearing')
        window.scrollTo({ top: 0, behavior: 'instant' })
        window.setTimeout(() => setMistPhase('idle'), reduceMotion ? 20 : 1800)
      }, reduceMotion ? 20 : 900)
    }, reduceMotion ? 20 : 2800)
  }

  const visibleStories = category === '全部' ? stories : stories.filter((story) => story.category === category)
  const selectedPoint = activePoint === null ? null : fieldPoints[activePoint]
  const camera = cameraPoint === null ? null : fieldPoints[cameraPoint]
  const cameraX = camera ? Math.max(2048 - 2048 * camera.zoom, Math.min(0, 1270 - camera.x * camera.zoom)) : 0
  const cameraY = camera ? Math.max(1152 - 1152 * camera.zoom, Math.min(0, 576 - camera.y * camera.zoom)) : 0

  return <>
    {page === 'detail' ? <div className="detail-page">
      <header className="detail-header">
        <Brand dark />
        <nav className="detail-nav" aria-label="主导航"><a className="active" href="#discover">探索原野</a><a href="#field-story">原野绘本</a><a href="#journal">自然手记</a></nav>
        <button className="back-button" onClick={() => setPage('login')}><Icon name="back" size={15} /> 返回入口</button>
      </header>
      <main>
        <section className={`detail-hero ${isTraveling ? 'is-traveling' : ''}`} id="discover">
          <svg className={`field-scene ${ripplePoint !== null ? 'is-rippling' : ''}`} viewBox="0 0 2048 1152" preserveAspectRatio="xMidYMid slice" aria-label="原野探索地图">
            <g className="field-camera" style={{ transform: `translate(${cameraX}px, ${cameraY}px) scale(${camera?.zoom ?? 1})` }}>
              <image href={asset('images/meadow.jpg')} width="2048" height="1152" />
              {fieldPoints.map((point, index) => <g key={point.title} className={`scene-point ${activePoint === index ? 'is-active' : ''}`} transform={`translate(${point.x} ${point.y})`} role="button" tabIndex={0} aria-label={`前往${point.title}`} aria-pressed={activePoint === index} onClick={() => activatePoint(index)} onKeyDown={(event) => { if (event.key === 'Enter' || event.key === ' ') { event.preventDefault(); activatePoint(index) } }}>
                <circle className="scene-point-hit" r="28" />
                {ripplePoint === index && <g className="point-ripples" aria-hidden="true"><circle className="point-ripple ripple-one" r="11" /><circle className="point-ripple ripple-two" r="11" /><circle className="point-ripple ripple-three" r="11" /></g>}
                <circle className="scene-point-halo" r="14" />
                <circle className="scene-point-ring" r="11" />
              </g>)}
            </g>
          </svg>
          <div className="detail-hero-shade" />
          <div className="field-frame" aria-hidden="true" />
          {selectedPoint && activePoint !== null && <div className="field-focus border-[rgba(255,_255,_246,_0.05)] opacity-[1]" aria-live="polite">
            <div className="focus-top"><span>FIELD STUDY &nbsp; / &nbsp; {selectedPoint.distance}</span><span>0{activePoint + 1} / 03</span></div>
            <div className="focus-body" key={selectedPoint.title}><div className="focus-art"><span className="focus-art-number">0{activePoint + 1}</span><img src={selectedPoint.image} alt={`${selectedPoint.title}的彩铅素描`} /></div><div className="focus-copy"><span className="focus-kicker">{selectedPoint.subtitle}</span><h2>{selectedPoint.title}</h2><p>{selectedPoint.description}</p><span className="focus-rule" /><div className="focus-controls"><span>原野观察 &nbsp; / &nbsp; 0{activePoint + 1} — 03</span></div></div></div>
            <button className="travel-button" type="button" disabled={isTraveling || ripplePoint !== null} onClick={() => activePoint === fieldPoints.length - 1 ? returnToOverview() : travelTo(activePoint + 1)}><span>{activePoint === fieldPoints.length - 1 ? '回到原野全景' : `移步至${fieldPoints[activePoint + 1].title}`}</span><Icon name="arrow" size={17} /></button>
          </div>}
          {!selectedPoint && !isTraveling && <div className="hero-content overview-copy"><span className="eyebrow light"><span /> A PLACE TO BREATHE</span><h1>把日子还给<br /><em>山野与微风。</em></h1><p>在这里，收藏自然的每一种模样。<br />让我们慢一点，再慢一点。</p><a href="#journal" className="hero-link">继续探索 <Icon name="arrow" size={16} /></a><div className="overview-points" aria-label="再次探索原野">{fieldPoints.map((point, index) => <button key={point.title} type="button" disabled={ripplePoint !== null} onClick={() => activatePoint(index)}><span />{point.title}</button>)}</div></div>}
          {isTraveling && <div className="travel-status" aria-live="polite"><span className="travel-status-line" /> {travelTarget === null ? '正在回到原野全景' : `正在走向 ${fieldPoints[travelTarget].title}`} <small>WALKING THROUGH THE FIELD</small></div>}
          <div className="hero-side">FIELD NOTES <span> / </span> VOL. 01</div>
          <div className="hero-bottom"><span>46° 52' N &nbsp; / &nbsp; 09° 50' E</span><span>SCROLL TO EXPLORE <span className="scroll-line" /></span></div>
        </section>
        <Suspense fallback={<div style={{ minHeight: '100svh', background: '#17251b' }} aria-hidden="true" />}><FieldStory /></Suspense>
        <section className="journal" id="journal">
          <div className="section-heading"><div><span className="eyebrow"><span /> A LITTLE WILD, A LITTLE FREE</span><h2>自然手记 <i>Field notes.</i></h2><p>记录每一次与自然相遇的瞬间。</p></div><span className="section-number">01 / THE COLLECTION</span></div>
          <div className="category-bar" role="group" aria-label="筛选手记分类">{categories.map((item) => <button key={item.name} className={category === item.name ? 'selected' : ''} onClick={() => setCategory(item.name)}><Icon name={item.icon} size={16} /><span>{item.name}</span><small>{item.en}</small></button>)}</div>
          <div className="story-grid">{visibleStories.map((story) => <article className="story-card" key={story.title}><div className={`story-image ${story.image}`}><span className="story-tag">{story.en}</span><span className="story-index">{story.number}</span></div><div className="story-meta"><span>{story.category}</span><span>2024 / {story.date}</span></div><div className="story-title"><h3>{story.title}</h3><Icon name="arrow" size={19} /></div><p>{story.text}</p></article>)}</div>
        </section>
        <section className="closing" id="about"><Icon name="leaf" size={28} /><p>愿你心有山海，眼有星辰。</p><span>STAY WILD, STAY CURIOUS.</span></section>
      </main>
      <footer className="detail-footer"><Brand dark /><span>© 2024 THE ENDLESS FIELD &nbsp; · &nbsp; 与自然，慢慢相处</span><span>MADE FOR NATURE LOVERS</span></footer>
    </div> : <main className={`landing ${page === 'transition' ? 'is-transitioning' : ''}`}>
    <div className="scene" aria-hidden="true"><MovingLandscape /><div className="sunlight text-[rgba(216,_216,_213,_0.68)]" /><div className="tree-light" /><div className="fog fog-one" /><div className="fog fog-two" /><div className="scene-shade" /></div>
    <header className="landing-header"><Brand /><div className="header-right"><span className="header-line" /> 一处与自然相遇的地方 <span className="header-en">A PLACE TO BREATHE</span></div></header>
    <div className="landing-content">
      <div className="intro-copy"><span className="eyebrow light"><span /> WELCOME TO THE WILD</span><h1>走进原野，<br /><em>也走进自己。</em></h1><p>山风有信，草木有声。<br />在这里，遇见自然，也遇见生活的另一种可能。</p><div className="intro-rule"><span /> THE ENDLESS FIELD <span> / </span> EST. 2024</div></div>
      <section style={{ boxShadow: "none", borderColor: "rgba(255, 255, 255, 0.23)", opacity: 1, ...(glassReady ? { background: "transparent", backdropFilter: "none", WebkitBackdropFilter: "none" } : {}) }} className={`login-card ${glassReady ? 'glass-webgl-active' : ''}`} aria-label="登录无尽原野"><LiquidGlass backgroundUrl={asset('images/meadow.jpg')} radius={28} onReady={setGlassReady} /><div className="card-top"><span>YOUR JOURNEY BEGINS HERE</span><Icon name="leaf" size={19} /></div><div className="card-heading"><span className="small-label">WELCOME BACK</span><h2>欢迎来到原野<span>。</span></h2><p>留一点时间，给自然和自己。</p></div><form onSubmit={enterField}><label htmlFor="account">账号 <span>ACCOUNT</span></label><input id="account" name="account" type="text" placeholder="输入你的账号" autoComplete="username" /><label htmlFor="password">密码 <span>PASSWORD</span></label><div className="password-wrap"><input id="password" name="password" type={showPassword ? 'text' : 'password'} placeholder="输入你的密码" autoComplete="current-password" /><button type="button" className="eye-button" aria-label={showPassword ? '隐藏密码' : '显示密码'} onClick={() => setShowPassword(!showPassword)}><Icon name="eye" size={18} /></button></div><button className="enter-button" type="submit"><span>登 录 &nbsp; / &nbsp; 进入原野</span><Icon name="arrow" size={19} /></button></form><div className="card-footer"><span>访客体验，无需验证</span><span>TAKE A DEEP BREATH</span></div></section>
    </div>
    <footer className="landing-footer"><div><Icon name="wind" size={16} /><span>微风轻拂</span><i /> <Icon name="sun" size={16} /><span>适合出发</span></div><div className="footer-center"><span /> SCROLL INTO NATURE <span /></div><div>让心，在旷野里呼吸 <span className="footer-index">01 / 01</span></div></footer>
  </main>}
    {mistPhase !== 'idle' && <div className={`transition-mist ${mistPhase}`} aria-hidden="true">
      <div className="condensation" />
      <div className="rain-glass">{droplets.map((drop, index) => <span key={index} className={`raindrop ${index % 27 === 0 ? 'raindrop-running' : ''}`} style={{ '--x': `${drop.x}vw`, '--y': `${drop.y}vh`, '--size': `${drop.size}px`, '--height': drop.height, '--radius': drop.radius, '--delay': `${drop.delay}ms`, '--travel': `${drop.travel}px` } as CSSProperties} />)}</div>
    </div>}
  </>
}

export default App
