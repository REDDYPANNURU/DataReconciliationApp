const token=()=>decodeURIComponent((document.cookie.match(/XSRF-TOKEN=([^;]+)/)||[])[1]||'');
const f=document.getElementById('f'),s=document.getElementById('s');
if(location.search==='?registered')s.textContent='Account created. Please sign in.';
f.onsubmit=async e=>{e.preventDefault();const reg=f.dataset.mode==='register';
const r=await fetch(reg?'/api/auth/register':'/login',{method:'POST',headers:{'X-XSRF-TOKEN':token()},body:new URLSearchParams(new FormData(f))});
if(r.ok){location.href=reg?'login.html?registered':'index.html';return}
s.textContent=reg?((await r.json()).message||'Registration failed.'):'Wrong username or password.'};
