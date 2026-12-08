# MOTION LOOM Engine V1
A reusable Remotion starter with a 12-second silent-narration cinematic demo (procedural sound effects included). No API key needed. Windows: install Node 22, then open PowerShell in this template or a copy of it.

```powershell
npm.cmd install
npm.cmd run validate
npm.cmd run check
npm.cmd run studio
New-Item -ItemType Directory -Force out
npm.cmd run render
```

On Linux/macOS use npm instead of npm.cmd and mkdir -p out. Output: out/demo.mp4. First installation needs internet for npm and Remotion browser downloads. Review Remotion's applicable license for commercial use. Python is optional for regenerating bundled sound effects (`python tools/sfx.py`). FFmpeg and Python alignment tools are needed for the full skill workflow, not the demo.

## Authoring
- src/story.json: integer frame timeline, 30 fps, contiguous scenes, voice path relative to public, captions with from/to/text/focus, speech windows with from/to. Empty captions use demo scene text. Replace with actual aligned captions for narrated videos.
- src/kit.tsx: camera, depth layers, articulated character, speech-window mouth motion, weather, lighting, deterministic grain, route animation, timeline and keyword caption components.
- src/Root.tsx: scene registry/renderer, audio and captions. Extend Shot with original scene art and update tools/validate.mjs for new kinds. The bundled map is schematic, not geographically accurate.
- tools/sfx.py: deterministic procedural impact and rising sound.
- tools/validate.mjs: basic timeline and asset checks; not a substitute for full QA.

Camera and character motion are deliberately simple starter primitives. Lip motion is approximate, not phoneme alignment. The skill directs hook design, tension, shot changes and payoff; the engine does not autonomously rewrite stories, align speech or predict retention. Follow SKILL.md for real production, including alignment, source checks, stills, final audio mix and final MP4 verification. No rendered demo is included. Dependency installation and Remotion rendering could not be tested in the packaging environment because npm registry access was unavailable. Timeline validator and procedural audio generation were tested.
