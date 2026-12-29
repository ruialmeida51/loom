const {chromium}=require('playwright');const http=require('http'),fs=require('fs'),path=require('path');const R=__dirname+'/page';
const s=http.createServer((q,r)=>{const f=path.join(R,q.url.split('?')[0]==='/'?'index.html':q.url.split('?')[0]);fs.readFile(f,(e,d)=>{if(e){r.writeHead(404);r.end();return}r.writeHead(200,{'content-type':{'.html':'text/html','.js':'text/javascript','.png':'image/png','.css':'text/css'}[path.extname(f)]||'application/octet-stream'});r.end(d)})}).listen(0,async()=>{
const b=await chromium.launch();const p=await b.newPage({viewport:{width:390,height:844},hasTouch:true});p.on('pageerror',e=>console.log('ERR',e.message));p.on('console',m=>m.type()=='error'&&console.log('C',m.text().slice(0,200)));
await p.goto('http://127.0.0.1:'+s.address().port+'/');await p.waitForTimeout(1500);await p.screenshot({path:__dirname+'/a1.png'});await p.touchscreen.tap(200,500);
for(let i=2;i<7;i++){await p.waitForTimeout(1300);await p.touchscreen.tap(200,500);await p.waitForTimeout(150);await p.screenshot({path:__dirname+`/a${i}.png`})}
await b.close();s.close()})
