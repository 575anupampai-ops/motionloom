import fs from 'node:fs';
import path from 'node:path';
const s=JSON.parse(fs.readFileSync('src/story.json','utf8'));let end=0;
function assert(x,m){if(!x)throw Error(m)}
assert(s.fps===30&&Number.isInteger(s.duration)&&s.duration>0,'Invalid duration/fps');
for(const a of s.scenes){assert(a.from===end&&Number.isInteger(a.to)&&a.to>a.from,'Scene gap/overlap');assert(['mountain','map'].includes(a.kind),'Unknown scene kind');if(a.cue)assert(fs.existsSync(path.join('public/sfx',a.cue)),'Missing cue');end=a.to}
assert(end===s.duration,'Duration mismatch');
for(const key of ['captions','speech']){let prev=0;for(const a of s[key]){assert(Number.isInteger(a.from)&&Number.isInteger(a.to)&&a.from>=prev&&a.to>a.from&&a.to<=end,'Invalid '+key);prev=a.to}}
if(s.voice)assert(fs.existsSync(path.join('public',s.voice)),'Missing voice');
console.log('Timeline and assets passed');
