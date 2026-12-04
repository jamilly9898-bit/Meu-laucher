const FALLBACK=[["S beta","S","red"],["UniTV","U","orange"],["Stremio","▶","navy"],["Netflix","N","light"],["TV","TV","pink"],["Prime Video","prime","blue"],["Every Cine","EC","cyan"],["YouTube","▶","red"],["Apple TV","●","dark"],["Jogos","⌘","green"],["BrowseHere","⌕","blue"],["Buffer Mágico","◈","cyan"],["Cocox Game","♟","indigo"],["CX Explorador","CX","dark"],["Disney+","D+","blue"],["Downloads","↓","orange"],["GeForce NOW","NVIDIA","green"],["Galeria","▧","indigo"],["Globoplay","g","red"],["Happy Chick","HC","purple"]].map(([name,mark,theme])=>({name,mark,theme}));
const PREFERRED=["netflix","youtube","prime","disney","globoplay","stremio","apple tv","geforce","unitv"];
const THEMES=["red","orange","navy","pink","blue","cyan","indigo","purple","green","dark"];
const COLS=5;
const grid=document.getElementById("grid"),hint=document.getElementById("hint");
let apps=[],tiles=[],selected=0;
function themeFor(s){let h=0;for(const c of s)h=(h*31+c.charCodeAt(0))>>>0;return THEMES[h%THEMES.length]}
function rank(n){const l=n.toLowerCase();const i=PREFERRED.findIndex(p=>l.includes(p));return i<0?99:i}
function build(){
  grid.innerHTML="";tiles=[];
  apps.forEach((a,i)=>{
    const b=document.createElement("button");b.type="button";b.className="tile "+(a.theme||themeFor(a.name));
    const mark=document.createElement("span");mark.className="mark";
    mark.textContent=a.mark||a.name.charAt(0);
    const nm=document.createElement("span");nm.className="name";nm.textContent=a.name;
    b.append(mark,nm);b.setAttribute("aria-label",a.name);
    b.addEventListener("click",()=>{selected=i;focusTile();openSelected()});
    grid.appendChild(b);tiles.push(b);
  });
  if(selected>=apps.length)selected=Math.max(0,apps.length-1);
  focusTile();loadImages(0);
}
function loadImages(i){
  if(!window.Android||!Android.getImage)return;const my=apps;
  (function next(i){if(my!==apps||i>=my.length)return;const a=my[i];
    if(a.pkg){const r=Android.getImage(a.pkg);if(r){const k=r.charAt(0),src=r.slice(2),t=tiles[i];
      if(k==='B'){const im=document.createElement('img');im.className='bn';im.src=src;im.alt='';t.prepend(im);t.classList.add('banner')}
      else{const m=t.querySelector('.mark');m.textContent='';const im=document.createElement('img');im.src=src;im.alt='';m.appendChild(im)}}}
    setTimeout(()=>next(i+1),0)})(i);
}
function focusTile(){tiles.forEach((t,i)=>t.classList.toggle("selected",i===selected));if(tiles[selected]){tiles[selected].focus();tiles[selected].scrollIntoView({block:"nearest",behavior:"smooth"})}}
function openSelected(){
  const a=apps[selected];if(!a)return;
  if(a.action==="settings"){if(window.Android)Android.openSettings();return}
  hint.textContent="Abrindo "+a.name+"…";
  if(window.Android&&a.pkg)Android.openPackage(a.pkg);else hint.textContent=a.name+" selecionado";
}
window.loadApps=function(){
  if(window.Android&&Android.getApps){
    try{
      const list=JSON.parse(Android.getApps());
      list.sort((x,y)=>rank(x.name)-rank(y.name)||x.name.localeCompare(y.name,"pt-BR"));
      list.push({name:"Configurações",mark:"⚙",theme:"dark",action:"settings"});
      apps=list;
    }catch(e){apps=FALLBACK}
  }else apps=FALLBACK;
  build();
};
document.addEventListener("keydown",e=>{
  if(!["ArrowRight","ArrowLeft","ArrowDown","ArrowUp","Enter"," "].includes(e.key))return;
  e.preventDefault();const n=apps.length;
  if(e.key==="ArrowRight")selected=Math.min(n-1,selected+1);
  else if(e.key==="ArrowLeft")selected=Math.max(0,selected-1);
  else if(e.key==="ArrowDown")selected=Math.min(n-1,selected+COLS);
  else if(e.key==="ArrowUp")selected=Math.max(0,selected-COLS);
  else{openSelected();return}
  focusTile();
});
function updateClock(){document.getElementById("clock").textContent=new Intl.DateTimeFormat("pt-BR",{hour:"2-digit",minute:"2-digit",hour12:false}).format(new Date())}
updateClock();setInterval(updateClock,15000);loadApps();

(function(){const w=new Image();w.onload=()=>{document.querySelector(".screen").classList.add("wp");document.documentElement.style.setProperty("--wp","url(wallpaper.jpg)")};w.src="wallpaper.jpg"})();
