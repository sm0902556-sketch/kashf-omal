const {chromium}=require('playwright-core'),{spawn,execSync}=require('child_process'),fs=require('fs'),path=require('path');const zz=ms=>new Promise(r=>setTimeout(r,ms)),log=(...a)=>console.log('RESULT',...a);
const ps=c=>{try{return execSync('powershell -STA -NoProfile -Command -',{input:'[Console]::OutputEncoding=[Text.Encoding]::UTF8;'+c,encoding:'utf8'})}catch(e){return'ERR '+e.message}};
fs.mkdirSync('shots',{recursive:true});const shot=n=>ps(`Add-Type -A System.Windows.Forms,System.Drawing;$b=[Windows.Forms.Screen]::PrimaryScreen.Bounds;$i=New-Object Drawing.Bitmap $b.Width,$b.Height;[Drawing.Graphics]::FromImage($i).CopyFromScreen(0,0,0,0,$i.Size);$i.Save("$pwd\\shots\\${n}.png")`);
(async()=>{let bad=0;const ok=(n,c,x='')=>{if(!c)bad++;log(c?'PASS':'FAIL',n,x)};
 const p=spawn('kroot-net.exe',[],{env:{...process.env,WEBVIEW2_ADDITIONAL_BROWSER_ARGUMENTS:'--remote-debugging-port=9222'},stdio:'inherit'});p.on('exit',c=>log('exit',c));await zz(15000);shot('w0');
 const jpg=n=>ps(`Add-Type -A System.Drawing;$i=[Drawing.Image]::FromFile("$pwd\\shots\\${n}.png");$s=New-Object Drawing.Bitmap $i,([int]($i.Width*.6)),([int]($i.Height*.6));$m=New-Object IO.MemoryStream;$s.Save($m,[Drawing.Imaging.ImageFormat]::Jpeg);[Convert]::ToBase64String($m.ToArray())`).trim();const show=n=>{const t=jpg(n);for(let i=0;i*3000<t.length;i++)console.log('IMG',n,i,t.slice(i*3000,i*3000+3000))};
 show('w0');log(ps('Get-Process|?{$_.Name -match "kroot|webview"}|%{"$($_.Name) $($_.MainWindowTitle)"};gci -r -file $env:LOCALAPPDATA/KrootNet -Depth 2|select -first 15|%{$_.FullName}'));
 const b=await chromium.connectOverCDP('http://127.0.0.1:9222'),c=b.contexts()[0],g=c.pages()[0];g.setDefaultTimeout(15000);log('url',g.url());
 if(!process.env.LIVE){const html=fs.readFileSync('kroot/index.html','utf8');await g.route('**/kashf-omal/kroot/',r=>r.fulfill({contentType:'text/html; charset=utf-8',body:html}));await g.goto('https://sm0902556-sketch.github.io/kashf-omal/kroot/')}
 log('KrootWin',await g.evaluate('window.KrootWin'));
 for(const[i,n]of[100,100,30,10].entries())await g.fill('#n'+i,String(n));await g.fill('#shop','محل التجربة');await g.click('#pay10');await zz(800);ok('math',/2600/.test(await g.innerText('#total')));shot('w1');show('w1');
 const say=async()=>{await g.waitForFunction(()=>document.getElementById('pst').textContent,null,{timeout:15000});return g.innerText('#pst')};
 await g.click('#psave');const m=await say(),dir=path.join(ps('[Environment]::GetFolderPath("MyDocuments")').trim(),'فواتير كروت النت');ok('pdf saved',fs.existsSync(dir)&&fs.readdirSync(dir).some(f=>/\.pdf$/.test(f)),m);
 await g.click('#pwa');await zz(4000);const w=await say();ok('whatsapp hint',/Ctrl/.test(w),w);const cb=ps('Add-Type -A System.Windows.Forms;[Windows.Forms.Clipboard]::GetFileDropList()').trim();ok('pdf on clipboard',/\.pdf/.test(cb),cb);shot('w2');
 await g.click('#t2');ok('log has 1',await g.locator('.iv').count()===1);shot('w3');
 const U=(await g.evaluate("document.scripts[document.scripts.length-1].textContent")).match(/https:\/\/script\.google\.com[^']+/)[0];
 const r=await g.evaluate(async u=>{try{return await(await fetch(u,{method:'POST',headers:{'Content-Type':'text/plain;charset=utf-8'},body:JSON.stringify({app:'kroot',action:'usync',token:'x',since:0,changes:[]})})).json()}catch(e){return{x:String(e)}}},U);ok('real sync server answers',r.relogin===1,JSON.stringify(r));
 log('done bad='+bad);p.kill();process.exit(bad?1:0)})().catch(e=>{log('ERROR',e.stack.slice(0,900));shot('err');process.exit(1)});
