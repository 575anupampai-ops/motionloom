import math, wave, struct, random
from pathlib import Path
p=Path(__file__).resolve().parents[1]/'public'/'sfx';p.mkdir(parents=True,exist_ok=True)
for name in ('impact','rise'):
 r=random.Random(42); rate=48000; n=rate; data=bytearray()
 for i in range(n):
  t=i/rate
  v=(math.sin(2*math.pi*55*t)*.6+r.uniform(-1,1)*.15)*math.exp(-8*t) if name=='impact' else math.sin(2*math.pi*(80*t+140*t*t))*.3*math.sin(math.pi*t)**2
  data.extend(struct.pack('<h',int(v*30000)))
 with wave.open(str(p/(name+'.wav')),'wb') as w:w.setparams((1,2,rate,0,'NONE','not compressed'));w.writeframes(data)
