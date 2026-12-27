// كشف العمال: من النت الأول عشان التحديث يوصل، ولو مفيش نت من المحفوظ
const CACHE='kashf-omal-v1',FILES=['./index.html','./manifest.json','./icon-192.png','./icon-512.png'];
self.addEventListener('install',e=>e.waitUntil(caches.open(CACHE).then(c=>c.addAll(FILES)).then(()=>self.skipWaiting())));
self.addEventListener('activate',e=>e.waitUntil(caches.keys().then(k=>Promise.all(k.filter(x=>x.startsWith('kashf-omal-')&&x!==CACHE).map(x=>caches.delete(x)))).then(()=>self.clients.claim())));
self.addEventListener('fetch',e=>{const r=e.request,u=new URL(r.url);if(r.method!=='GET'||u.origin!==location.origin||u.pathname.endsWith('version.json'))return;
  const key=r.mode==='navigate'?'./index.html':r.url;
  e.respondWith((async()=>{const c=await caches.open(CACHE);try{const t=new AbortController,h=setTimeout(()=>t.abort(),8000),n=await fetch(u.href,{cache:'no-store',signal:t.signal});clearTimeout(h);if(n.ok){await c.put(key,n.clone());return n}return await c.match(key)||n}catch(x){return await c.match(key)||Response.error()}})())});
