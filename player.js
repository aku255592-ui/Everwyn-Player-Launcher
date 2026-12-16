"use strict";
const $=q=>document.querySelector(q), $$=q=>[...document.querySelectorAll(q)];
const byId=id=>document.getElementById(id);
function make(tag,cls,txt){let e=document.createElement(tag);if(cls)e.className=cls;if(txt!==undefined)e.textContent=txt;return e}
const storagePrefix="everwyn-player-preview-03-";
function load(key,fallback){try{return JSON.parse(localStorage.getItem(storagePrefix+key))??fallback}catch{return fallback}}
function save(key,data){try{localStorage.setItem(storagePrefix+key,JSON.stringify(data));return true}catch{return false}}
function clear(key){try{localStorage.removeItem(storagePrefix+key)}catch{}}
const raceColor={'Человек':'#D9DDE7','Эльф':'#7ED9A4','Вампир':'#FF879C','Оборотень':'#E1B68B','Дворф':'#F6D278','Полуэльф':'#B4A5F1','Фея':'#F3A8E3','Русалка':'#75D9E7'};
const jobIcons={'Драконовод':'🐉','Коневод':'🐎','Фермер':'🌾','Кулинар':'🍲','Торговец':'💰','Строитель':'🔨','Коллекционер':'💎','Кузнец':'⚒','Искатель приключений':'🧭','Лесник':'🪓','Рыбак':'🎣','Травник':'🌿','Портной':'🧵','Шахтёр':'⛏'};
const titleIcons={'Граф':'🛡','Графиня':'🛡','Герцог':'♛','Герцогиня':'♛'};
const titles=['Обычный житель',...Object.keys(titleIcons)];
function cleanProfile(p){
 if(!p||typeof p.name!=='string'||!p.name.trim()||p.name.length>24||!Object.hasOwn(raceColor,p.race)||!Object.hasOwn(jobIcons,p.job)||!titles.includes(p.title))throw Error('Формат персонажа не соответствует демо-профилю Everwyn.');
 return {name:p.name.trim(),race:p.race,job:p.job,title:p.title,raceIcon:p.raceIcon===true};
}
function parseDemoProfile(data){
 if(!data||data.schema!=='everwyn-demo-profile-v1')throw Error('Неверный формат демо-профиля.');
 // Only the fictional character fields are used. Email is discarded, never saved.
 return cleanProfile(data.profile);
}
let demoAccount=null;try{const p=load('profile',null);if(p)demoAccount=cleanProfile(p);}catch{clear('profile')}
let installing=false,installed=load('installed',false)===true,toastTimer;
let settings={folder:'%APPDATA%\\Everwyn\\instances\\Everwyn',ram:'6',java:'Автоматический выбор (будущий)',auth:'microsoft'};
const stored=load('settings',{});
for(const k of Object.keys(settings)){if(typeof stored?.[k]==='string')settings[k]=stored[k]}
const defaultProfile={name:'Игрок',race:'Человек',job:'Драконовод',title:'Обычный житель'};
const demoPlayers=[{name:'Aelwyn',race:'Эльф',job:'Фермер',title:'Графиня',week:13.5,total:42.3,online:true},{name:'Noctis',race:'Вампир',job:'Драконовод',title:'Герцог',week:11,total:38.2,online:true},{name:'Mira',race:'Фея',job:'Кулинар',title:'Обычный житель',week:8.2,total:19.1,online:true},{name:'Borin',race:'Дворф',job:'Кузнец',title:'Обычный житель',week:7.8,total:25,online:true},{name:'Selkie',race:'Русалка',job:'Коллекционер',title:'Обычный житель',week:4.7,total:17.2,online:false}];
let messages=[{...demoPlayers[0],source:'Игра (пример)',time:'18:41',body:'Кто сегодня на рынок?'},{...demoPlayers[1],source:'Игра (пример)',time:'18:42',body:'Загляну после полёта с драконом.'},{...demoPlayers[2],source:'Сайт (пример)',time:'18:43',body:'Я приготовила пироги для всех!'},{...demoPlayers[3],source:'Лаунчер (пример)',time:'18:44',body:'До встречи вечером!'}];
function toast(text){let t=byId('toast');t.textContent=text;t.hidden=false;clearTimeout(toastTimer);toastTimer=setTimeout(()=>t.hidden=true,4200)}
const playerNav=[['home','⌂','Главная'],['packs','▣','Мои сборки'],['players','♟','Игроки'],['chat','💬','Игровой чат'],['identity','✦','Аккаунт'],['settings','⚙','Настройки']];
function navigate(id){if(!playerNav.some(x=>x[0]===id))id='home';$$('.page').forEach(p=>p.hidden=p.id!==id);byId('pageTitle').textContent=playerNav.find(x=>x[0]===id)[2];$$('#nav button').forEach(b=>b.classList.toggle('active',b.dataset.page===id));renderPlayers();if(id==='chat'||id==='home')renderChat();window.scrollTo(0,0)}
function renderNav(){byId('edition').textContent='PLAYER EDITION';let n=byId('nav');n.replaceChildren();for(const [id,icon,label] of playerNav){let b=make('button');b.dataset.page=id;b.append(make('span','',icon),make('strong','',label));b.onclick=()=>navigate(id);n.append(b)}}
$$('[data-go]').forEach(b=>b.onclick=()=>navigate(b.dataset.go));
function updateInstall(){byId('installState').textContent=installed?'Готова (демо)':'Не установлена (демо)';byId('installBar').style.width=installed?'100%':'0%';byId('installDetail').textContent=installed?'Симуляция завершена. Файлы игры не скачивались.':'Целевая сборка Minecraft 1.21.1 / NeoForge пока не опубликована.'}
byId('install').onclick=()=>{if(!demoAccount){navigate('identity');toast('Сначала импортируй тестовый профиль.');return}if(installing)return;installing=true;let p=0;byId('install').disabled=true;byId('installState').textContent='Симуляция установки';let timer=setInterval(()=>{p=Math.min(100,p+20);byId('installBar').style.width=p+'%';byId('installDetail').textContent='Демонстрация: '+p+'%';if(p>=100){clearInterval(timer);installed=true;installing=false;save('installed',true);byId('install').disabled=false;updateInstall();toast('Демо завершено, никаких файлов игры не загружено.')}},300)};
byId('play').onclick=()=>{if(!demoAccount){navigate('identity');toast('Сначала импортируй тестовый профиль.');return}toast('Minecraft не запускается в этом HTML-прототипе.')};
function renderPlayers(){
 let e=byId('homePlayers');e.replaceChildren();e.append(make('p','muted','Живые данные не подключены. Ниже — вымышленные примеры.'));
 for(const x of demoPlayers.filter(x=>x.online)){let row=make('div','plugin-item');let name=make('strong','',jobIcons[x.job]+' '+x.name);name.style.color=raceColor[x.race];let wrap=make('div');wrap.append(name,make('small','',x.job+' · '+x.race));row.append(wrap,make('span','chip','Пример'));e.append(row)}
 const q=byId('playerSearch').value.toLowerCase(),sort=byId('sortPlayers').value;let arr=demoPlayers.filter(x=>x.name.toLowerCase().includes(q));arr.sort((a,b)=>sort==='time'?b.total-a.total:sort==='name'?a.name.localeCompare(b.name):Number(b.online)-Number(a.online));let body=byId('playersTable');body.replaceChildren();
 for(const x of arr){let tr=make('tr'),name=make('td','',jobIcons[x.job]+' '+(titleIcons[x.title]||'')+' '+x.name);name.style.color=raceColor[x.race];tr.append(name,make('td','',x.job),make('td','',x.online?'Пример: в сети':'Пример: вне сети'),make('td','',x.week+' ч'),make('td','',x.total+' ч'));body.append(tr)}
 if(!arr.length){let tr=make('tr'),td=make('td','','Игроки не найдены');td.colSpan=5;tr.append(td);body.append(tr)}
}
byId('playerSearch').oninput=renderPlayers;byId('sortPlayers').onchange=renderPlayers;
function renderChat(){for(const panel of $$('[data-chat]')){let log=panel.querySelector('.chat-log');log.replaceChildren();for(const m of messages){let msg=make('div','message'),meta=make('div','meta');meta.append(make('span','',m.source),make('span','',m.time));let name=make('b','',(jobIcons[m.job]||'')+' '+(titleIcons[m.title]||'')+' '+m.name);name.style.color=raceColor[m.race]||'#fff';msg.append(meta,name,make('p','',m.body));log.append(msg)}log.scrollTop=log.scrollHeight}}
for(const panel of $$('[data-chat]')){panel.innerHTML='<div class="chat-header"><h3>✦ Чат Everwyn</h3><small>Общий чат · ДЕМО</small></div><div class="chat-log" role="log" aria-live="polite"></div><form class="chat-form"><input name="msg" aria-label="Тестовое сообщение" placeholder="Тестовое сообщение…" maxlength="250" required><button class="btn primary" type="submit">Отпр.</button></form><div class="chat-hint">Тестовые сообщения остаются только в этом окне.</div>';panel.querySelector('form').onsubmit=e=>{e.preventDefault();let body=e.target.elements.msg.value.trim();if(!body)return;if(!demoAccount){navigate('identity');toast('Сначала импортируй тестовый профиль.');return}messages.push({...demoAccount,source:'Локальный тест',time:new Date().toLocaleTimeString('ru-RU',{hour:'2-digit',minute:'2-digit'}),body});messages=messages.slice(-40);e.target.reset();renderChat()}}
const sf=byId('settingsForm');for(const [k,v] of Object.entries(settings)){if(sf.elements[k])sf.elements[k].value=v}for(const k of ['nickname','race','job','title'])sf.elements[k].disabled=true;
sf.elements.ram.oninput=()=>byId('ramValue').textContent=sf.elements.ram.value+' ГБ';byId('ramValue').textContent=sf.elements.ram.value+' ГБ';
sf.onsubmit=e=>{e.preventDefault();let next=Object.fromEntries(new FormData(sf));for(const k of Object.keys(settings)){if(typeof next[k]==='string')settings[k]=next[k]}let ok=save('settings',settings);byId('settingsFeedback').textContent=ok?'Настройки сохранены локально.':'Настройки применены только в текущем окне.';toast('Демо-настройки не изменяют файлы игры.')};
function updateAccount(){const a=demoAccount;byId('accountStatus').textContent=a?'Демо-профиль импортирован':'Не импортирован';byId('importedAccount').hidden=!a;const p=a||defaultProfile;byId('avatar').textContent='✦ '+p.name;byId('accountNick').textContent=a?.name||'';byId('accountEmail').textContent='Почта не хранится · вход не подтверждён';byId('accountDetails').textContent=a?[a.race,a.job,a.title].join(' · '):'';for(const [k,v] of Object.entries({nickname:p.name,race:p.race,job:p.job,title:p.title})){sf.elements[k].value=v}}
byId('importProfile').onchange=async e=>{const file=e.target.files[0];if(!file)return;try{if(file.size>32768)throw Error('Слишком большой файл профиля.');demoAccount=parseDemoProfile(JSON.parse(await file.text()));save('profile',demoAccount);updateAccount();byId('importFeedback').textContent='Данные персонажа перенесены локально. Это не авторизация.';toast('Демо-профиль импортирован.');}catch(err){byId('importFeedback').textContent=err.message||'Не удалось прочитать файл.'}e.target.value=''};
byId('continueGame').onclick=()=>{if(demoAccount)navigate('home')};
byId('forgetAccount').onclick=()=>{demoAccount=null;clear('profile');messages=messages.filter(m=>m.source!=='Локальный тест');updateAccount();byId('importFeedback').textContent='Локальный демо-профиль отключён.';renderChat()};
updateAccount();updateInstall();renderNav();navigate(demoAccount?'home':'identity');
