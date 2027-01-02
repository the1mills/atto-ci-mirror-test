// Every Play example with an expected result, in the pinned and the candidate compiler.
import {readFile,readdir} from 'node:fs/promises'; import path from 'node:path';
const S=process.env.GITHUB_WORKSPACE, {createCompiler}=await import(S+'/site/play/src/compiler.js');
const root=S+'/site/play/examples/', pin=await readFile(process.argv[3]), cur=await readFile(process.argv[2]);
const comp=async(b,s)=>{try{const r=(await createCompiler(b)).compile(s);return r.ok?'OK':`${r.diagnostics[0].line}:${r.diagnostics[0].column} ${r.diagnostics[0].message}`}catch(e){return 'FAULT '+e.message}};
const files=(await readdir(root,{recursive:true})).filter(f=>f.endsWith('.atto')).sort(); let same=0,worse=[],better=[],text=[];
for(const f of files){const s=await readFile(root+f,'utf8'),a=await comp(pin,s),b=await comp(cur,s);
 if(a===b)same++;else if(a==='OK')worse.push(f+' -> '+b);else if(b==='OK')better.push(f);else text.push(f+'\n   was '+a+'\n   now '+b)}
console.log({files:files.length,same,worse:worse.length,better:better.length,message:text.length});console.log('WORSE',worse.join('\n'));console.log('BETTER',better.join('\n'));console.log(text.slice(0,12).join('\n'));
if(worse.length)process.exit(1)
