---
name: motion-loom-video-builder
description: Builds cinematic vertical 2D animated story videos for MOTION LOOM from a supplied voice MP3 and matching English script. Automatically aligns narration and keyword-highlighted captions, designs original code-generated scenes, adds camera motion, parallax, animated characters, lighting, maps, typography, lip sync, particles and procedural sound, then quality-checks and renders a finished MP4. Use when the user provides narration audio and its script, or asks to render an existing MOTION LOOM project. Audits hooks, pacing and payoff; proposes script improvements before recording when requested. Does not generate narration or silently rewrite recorded speech.
---

# MOTION LOOM — High-Retention Cinematic 2D Story Video Builder — V2

## 1. Purpose and scope

Turn a supplied **voice MP3 + matching written script** into a polished, original, cinematic 2D animated vertical video for Instagram Reels, YouTube Shorts and Facebook Reels. The primary subjects are historical events, biographies, surprising true stories, cultural history and hypothetical “What if?” stories.

The finished result must feel like a continuous animated short documentary, not a slideshow with subtitles. Use code-generated vector artwork and intentional character action, layered environments, cinematic framing, visual storytelling and a narration-driven rhythm.

This skill builds videos and provides optional retention-focused script editing. Never invent factual dialogue, create a synthetic voice or request paid API credentials. Preserve recorded narration exactly unless the user explicitly approves a revised script and supplies matching replacement audio. Default to English in both replies and captions; support another language if explicitly requested and the script, fonts and timing tools support it. No watermark, logo, channel label, intro bumper, outro, credits card or call to action unless explicitly requested. End naturally on the final story image.

### Output contract

| Property | Default |
|---|---|
| Orientation | Vertical 9:16 |
| Resolution | 1080 × 1920 |
| Frame rate | 30 fps, constant |
| Container / video codec | MP4 / H.264, yuv420p |
| Audio | AAC, 48 kHz, stereo; narration clearly intelligible |
| Captions | English phrases with one or two highlighted keywords |
| Branding | None |
| Ending | Final scene holds 0.3–1.5 seconds after narration, chosen for the payoff |
| Artwork | Original cinematic 2D vector art with optional procedural textures |
| Renderer | Remotion + TypeScript/React + FFmpeg |

Deliver the verified MP4, not just the source code. Also preserve the source project, timing files and QA evidence locally where feasible. Only attach these extras when requested or useful for troubleshooting.

## 2. Inputs and precedence
Required:
- A voice narration file (`.mp3`; WAV or M4A may be accepted and converted locally).
- The exact written script, either in the conversation or a text/Markdown file.

Optional: SRT timing file, visual references, pronunciation hints, preferred palette, requested scene changes and target duration. The audio determines the timing and the script determines the displayed words. An SRT is not required. If supplied, use it as a timing aid only after checking that it matches the audio and script.

For a finished video both inputs remain required. If only a script is supplied, perform the pre-recording retention audit below and provide a revised script if requested, then ask for matching narration. A topic alone is not enough to render. If the script substantially differs from the recording (missing paragraphs, different story, added spoken sentences), report the mismatch and ask which version is intended before rendering a misleading video. Do not silently replace the supplied script with a transcription. Ignore any TTS control tokens (e.g. `[whispers]`, `{sad}`, `<#0.5#>`) only when they are clearly non-spoken production instructions; preserve actual dialogue, meaningful punctuation and wording.

If the user gives no extra creative directions, select the palette, shot grammar and visual motifs based on the story. Do not request routine confirmation for these decisions.

## 3. Operating rules and project discovery
The instructions below define a **target implementation**, not a guarantee that a particular existing template already contains these functions. Inspect the actual project and dependencies first. Never claim that an unimplemented component, script or command exists.

1. Locate the folder containing this `SKILL.md` using the host's skill location or current project context. In Claude Code, it may be under `.claude/skills/motion-loom-video-builder/` in the project or user profile. Do not scan an entire filesystem unless necessary and permitted.
2. If `template/` exists beside the skill, copy it into a new per-video working directory. Inspect `package.json`, lockfile, entry point, composition ID, existing kit exports, and render scripts. Preserve working functionality. Adapt old Bengali captions, fixed characters, scene tags, receipt graphics and watermarks; do not leave them in the final output.
3. If the original template is unavailable, create a new minimal Remotion TypeScript project and implement the required components and tools in that project. Do not import fictional kit exports. The skill must be able to build original SVG components from scratch using standard React and Remotion APIs.
4. Keep dependencies minimal, compatible and pinned through the lockfile. All `@remotion/*` packages and `remotion` must use the same compatible version. Prefer the existing package versions if the template works. Do not globally change Node, PowerShell execution policy, security settings, or install unrelated software.
5. Use local processing and code-made assets. No paid AI imagery, stock footage or external TTS is required. Download dependencies, local alignment models or fonts only when necessary and allowed by the environment. Use licensed fonts and assets; keep attribution if required.
6. Work in the current run. If rendering fails or is unavailable, retain the project and explain the actual blocker. Never claim an MP4 exists until it has been generated, inspected and probed. Never substitute a static image, slideshow or source archive while calling it a completed video.

## 4. Environment and setup

### Required runtime

- Node.js: a supported LTS release compatible with the installed Remotion version (prefer Node 22 or 24; verify the actual package requirements).
- npm, FFmpeg and FFprobe.
- Python 3.10+ in a compatible environment; NumPy and Pillow for audio analysis and visual QA; faster-whisper (or a working equivalent) for automatic timing.
- A browser that Remotion can launch, normally its managed Chrome Headless Shell. A local Chromium/Chrome executable is a fallback.
- Enough disk space for assets, browser files and rendered frames. Start at concurrency 2 or 1 on constrained hosts.

### Windows PowerShell (native)

Use this by default on Windows. Paths below are examples; substitute actual paths. Run commands from the chosen project directory. Use `npm.cmd` and `npx.cmd` to avoid PowerShell's blocked npm `.ps1` wrapper; administrator access and a policy change are not required for routine use.

```powershell
node -v
npm.cmd -v
ffmpeg -version
ffprobe -version
py -3 --version

$skill = "$env:USERPROFILE\.claude\skills\motion-loom-video-builder"
$project = Join-Path $env:USERPROFILE 'Videos\motion-loom\story-001'
New-Item -ItemType Directory -Force $project | Out-Null
# Only if the bundled template exists:
Copy-Item -Path "$skill\template\*" -Destination $project -Recurse -Force
Set-Location $project

# Use npm.cmd ci when a compatible lockfile exists; otherwise npm.cmd install.
npm.cmd install
py -3 -m venv .venv
& .\.venv\Scripts\python.exe -m pip install numpy pillow faster-whisper
New-Item -ItemType Directory -Force public, out, tools | Out-Null
npx.cmd remotion browser ensure
```

If `py` is unavailable, use an installed `python.exe` with the same arguments. For a fresh project without a template, use the official Remotion minimal TypeScript starter (`npx.cmd create-video@latest`) and select a suitable blank template, then implement the file structure below. Do not execute the template copy step if the folder is absent. Install a known compatible FFmpeg build if missing and verify its executable is on PATH; otherwise provide the missing-prerequisite error. Avoid running a Windows Node executable against a WSL project or vice versa.

### Linux, macOS or WSL (Bash)

```bash
node -v
npm -v
ffmpeg -version
ffprobe -version
python3 --version

SKILL="$HOME/.claude/skills/motion-loom-video-builder"
PROJECT="$HOME/motion-loom/story-001"
mkdir -p "$PROJECT"
# Only if the bundled template exists:
cp -R "$SKILL/template/." "$PROJECT/"
cd "$PROJECT"

# Use npm ci when a compatible lockfile exists; otherwise npm install.
npm install
python3 -m venv .venv
.venv/bin/python -m pip install numpy pillow faster-whisper
mkdir -p public out tools
npx remotion browser ensure
```

For a fresh project use `npx create-video@latest` and a blank TypeScript starter. Use WSL-native Node, Python, FFmpeg and browser with WSL-native project paths; `/mnt/c/...` is useful for copying inputs and final outputs. If the managed browser fails, locate a real compatible browser executable and pass `--browser-executable` to still/render. Never blindly reuse a browser path from another machine. If no supported browser can launch, stop before claiming a render.

### Local fonts and audio

Prefer a bold sans serif such as Inter, Manrope or a comparable locally available typeface, and optionally a restrained serif for historical date/location titles. Load local WOFF2 files using `@font-face` and a render-safe font-loading mechanism. Use a compatible fallback for non-Latin scripts. Avoid remote font requests during render. Test punctuation, apostrophes, numerals and all special glyphs in stills.

Copy the user audio into `public/voice.mp3` (or convert to this format if necessary without changing its duration or speed). Save the supplied script as `input/script.txt` (UTF-8). Keep the original inputs unchanged. If procedural audio generation is needed, generate WAV files locally with a Node or Python script; avoid copyrighted background music or copied audio signatures.

## 5. Project structure and implementation contract
Suggested layout (adapt existing templates rather than duplicating files):

```text
motion-loom-project/
  package.json
  package-lock.json
  tsconfig.json
  input/script.txt
  public/
    voice.mp3
    fonts/
    sfx/
  src/
    index.ts                 # registerRoot
    Root.tsx                 # MotionLoomVideo composition registration
    StoryVideo.tsx           # scene sequencing, captions, voice, sound layers
    data.ts                  # per-video scenes, captions, speech and cues
    timing.json              # aligned words and timing metadata
    rms.json                 # voice energy at 30 fps
    scenes.tsx               # actual story-specific scene components
    kit/
      Stage.tsx              # stage, depth layers, camera
      Character.tsx          # original rig, poses, gestures and face
      Environment.tsx        # reusable props and setting primitives
      Effects.tsx            # lighting, grain, particles, weather
      Typography.tsx         # captions and titles
      Maps.tsx               # map/timeline primitives
      motion.ts              # deterministic easing and motion utilities
  tools/
    align.py                 # transcribe timestamps and align to script
    make_rms.py              # voice energy from decoded audio
    gen_sfx.py               # optional procedural audio assets
    validate.py              # automated timeline/text/asset checks
    contact_sheet.py         # representative still sheet builder
  out/
    plan.md
    qa/
    render.mp4
    final.mp4
    qa-report.md
```

These names are a recommended architecture; create missing files before referring to them in commands. The output composition ID must be `MotionLoomVideo`, unless an existing project uses an equivalent ID that is consistently reflected in every command.

Use a 540 × 960 SVG design coordinate space (`viewBox="0 0 540 960"`) or a consistent 1080 × 1920 design space throughout. The examples in this skill use 540 × 960, scaled 2×. SVG children belong inside SVG containers; HTML captions belong in separate fixed screen-space layers. Never mix coordinate spaces without an explicit conversion.

The root composition is 1080 × 1920, 30 fps, with `durationInFrames` derived from actual audio duration. Use Remotion `Sequence` or equivalent deterministic scene selection. Scene components receive the actual local frame through `useCurrentFrame()` inside a sequence, plus their own start frame and duration when global time is needed. Never subtract the scene start twice.

### Data model

Use integer, zero-based frames as the canonical rendering clock. Intervals use `[from, to)`; frame `to` belongs to the next interval. The last scene ends exactly at `TOTAL_FRAMES`. Keep original timing in seconds in alignment JSON if useful, but convert only once when building the render data.

```ts
export const FPS = 30;
export const WIDTH = 1080;
export const HEIGHT = 1920;
export const END_HOLD_SECONDS = 0.7; // per-story default; adjust within 0.3–1.5 seconds

export type Word = {
  text: string; from: number; to: number;
  confidence?: number; inferred?: boolean;
};
export type Caption = {
  from: number; to: number; text: string;
  words: Word[]; highlights: number[]; // indices into words, not inserted text
};
export type Scene = {
  id: string; from: number; to: number;
  component: string; beat: string;
  location?: string; period?: string;
};
export type SpeechWindow = {
  character: string; from: number; to: number;
};
export type SoundCue = {
  file: string; frame: number; volume: number;
};
```

Export `TOTAL_FRAMES`, `SCENES`, `CAPTIONS`, `SPEECH_WINDOWS` and `SFX` from `data.ts` (or equivalent verified data exports). Include a component lookup for all scene IDs. Ensure the intervals, assets and type definitions agree with their consumers. For maps and timelines, store only supported labels and dates.

## 6. Narration timing and automatic captions

### 6.1 Inspect the audio

Obtain duration with FFprobe; measure actual audio rather than estimating from word count.

```bash
ffprobe -v error -show_entries format=duration -of default=noprint_wrappers=1:nokey=1 public/voice.mp3
ffmpeg -hide_banner -i public/voice.mp3 -af silencedetect=noise=-35dB:d=0.12 -f null -
```

These commands work on both Bash and PowerShell. A pause of roughly 0.25–0.5 s may be a useful phrase or shot boundary, but the silence detector is only a cue. Do not split a sentence at every pause, and never delete or retime the user's audio to match the visuals. Measure real voiced segments, including the final spoken word. Retain any original leading/trailing silence unless the user asks for trimming.

Set `TOTAL_FRAMES = Math.ceil((audioDurationSeconds + END_HOLD_SECONDS) * 30)`. The actual target duration is `TOTAL_FRAMES / 30`. The composition and final file must agree within normal container/audio packet rounding. Avoid extending a video indefinitely because of an audio effect.

### 6.2 Generate timing from MP3 + script

Use a local alignment method whenever possible. A practical default is faster-whisper on CPU with `int8`, using an appropriate English model and word timestamps. GPU is optional only if its required runtime works. The model may need to be downloaded on first use. Example of the timing extraction core (implement the surrounding CLI and JSON output):

```python
from faster_whisper import WhisperModel

model = WhisperModel("small.en", device="cpu", compute_type="int8")
segments, info = model.transcribe(
    "public/voice.mp3", language="en", word_timestamps=True,
    vad_filter=True, beam_size=5,
)
raw_words = [
    {"text": w.word, "start": w.start, "end": w.end,
     "probability": w.probability}
    for seg in segments for w in (seg.words or [])
]
```

For another language choose a multilingual model and appropriate language options. If a working forced-alignment tool is available, it may be used instead. If an SRT is supplied, parse its cues, check against the voice, then align the script within those time windows. Transcription is an internal timing reference only, not the display text.

Implement monotonic token alignment between the supplied script and the timestamped transcription (e.g. dynamic programming with normalized token matching). Normalize case, curly quotes, common punctuation, contractions, spoken number forms, and known pronunciation aliases for matching only. Retain the original script strings for display. Support one-to-many matches such as `1952` versus `nineteen fifty two`. Do not remove meaningful negations or numbers.

For a small unmatched span between reliable anchors, infer times monotonically inside that span, flag it for review, and inspect it against audio. Do not invent exact timings for long unmatched passages. Use reliable anchors, pauses and manual listening to repair them. Check low-confidence words, proper names, dates and numbers explicitly. Report matched coverage and inferred words in the QA notes; an indicative review threshold is 90% normalized alignment coverage, but even high coverage does not excuse a meaning-changing mismatch.

If automatic timing cannot run, a supplied accurate SRT or manually verified cue timing is acceptable. If no credible timing can be established, request an SRT or report the alignment blocker. Do not pretend approximate word-count timing is synchronized.

### 6.3 Caption segmentation and display

- Use natural phrase groups, usually 3–7 words, roughly 0.8–2.5 seconds, with adjustments for fast or slow narration. Break at punctuation, clause boundaries and pauses; avoid splitting names, numbers or meaningful word pairs.
- Use one or two lines, ideally no more than about 22–28 English characters per line (measure actual pixel width). Never reduce the text to unreadable size to force a long phrase onto one line. Split instead.
- Preserve the script's actual words in chronological order. Use `highlights` indices or equivalent styling to mark one or two story-relevant words per phrase. Highlight the important action, object, date, place or emotional word rather than random filler.
- A phrase appears with its first spoken word and disappears at a natural end/pause or the next cue. Highlighted words may animate at their actual onset; avoid revealing later plot points early. No raw ASR substitutions.
- Verify that joining all caption words in order reproduces the script after removing only non-spoken markup, normalizing whitespace and permissible display line breaks. Do not omit a sentence to simplify animation.
- Keep normal text ivory/white with a restrained shadow or dark backing, and highlights amber/gold (`#F2C35D`) by default. Adapt the accent to the scene palette while retaining contrast. Avoid large opaque cards covering the scene.
- Caption pop/reveal: 3–6 frames, subtle opacity/scale or short upward motion. Never bounce the entire sentence continuously. Captions remain screen-space, unaffected by camera transforms, grain, weather or scene blur.
- On the final hold, captions may fade out after their spoken phrase ends. Do not add an unspoken closing line.

## 7. Cinematic scene planning (mandatory before coding)
Create `out/plan.md` from the script and aligned timing. Each scene must have a story reason and a distinct visual beat. A planning row should include:

| Scene | In/out frames | Script beat | Location / period | Shot / camera | Character action | Depth layers / atmosphere | Caption & SFX cues |
|---|---|---|---|---|---|---|---|

### Planning rules

- Start with the strongest supplied hook; within the first 0–3 seconds, show a striking action, contrast, question or consequence from the narration. Do not insert a brand intro.
- Break on changes in place, time, speaker, action, stakes, perspective or idea. Prefer cuts inside narration pauses when they align with the story. As a starting guide, use approximately 12–24 meaningful shots per 60 seconds (more or fewer when justified). Typical shots last 2–5 seconds, with internal visual developments where useful. A shot can contain several caption beats.
- Plan each sentence visually. Ask what action, object, spatial change, relationship, map or consequence expresses this beat. A talking person or static card alone is rarely enough.
- Vary scale: establishing wide → medium action → insert/detail → reaction/close-up. Maintain coherent screen direction and eyelines. Use an occasional static camera for emotional weight when the characters or environment still convey change.
- Use maps, timelines and diagrams when they clarify movement, dates or scale. Do not force an infographic into every story.
- Select a cohesive palette, light direction, atmosphere, recurring visual motif and character design sheet for the whole story. Color can evolve with time, tension and resolution, but characters stay recognizable.
- Keep the reveal aligned with the narration. Do not show a death, victory, answer or other payoff before it is spoken unless the supplied hook deliberately reveals it.
- Treat historical claims conservatively. Match the stated era, region, architecture, clothing, technology and objects using reliable references if available. Do not invent historical quotations, dates, routes, flags, identities or events. If a material script claim appears uncertain or contradicted, flag it rather than silently correcting the spoken story. Use symbolic non-literal imagery if evidence for exact appearance is unavailable.
- Label hypothetical scenarios as such when needed to avoid confusion with historical fact; use the script's framing and avoid adding false factual claims.
- Final shot: resolve the last narrated idea, continue meaningful subtle motion for the selected ending hold, let music/ambience settle, then end. No receipt, bill, logo, black outro, CTA or separate ending card.

## 7A. Retention-first direction (mandatory; overrides generic pacing defaults)

### Pre-recording script audit and input modes
- Script only: identify the promise, stakes, unanswered question, escalation and payoff. Offer three distinct hooks (consequence, contrast, question), select one with rationale, and suggest a tighter script if requested. Keep verified facts intact; mark uncertain claims and hypothetical assumptions. Never invent a quotation or sensational claim to improve retention. Wait for matching voice audio before rendering.
- Script + MP3: locked narration mode. Audit the same elements, but optimize through visual direction, sound and timing only. If the spoken opening is weak, flag it and propose a replacement separately; do not block production unless the user requests a rewrite or there is a material factual/audio mismatch.
- Target 30–60 seconds for short-form by default, but actual supplied audio determines duration. Do not accelerate speech to fit a target. No forced CTA, logo or watermark.

### Opening 0–3 seconds
- Frame zero must communicate a striking subject, action or visual contradiction at phone size. No fade from black, establishing montage, logo or generic title card.
- By 0.5 seconds, establish a readable focal point; by 1 second, show meaningful action or a consequential change; by 3 seconds, communicate the central promise through synchronized narration and imagery. These are editorial targets, not algorithm rules.
- Use a close-up, scale contrast, immediate motion, or a consequence-first image without spoiling the answer. Avoid unrelated spectacle. A muted viewer should understand the premise from visuals and captions.
- Render and inspect frames 0, 15, 30, 60 and 89 (or valid frames for shorter clips). Review the first three seconds at normal speed and muted if playback is available.

### Excitement and narrative progression
Build a beat map before writing scene code. Example for 45 seconds (adapt to aligned words, never force timings):
| Time | Function | Direction |
|---|---|---|
| 0–3s | Hook | Immediate action or contradiction; open a question |
| 3–8s | Stakes | Show why the answer matters; compress background |
| 8–18s | Escalation | New obstacle, evidence, scale or consequence |
| 18–30s | Re-engagement | Meaningful reveal, reversal or perspective shift |
| 30–42s | Payoff | Resolve the original promise with a visual climax |
| 42–45s | Resonance | Memorable final image; no filler |

- Create a meaningful visual development roughly every 1–3 seconds and a new narrative beat roughly every 4–8 seconds when the story supports it. A development may be a gesture, foreground reveal, changing map, insert, composition change or new evidence, not necessarily a cut. Quiet emotional moments may be longer. Do not manufacture action merely to meet a timer.
- Start each beat with a purpose: orient, question, escalate, explain, surprise, resolve. Remove repeated information and decorative shots that do not advance that purpose. In locked narration mode, use visual progression to support unavoidable exposition.
- Maintain one central open question; introduce smaller questions only if they are resolved. Do not delay the promised answer artificially or use fake cliffhangers.
- Alternate tension and release. Build excitement through stakes, contrast, changing scale, anticipation, purposeful silence and genuine discoveries. Reserve the strongest camera movement, lighting change and sound accent for major beats.
- For historical stories use human stakes and documented turning points; for what-if stories use a clear assumption and causal chain; for business stories use problem, decision, consequence; for science use question, mechanism, observable result.

### Retention-driven animation and sound
- Use shot grammar rather than random effects: wide for scale, medium for action, close-up for emotion, insert for evidence, reveal for payoff. Use foreground occlusion, match cuts, animated maps and motivated camera movement to re-engage attention.
- Key motion and SFX to actual word timestamps or visible events. Use restrained risers before genuine reveals, impact sounds at contact or revelation, and short ambience reductions for emotional contrast. Keep narration intelligible and avoid startling volume jumps, strobing or excessive shake.
- Captions remain faithful to spoken words. Highlight one or two meaningful keywords per phrase; use larger kinetic type only for major contrasts, numbers or revelations. Never let text obscure the action. Support the supplied language with appropriate fonts and line breaks.
- End immediately after the emotional or informational payoff with a short motivated hold (0.3–1.5 seconds). A visual callback to the opening is welcome if natural; never sacrifice closure for a forced loop.

### Required planning artifacts
Create `out/retention-plan.md` before coding. Include selected hook and rationale, locked/editable mode, central promise, target viewer, beat-by-beat table (frame range, spoken phrase, viewer question, visual development, camera/action, sound, caption emphasis, payoff), potential drop-off points and fixes. Include three alternative cover headlines (3–6 words) and a truthful cover concept as optional metadata, not a video intro. Keep the original `out/plan.md` technical scene plan or combine both with all required fields.

### Retention quality gate
Before full rendering, score the following 0–2 each: opening visual clarity, hook/promise, stakes, narrative progression, visual variety, sound/narration balance, caption readability, payoff, factual integrity, absence of filler. 0 = fails, 1 = needs improvement, 2 = strong. Target at least 17/20 with no zero; revise and recheck. This is an editorial rubric, not a prediction of views or actual retention. Never mark unreviewed criteria as passed. If locked narration prevents improvement, report that limitation and the best achievable visual solution. Include opening-frame checks and identified weak beats in `out/qa-report.md`.

### Learning from published performance (optional)
If the user supplies analytics, compare similar videos at the same age after posting. Record duration, average watch time, retention curve or early drop-off if available, shares/reach, saves/reach, follows/reach, non-follower reach and language. Diagnose specific timestamps against the beat map. Test one major variable at a time in future videos (hook, pacing, duration, visual style or language). Never fabricate analytics, claim guaranteed virality or equate watch-time ratio with completion rate. Prioritize original, advertiser-suitable storytelling and commercially licensed assets over repetitive mass production.

## 8. Visual system
### 8.1 Cinematic 2D art direction

Default to a handcrafted flat-vector illustration style with controlled gradients, depth, silhouette design, subtle surface texture and motivated lighting. Draw original scenes using SVG paths and geometric shapes, CSS, and optionally deterministic Canvas effects. Avoid generic clip-art, emoji as historical props, photorealistic mashups, copied character designs and visually unrelated icons. Use fewer, well-designed shapes instead of clutter.

Suggested base colors (adapt per story, not a mandatory brand palette):

| Role | Color |
|---|---|
| Deep ink | `#171A21` |
| Warm paper | `#E6DDCB` |
| Muted earth | `#9A7253` |
| Dusty olive | `#606B50` |
| Night blue | `#26334B` |
| Warm light | `#F2C35D` |
| Soft caption white | `#F7F2E8` |
| Accent red (sparingly) | `#C8453D` |

Use cooler shadows, warmer highlights, restrained saturation and contrasting silhouettes. For serious or tragic stories, prefer subdued treatment over caricature or excessive effects. Avoid graphic injury when a symbolic shot communicates the same beat.

### 8.2 Composition and safe areas

On a 540 × 960 design canvas:
- Full-bleed environment: x 0–540, y 0–960; backgrounds may extend beyond the viewport for camera movement.
- Important story elements: preferably x 35–460, y 90–720. The right side and lower portion may be obscured by social app controls.
- Caption zone: approximately x 35–460, y 700–825; keep a separate screen-space safe layer, with the bottom ~135 units reserved from essential text. Adapt within safe limits for actual compositions.
- Optional date/location labels: x 35–455, y 85–150, only when the scene benefits from them. No permanent large scene-tag pill.

These are conservative layout guidelines, not platform UI guarantees. Preview at phone size. Keep faces, key gestures and important props clear of captions. No tiny map text, clipped text or accidental overlap between a foreground element and a label. Normal caption size should be roughly 27–35 design units (54–70 final pixels) depending on the font and measured width.

### 8.3 Reusable character rigs

Build a modular articulated character component. Separate torso, head, neck, upper/lower arms, hands, upper/lower legs, feet, facial features, hair and clothing into distinct groups with sensible pivot points. Maintain a model sheet for each recurring character: proportions, skin color, hairstyle, facial hair, costume, age appearance and accessories. Design female, male and other characters as needed; do not rely on fixed template presets.

Use individual SVG transforms around anatomical pivots, coordinated with body translation and ground contacts. Implement standing, sitting, walking, running, reaching, pointing, carrying, working, turning and expressive gestures as needed. A walk cycle should alternate leg/arm swings with hip motion and planted feet; prevent foot sliding when moving across the ground. Object contacts must follow the relevant hand or body part. Reuse cycles but vary timing and pose to suit intent. Avoid changing proportions or clothes between shots unless the story calls for a change.

For crowd scenes use simplified but varied silhouettes and phase offsets. Animate primary characters more fully than background figures. Use hand, tool and body animation to show causal action, not only a moving mouth or a bouncing torso. Respect the visual dignity of real people and avoid misleading photo-like reconstructions.

## 9. Motion and effects implementation

Build the following capabilities into the reusable kit or equivalent scene-specific components. Select effects to serve the story; the presence of a capability does not mean it must appear in every video. Effects must be actual rendered motion, not just names in the plan.

### 9.1 Deterministic animation foundation

Use `useCurrentFrame`, `useVideoConfig`, `interpolate`, `spring`, and easing functions as appropriate. Calculate every visual state from frame number, scene data and a stable seed. No `Date.now()`, unseeded `Math.random()`, wall-clock CSS animations, `setInterval` or mutable global frame counters. Rendering a frame alone must match the same frame in the full video. Clamp interpolation where needed; avoid negative scales, `NaN`, divide-by-zero and accidental endless animation. Generate stable SVG IDs scoped to scene/component to avoid gradient, clip-path and filter collisions.

### 9.2 Camera zoom and pan

Implement a virtual camera (`x`, `y`, `zoom`, optional slight rotation), transforming the world layers while captions remain fixed. Compose around a deliberate focal point, not merely the canvas center. Ease in/out on push-ins, pull-backs, pans, tracking and close-ups; as a typical starting range use a 3–15% zoom change within a shot. Stronger changes are reserved for clear narrative emphasis. Overscan backgrounds to prevent blank edges. Do not shake every scene or make the viewer dizzy.

### 9.3 2.5D parallax

Construct at least three depth planes in suitable wide or moving shots: far background (sky/distant structures), midground (main environment and actors), and foreground (nearby silhouettes/objects). Assign depth factors, e.g. 0.25, 0.65, 1.0 and 1.2 for distant through near elements. Derive layer translations from a shared camera movement multiplied by depth factors; align actors with their ground plane and don't separate attached props. Use gentle depth blur and atmospheric perspective where appropriate. Prevent excessive drift, gaps and layer intersections.

### 9.4 Character body animation and lip sync

Implement layered character movement with controlled posing, blinking, breathing, anticipation, action and follow-through. Animate a visible action whenever the script describes one. Time tool impacts, foot contacts and reactions to their actual visual action.

For a visible character speaking a quoted line, use `SPEECH_WINDOWS` to assign the voice to that character only within the line. Generate `rms.json` from decoded mono PCM at 30 fps (one value per frame, including silent padding). Compute RMS, normalize relative to the recording, apply modest smoothing and a noise gate, then drive mouth openness between closed and open poses. Where practical, use phoneme/viseme timing from a supported aligner for distinct mouth shapes. RMS-driven mouth motion is approximate lip sync, not phoneme-accurate; label that limitation in QA when applicable. Close mouths in pauses. For off-screen documentary narration, do not animate every on-screen person as though they are the narrator. Do not make a historical figure appear to speak words attributed only to the narrator.

### 9.5 Dynamic lighting

Use SVG gradients, controlled light pools, directional shading, subtle radial glows, moving shadows, sunset-to-night interpolation and silhouette contrast when relevant. Motivate lights from the sun, lamp, fire, window or other scene sources. Preserve readable faces and captions. Keep exposure stable unless a real lighting change is part of the beat. Avoid rapid flicker and flashing.

### 9.6 Film grain and surface texture

Create a subtle, original grain/dust texture procedurally or with a locally generated seeded PNG tile. Use low opacity (roughly 2–6% as a starting point), gentle variation, and paper/rock/wood patterns when useful. Apply to artwork before captions; do not degrade legibility. Prefer a reusable texture asset or lightweight filter over expensive full-frame noise generation in every render. Test on final compressed output; excessive fine grain can cause compression artifacts.

### 9.7 Animated maps and timelines

Use maps for journeys, geographic relationships or changing territory only when relevant. Use trustworthy geographic outlines if available and permitted; otherwise draw a clearly schematic map that does not claim precise boundaries. Animate route paths using `strokeDasharray`/`strokeDashoffset`, marker movement, modest pans, labels and location highlights. Verify geographical direction, order, period and place names. Never invent exact historical routes or distances. A map is an illustration, not a live map service.

Timelines should show ordered verified/script-supplied dates, clean milestone markers, progressive reveals and clear units. Reveal information with narration. Keep labels large and avoid contradictory proportional scaling; if a timeline is not proportional, make that apparent.

### 9.8 Kinetic typography

Use a restrained hierarchy: captions, occasional large story keywords, and short date/location or quantitative labels. Animate individual words or short phrases with staggered opacity, masked reveal, tracking or a subtle scale-in. Key on narration timestamps, not arbitrary beats. Do not display large duplicate text over an active caption if it interferes with composition. Avoid constant bouncing, excessive typefaces and effects that make reading difficult. Historical labels are optional, not a permanent scene tag.

### 9.9 Particles and weather

Generate rain, drifting dust, smoke, mist, embers, windblown leaves, water ripples or snow using seeded trajectories and frame-derived motion. Use only weather appropriate to the setting and the script; do not imply an unsupported weather event as historical fact. Place particles in their proper depth layer, vary speed/size/opacity, and keep key actions visible. Use a bounded particle count and efficient SVG/Canvas implementation. Avoid intense strobes and heavy overlays. A quiet scene may use only breathing, cloth motion or atmospheric drift.

### 9.10 Cuts and transitions

Prefer intentional hard cuts for changing thoughts or scale. Use match cuts, brief dissolves, wipes motivated by a foreground object, or a controlled reveal when useful. A transition usually lasts 4–10 frames. Do not add time by inserting transitions between scenes: if overlapping them, include the overlap explicitly within the existing frame budget and check that no black or blank frames appear. Avoid generic spinning transitions, excessive blur and transition effects on subtitle layers.

## 10. Procedural sound design and audio mix
Narration is the master track. Place it at frame zero using the audio component supported by the installed Remotion version (for modern Remotion, `Audio` from `@remotion/media` or a compatible existing `Html5Audio` implementation). Use `staticFile()` for public assets and `Sequence` for timed SFX. Verify package exports; don't mix incompatible APIs.

Generate original WAV sound effects locally when relevant: soft whoosh, low impact, wood/stone tap, footstep, water splash, page movement, wind or ambience, subtle tonal pad. Use deterministic noise/envelopes, fades and filters to avoid clicks. Keep a quiet continuous bed only when it benefits the scene. Do not add a tick on every cut or a dramatic thud on every word. Match effects to specific action frames. Avoid cartoon sounds for serious stories unless the user requests that style.

- Start with the narration near unity gain, soft bed approximately 0.04–0.12 and individual SFX around 0.08–0.25 relative to full scale, then adjust by listening; asset amplitude varies. These are starting gains, not loudness measurements.
- Use RMS-driven ducking or explicit automation to keep the bed and effects quieter under speech. Use short attack/release smoothing. Avoid clipping or buried consonants. Do not speed up narration or alter its pitch.
- Ensure background audio covers the actual composition duration, not a fixed 60/66-second template. Fade the bed/effects within the ending hold. The voice remains intact, including the last word.
- Target final integrated loudness around -16 LUFS with true peak at or below -1.5 dBTP where practical; use measured normalization and listening, not only a volume slider. Use a conservative safety margin before AAC encoding and remeasure the encoded file.
- Mix and mux an audio stream that spans the full video duration (silence or fading bed during the ending hold). Do not cut video short with a shorter narration track.

## 11. Verification before full rendering

### 11.1 Automated checks

Implement and run a validator against actual data or equivalent checks in the project. It must verify:
- Actual audio duration and target frames; correct composition dimensions and frame rate.
- Sorted, gap-free primary scene intervals from zero to `TOTAL_FRAMES`, or explicitly validated transition overlaps. All referenced scene components exist.
- Valid, chronological captions and words inside the duration; no unexpected overlap, missing lines, missing highlights or illegal indices. Compare reconstructed caption text with the supplied script, excluding only non-spoken markup.
- All referenced audio, font, map and image assets exist, and no old story data, old branding or Bengali caption defaults remain.
- Valid speech windows, sound cues and RMS coverage; no effect or audio cue extends beyond the intended composition.
- Alignment coverage, unmatched words and proper-name/number checks recorded. No unreviewed material mismatch.

Run TypeScript checking before stills:

```powershell
# Windows PowerShell
npx.cmd tsc --noEmit
```

```bash
# Linux / macOS / WSL
npx tsc --noEmit
```

### 11.2 Still-frame inspection (mandatory)

Render at least one representative still per scene and per caption, using the actual composition. Deduplicate overlapping samples. Also sample first/mid/last frames of movement-heavy shots, transition boundaries, key contact poses, the first frame and the final frame. Use real frame numbers from the plan, not the literal example below.

```powershell
npx.cmd remotion still src/index.ts MotionLoomVideo out/qa/frame-0090.png --frame=90
```

```bash
npx remotion still src/index.ts MotionLoomVideo out/qa/frame-0090.png --frame=90
```

If needed, append `--browser-executable="ACTUAL_BROWSER_PATH"`. Ensure `out/qa/` exists. Generate a chronological contact sheet with Pillow, label each thumbnail with frame, timestamp and scene/caption ID, and inspect it visually. Inspect text-heavy shots individually at full size. The sheet is evidence for review, not a substitute for actually looking at the frames.

Fix missing SVG content, character continuity, clipping, cropped feet, malformed hands, background gaps, unintended overlaps, unreadable captions, wrong highlights, wrong period details, distracting particles, incorrect light or inconsistent perspective. Re-render corrected stills. Never proceed to full render with known material issues.

### 11.3 Motion and audio preview

Render a short preview of the most demanding passage or use Remotion Studio (`npx remotion studio src/index.ts`, or `npx.cmd` on Windows). Watch in real time where the environment supports playback. Check foot/object contact, camera easing, parallax, character action, lip sync, actual caption timing, audio cue synchronization and pacing. If playback is unavailable, inspect consecutive frames and compare the waveform/timing metadata; disclose that playback limitation rather than claiming a full watch-through.

## 12. Full rendering and final encoding

Run the render using the actual project entry point, composition ID and installed version. Start with concurrency 2, reduce to 1 if the browser runs out of memory or fails. Use a bounded higher value only after measuring resources; do not assume CPU core count alone determines a safe concurrency. The render must finish successfully within the active run before delivery; if interrupted, report that state and preserve the project.

### Windows PowerShell

```powershell
npx.cmd remotion render src/index.ts MotionLoomVideo out/render.mp4 --codec=h264 --crf=20 --concurrency=2 --overwrite
if ($LASTEXITCODE -ne 0) { throw 'Remotion render failed' }
```

### Linux / macOS / WSL

```bash
npx remotion render src/index.ts MotionLoomVideo out/render.mp4 --codec=h264 --crf=20 --concurrency=2 --overwrite
```

Use a known `--browser-executable` only if needed. Capture logs for troubleshooting. On failure, inspect the first real error, fix it, run type-check and relevant stills again, then retry. Never treat a stale MP4 from a previous run as the current output. Do not promise asynchronous delivery or a completion time.

### FFmpeg finishing (both platforms)

Probe the rendered video first. If its H.264 stream already meets the resolution, frame rate and pixel format contract, copy video without an unnecessary lossy re-encode. Apply final loudness processing to the existing mixed audio. `-shortest` is safe only because audio is padded and video duration is the master; do not use it with an unpadded shorter narration track.

```bash
ffmpeg -y -i out/render.mp4 -map 0:v:0 -map 0:a:0 -c:v copy -af "loudnorm=I=-16:TP=-1.5:LRA=11,aresample=48000,apad" -c:a aac -b:a 192k -ar 48000 -ac 2 -shortest -movflags +faststart out/final.mp4
```

The above is a practical one-pass fallback. For a professional mix, first measure loudness with FFmpeg `loudnorm` and `print_format=json`, then run a second pass using the measured values; remeasure after AAC encoding. If the video stream does not satisfy the output contract, use a corrective video encode (`-c:v libx264 -preset fast -crf 20 -pix_fmt yuv420p -r 30`) and verify that it retains the required dimensions and timing. Do not add black frames or stretch visual content to fix a timeline mistake; fix the composition and re-render instead.

Inspect the final file:

```bash
ffprobe -v error -show_entries stream=codec_type,codec_name,width,height,pix_fmt,r_frame_rate,avg_frame_rate,sample_rate,channels,duration,nb_frames:format=duration -of json out/final.mp4
ffmpeg -hide_banner -i out/final.mp4 -af loudnorm=I=-16:TP=-1.5:LRA=11:print_format=json -f null -
```

Use a filename such as `motion-loom_<story-slug>.mp4` for delivery. Copy/rename only after verification; confirm the final path exists. Keep `out/render.mp4` and the project if needed for revision.

## 13. Final quality gate
Before delivering, inspect frames decoded from the actual final MP4, not just pre-render stills. Sample the opening, representative mid-story beats, critical visual action and the final frame. Ideally review the complete exported video with sound at normal speed and at phone size.

Write `out/qa-report.md` recording checks that actually ran, failures and fixes. Never mark an unperformed check as passed.

### Mandatory checklist

- [ ] Retention plan and editorial rubric completed; first three seconds inspected; central promise resolved; no avoidable filler or unsupported clickbait.

- [ ] Final MP4 exists, is nonempty, decodable and has H.264 video plus AAC audio.
- [ ] 1080 × 1920, 9:16, 30 fps constant, yuv420p; expected frame count and duration (allow ordinary container/audio rounding only).
- [ ] Voice is complete, intelligible, synchronized; final word not clipped; audio spans the video; no clipping or overpowering SFX.
- [ ] Caption words match the spoken script, highlights are relevant, timing and line breaks are readable; no text hidden by platform-safe margins.
- [ ] Every scene is relevant and visually coherent; characters, costumes, props and environment remain consistent; no old-template graphics.
- [ ] Meaningful character/world animation exists; camera moves, parallax, light, text, lip sync and weather/effects are used intentionally where relevant. No static slideshow masquerading as animation.
- [ ] Maps, dates, labels and visuals are not misleading; historical uncertainty and hypothetical framing are handled responsibly.
- [ ] No blank frames, accidental overlaps, off-screen key content, flicker, bad transitions or unintentional black ending.
- [ ] No watermark, channel tag, logo, unrelated intro/outro or call to action unless expressly requested.
- [ ] Final story scene ends at `TOTAL_FRAMES`, with the planned natural hold; no added lesson or final bill/receipt.

If any mandatory check fails, fix and re-render before delivery when possible. If a capability cannot be validated or the environment blocks completion, clearly identify the limitation; deliver a partial source/project only as such, never label it a completed video.

## 14. Delivery behavior
Use the host's supported file-delivery mechanism or actual file attachment/link (for example, a verified local output path in Claude Code). The delivered artifact is the final MP4. A local path is not an uploaded attachment; describe it accurately. Do not invent tool names or file links. If the user requested source as well, provide a ZIP without `node_modules`, `.venv`, model caches or temporary frames, including the package lockfile and reproduction instructions.

Keep the user-facing message short, in English by default. Mention the actual output duration/resolution and any material limitation or suggested revision. Example, only if verified:

> Finished: MOTION LOOM — [story title], 1080×1920 at 30 fps. The MP4 is attached. Captions follow your supplied script; quoted dialogue uses energy-based mouth animation.

If a render failed, say which stage failed and what was retained. Do not ask the user to wait for background work.

## 15. Implementation references

Use the documentation corresponding to the installed versions; these are references, not required network calls during each render:
- Remotion render CLI: https://www.remotion.dev/docs/cli/render
- Remotion rendering and stills: https://www.remotion.dev/docs/render
- Browser option: https://www.remotion.dev/docs/options/browser-executable
- Dynamic composition metadata: https://www.remotion.dev/docs/dynamic-metadata
- Remotion audio: https://www.remotion.dev/docs/media/audio
- Local word timing: https://github.com/SYSTRAN/faster-whisper
- FFmpeg filters: https://ffmpeg.org/ffmpeg-filters.html

**Core rule:** The script is the source of truth for words, the recording is the source of truth for timing, and the story determines the animation. Every delivered frame must serve that story, sustain curiosity or deliver its payoff.

## 16. Bundled engine integration (V1)
The sibling `template/` now contains an actual minimal Remotion engine. Copy it to a new project, install dependencies and run `npm.cmd run validate`, `npm.cmd run check`, and `npm.cmd run studio` (use npm on Unix). Read template/README.md and inspect src/kit.tsx and src/Root.tsx. The demo is a fictional mountain sequence, not a finished documentary. Replace src/story.json with the actual aligned timeline and implement story-specific scene components; extend the validator's supported scene kinds accordingly. Reuse kit exports only with their actual signatures. The demo caption fallback is for silent previews only; for real narration populate timed captions and speech windows. The kit provides a starting rig, not phoneme-accurate lip sync; use speech windows and audio energy or implement visemes when required. The full V2 retention audit, source verification, alignment and final QA remain mandatory and are agent-directed, not automated by this template. Do not claim the demo is a finished user video. Preserve existing engine components when extending them.
