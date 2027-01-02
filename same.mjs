// The optimized and unoptimized builds must agree on every source file: same bytes or same error, for Wasm and for JavaScript.
import {readFile,readdir} from 'node:fs/promises'; import {createHash} from 'node:crypto';
const enc=new TextEncoder(),dec=new TextDecoder();
const load=async p=>{const m=await WebAssembly.compile(await readFile(p));return ()=>new WebAssembly.Instance(m,{}).exports};
const make={a:await load('rs/target/wasm32-unknown-unknown/release/atto_compiler.wasm'),b:await load('next.wasm')},live={a:make.a(),b:make.b()};
const run=(w,bytes,m)=>{const x=live[w];try{if(bytes.length>x.input_capacity())return 'too long';new Uint8Array(x.memory.buffer,x.input_ptr(),bytes.length).set(bytes);
  if(x[m](bytes.length)!==0){const u=new Uint8Array(x.memory.buffer);let s=x.error_ptr(),e=s;while(u[e])e++;return `no ${x.error_line_number()}:${x.error_column_number()} ${dec.decode(u.slice(s,e))}`}
  return 'ok '+createHash('sha256').update(new Uint8Array(x.memory.buffer,x.result_ptr(),x.result_length())).digest('hex')}catch(e){live[w]=make[w]();return 'fault '+e.message}};
const files=(await readdir('rs',{recursive:true})).filter(f=>f.endsWith('.atto')&&!f.startsWith('target/')).sort(),count={},bad=[];
for(const f of files){const s=enc.encode(await readFile('rs/'+f,'utf8'));for(const m of ['compile','compile_js']){const x=run('a',s,m),y=run('b',s,m);if(x!==y)bad.push(`${f} ${m}\n  ${x.slice(0,200)}\n  ${y.slice(0,200)}`);const k=m+' '+x.split(' ')[0];count[k]=(count[k]??0)+1}}
console.log(`::notice::${files.length} files, ${bad.length} differences, ${JSON.stringify(count)}`);console.log(bad.slice(0,20).join('\n'));process.exit(bad.length||!count['compile ok']||!count['compile_js ok']?1:0);
