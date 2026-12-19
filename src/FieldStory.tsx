import { useLayoutEffect, useRef, useState } from 'react'
import gsap from 'gsap'
import { ScrollTrigger } from 'gsap/ScrollTrigger'

gsap.registerPlugin(ScrollTrigger)

const asset = (path: string) => `${import.meta.env.BASE_URL}${path}`

const chapters = [
  { id: 'cabin', number: '01', en: 'A HOME IN THE DISTANCE', label: '远方的房屋', title: <>雾的那一边，<br />有一盏灯。</>, body: '穿过缓缓苏醒的山谷，远方的小屋安静地立在晨光里。这里的时间，似乎总是走得慢一些。', image: asset('images/sketch-house.png'), note: 'THE CABIN / 远处' },
  { id: 'cypress', number: '02', en: 'LISTEN TO THE TREES', label: '山间的柏树', title: <>风经过时，<br />树有了声音。</>, body: '沿着山坡向前，一棵柏树在光影里轻轻摇晃。停下来，听一听枝叶之间的故事。', image: asset('images/sketch-cypress.png'), note: 'THE CYPRESS / 山间' },
  { id: 'meadow', number: '03', en: 'CLOSER TO THE EARTH', label: '脚下的草坪', title: <>俯身，<br />看见一片原野。</>, body: '再靠近一点，草尖上的光、微风的方向，都成了值得收藏的风景。', image: asset('images/sketch-grass.png'), note: 'THE MEADOW / 近处' },
] as const

/** A self-contained, scroll-driven field journal. Images live in public/images. */
export default function FieldStory() {
  const root = useRef<HTMLElement>(null)
  const stage = useRef<HTMLDivElement>(null)
  const timeline = useRef<gsap.core.Timeline | null>(null)
  const currentChapter = useRef(0)
  const [active, setActive] = useState(0)
  const [reducedMotion] = useState(() => window.matchMedia('(prefers-reduced-motion: reduce)').matches)

  useLayoutEffect(() => {
    if (!root.current || !stage.current) return
    const element = root.current
    const pinnedStage = stage.current
    const media = gsap.matchMedia()

    media.add('(prefers-reduced-motion: no-preference)', () => {
      const scenes = gsap.utils.toArray<HTMLElement>('.field-story-scene', element)
      const landscape = element.querySelector<HTMLElement>('.field-story-landscape')!
      gsap.set(landscape, { scale: 1.1, xPercent: 0, yPercent: 0 })
      gsap.set(scenes.slice(1), { autoAlpha: 0, y: 36 })

      const sequence = gsap.timeline({
        scrollTrigger: {
          trigger: element,
          start: 'top top',
          end: () => `+=${window.innerHeight * 2.8}`,
          pin: pinnedStage,
          scrub: 0.8,
          anticipatePin: 1,
          invalidateOnRefresh: true,
          snap: { snapTo: [0, 0.5, 1], duration: { min: 0.18, max: 0.5 }, delay: 0.12, ease: 'power2.inOut' },
          onUpdate: (self) => {
            const next = self.progress < 0.25 ? 0 : self.progress < 0.75 ? 1 : 2
            if (next !== currentChapter.current) {
              currentChapter.current = next
              setActive(next)
            }
          },
        },
      })
      sequence.addLabel('cabin', 0)
        .to(landscape, { scale: 1.22, xPercent: -2.5, yPercent: 1, ease: 'none', duration: 1 }, 0)
        .to(scenes[0], { autoAlpha: 0, y: -30, ease: 'power1.inOut', duration: 0.25 }, 0.75)
        .to(scenes[1], { autoAlpha: 1, y: 0, ease: 'power1.out', duration: 0.25 }, 0.75)
        .addLabel('cypress', 1)
        .to(landscape, { scale: 1.32, xPercent: 2, yPercent: -2, ease: 'none', duration: 1 }, 1)
        .to(scenes[1], { autoAlpha: 0, y: -30, ease: 'power1.inOut', duration: 0.25 }, 1.75)
        .to(scenes[2], { autoAlpha: 1, y: 0, ease: 'power1.out', duration: 0.25 }, 1.75)
        .addLabel('meadow', 2)
      timeline.current = sequence
      return () => { timeline.current = null }
    })

    return () => media.revert()
  }, [])

  function goToChapter(index: number) {
    const trigger = timeline.current?.scrollTrigger
    if (trigger) {
      window.scrollTo({ top: trigger.start + (trigger.end - trigger.start) * index / 2, behavior: 'smooth' })
    } else {
      root.current?.querySelectorAll<HTMLElement>('.field-story-scene')[index]?.scrollIntoView({ behavior: 'smooth', block: 'center' })
      setActive(index)
    }
  }

  return <section className="field-story" id="field-story" ref={root} aria-label="原野绘本">
    <style>{styles}</style>
    <div className="field-story-stage" ref={stage}>
      <div className="field-story-landscape" aria-hidden="true" />
      <div className="field-story-shade" aria-hidden="true" />
      <div className="field-story-frame" aria-hidden="true" />
      <div className="field-story-top"><span>THE ENDLESS FIELD <i> / </i> A FIELD STORY</span><span>原 野 绘 本</span></div>
      <div className="field-story-scenes">
        {chapters.map((chapter, index) => <article className="field-story-scene" key={chapter.id} aria-hidden={!reducedMotion && active !== index}>
          <div className="field-story-copy"><span className="field-story-eyebrow"><i /> CHAPTER {chapter.number} &nbsp; / &nbsp; {chapter.en}</span><h2>{chapter.title}</h2><p>{chapter.body}</p><div className="field-story-signature"><span /> A MOMENT IN THE WILD</div></div>
          <div className="field-story-glass"><div className="field-story-card-top"><span>FIELD NOTES &nbsp; / &nbsp; {chapter.number}</span><span className="field-story-card-mark" /></div><div className="field-story-art"><span className="field-story-art-circle" /><img src={chapter.image} alt={`${chapter.label}的彩铅素描`} /></div><div className="field-story-card-bottom"><span>{chapter.note}</span><span>THE ENDLESS FIELD</span></div></div>
        </article>)}
      </div>
      <nav className="field-story-nav" aria-label="绘本章节">{chapters.map((chapter, index) => <button key={chapter.id} type="button" className={active === index ? 'is-current' : ''} aria-current={active === index ? 'step' : undefined} onClick={() => goToChapter(index)}><span className="field-story-nav-number">{chapter.number}</span><span className="field-story-nav-line" /><span className="field-story-nav-label">{chapter.label}</span></button>)}</nav>
      <div className="field-story-scroll">SCROLL TO TURN THE PAGE <span>↓</span></div>
    </div>
  </section>
}

const styles = `
.field-story { position: relative; background: #17251b; color: #f5f8ea; }
.field-story-stage { position: relative; height: 100svh; min-height: 600px; overflow: hidden; isolation: isolate; }
.field-story-landscape,.field-story-shade,.field-story-frame { position: absolute; inset: 0; pointer-events: none; }
.field-story-landscape { background: url(${asset('images/meadow.jpg')}) center center / cover; will-change: transform; }
.field-story-shade { background: linear-gradient(90deg,rgba(9,21,16,.72),rgba(17,31,20,.25) 56%,rgba(12,24,17,.32)),linear-gradient(0deg,rgba(8,19,13,.53),transparent 30%,rgba(9,20,14,.28)); }
.field-story-frame { inset: 18px; border: 1px solid rgba(242,252,236,.38); border-radius: 24px; box-shadow: inset 0 1px 2px rgba(255,255,255,.3),inset 0 0 0 5px rgba(245,255,247,.035); }
.field-story-top { position: absolute; top: 42px; left: 6%; right: 6%; display: flex; justify-content: space-between; font: 8px 'Montserrat',sans-serif; letter-spacing: .2em; color: rgba(245,250,237,.72); }
.field-story-top i { font-style: normal; opacity: .5; margin: 0 5px; }
.field-story-top span:last-child { font: 10px 'Noto Serif SC',serif; letter-spacing: .25em; }
.field-story-scenes { position: absolute; inset: 0; }
.field-story-scene { position: absolute; inset: 0; display: grid; grid-template-columns: 1fr minmax(300px,420px); align-items: center; gap: 9%; padding: 90px 11% 145px; will-change: transform,opacity; }
.field-story-copy { text-shadow: 0 2px 20px rgba(5,17,10,.35); }
.field-story-eyebrow { display: flex; align-items: center; gap: 10px; color: #d7e5c8; font: 9px 'Montserrat',sans-serif; letter-spacing: .18em; }
.field-story-eyebrow i { width: 27px; height: 1px; background: currentColor; }
.field-story-copy h2 { margin: 25px 0 22px; font: 400 clamp(34px,4vw,56px)/1.55 'Noto Serif SC',serif; letter-spacing: .12em; }
.field-story-copy p { max-width: 340px; color: rgba(246,250,237,.82); font-size: 12px; line-height: 2.25; letter-spacing: .1em; }
.field-story-signature { display: flex; align-items: center; gap: 12px; margin-top: 45px; color: rgba(237,246,228,.65); font: 8px 'Montserrat',sans-serif; letter-spacing: .18em; }
.field-story-signature span { width: 34px; height: 1px; background: currentColor; }
.field-story-glass { position: relative; width: 100%; aspect-ratio: 1 / 1.02; display: flex; flex-direction: column; padding: 22px; border: 1px solid rgba(245,255,250,.58); border-radius: 26px; background: linear-gradient(135deg,rgba(255,255,255,.22),rgba(219,239,226,.06) 40%,rgba(197,229,229,.13) 75%,rgba(255,245,221,.16)); box-shadow: inset 0 1px 2px rgba(255,255,255,.7),inset 1px 0 0 rgba(218,244,255,.25),0 18px 65px rgba(5,20,11,.16); backdrop-filter: blur(8px) saturate(1.25); -webkit-backdrop-filter: blur(8px) saturate(1.25); overflow: hidden; }
.field-story-glass::before { content: ''; position: absolute; inset: 0; pointer-events: none; border-radius: inherit; background: linear-gradient(115deg,rgba(255,255,255,.22),transparent 25%,transparent 68%,rgba(193,234,255,.1) 80%,rgba(255,227,191,.12)); }
.field-story-card-top,.field-story-card-bottom { position: relative; display: flex; justify-content: space-between; color: rgba(247,252,240,.86); font: 8px 'Montserrat',sans-serif; letter-spacing: .14em; text-shadow: 0 1px 6px rgba(10,30,16,.5); }
.field-story-card-mark { width: 10px; height: 10px; border: 1px solid rgba(245,255,240,.75); border-radius: 50%; }
.field-story-art { flex: 1; min-height: 0; position: relative; display: grid; place-items: center; }
.field-story-art-circle { position: absolute; width: 70%; aspect-ratio: 1; border: 1px solid rgba(245,255,241,.28); border-radius: 50%; }
.field-story-art img { position: absolute; inset: 0; width: 100%; height: 100%; object-fit: contain; filter: brightness(1.12) drop-shadow(0 1px 2px rgba(255,255,240,.35)); }
.field-story-nav { position: absolute; left: 11%; right: 11%; bottom: 78px; display: flex; align-items: center; gap: 28px; }
.field-story-nav button { display: flex; align-items: center; gap: 9px; padding: 8px 0; border: 0; background: none; color: rgba(246,250,238,.5); font-size: 10px; letter-spacing: .08em; transition: color .3s; }
.field-story-nav button.is-current,.field-story-nav button:hover { color: #fff; }
.field-story-nav-number { font: 9px 'Montserrat',sans-serif; }
.field-story-nav-line { width: 25px; height: 1px; background: currentColor; transition: width .3s; }
.field-story-nav button.is-current .field-story-nav-line { width: 48px; }
.field-story-scroll { position: absolute; right: 6%; bottom: 39px; color: rgba(246,250,238,.58); font: 8px 'Montserrat',sans-serif; letter-spacing: .15em; }
.field-story-scroll span { margin-left: 10px; font-size: 15px; }
@media (max-width: 760px) {
 .field-story-stage { min-height: 660px; }
 .field-story-frame { inset: 10px; border-radius: 18px; }
 .field-story-top { top: 29px; left: 7%; right: 7%; }
 .field-story-scene { grid-template-columns: 1fr; grid-template-rows: auto minmax(190px, 34vh); gap: 12px; padding: 82px 9% 118px; }
 .field-story-copy h2 { font-size: clamp(30px,7vw,42px); margin: 12px 0 10px; line-height: 1.4; }
 .field-story-copy p { max-width: 360px; font-size: 11px; line-height: 1.9; }
 .field-story-signature { display: none; }
 .field-story-glass { justify-self: center; height: 100%; width: min(100%,340px); aspect-ratio: auto; padding: 15px; border-radius: 20px; }
 .field-story-nav { left: 9%; right: 9%; bottom: 60px; gap: 16px; justify-content: space-between; }
 .field-story-nav button { gap: 5px; font-size: 9px; }
 .field-story-nav-line { width: 12px; }.field-story-nav button.is-current .field-story-nav-line { width: 20px; }
 .field-story-scroll { bottom: 25px; font-size: 7px; }
}
@media (prefers-reduced-motion: reduce) {
 .field-story-stage { height: auto; min-height: 0; overflow: visible; }
 .field-story-landscape,.field-story-shade { position: absolute; }
 .field-story-scenes { position: relative; }
 .field-story-scene { position: relative; min-height: 80svh; }
 .field-story-top { z-index: 2; }.field-story-frame { display: none; }
 .field-story-nav { position: sticky; bottom: 0; z-index: 3; padding: 12px 9%; background: rgba(16,32,20,.85); }
 .field-story-scroll { display: none; }
}
`
