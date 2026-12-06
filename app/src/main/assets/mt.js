// Reads MetaTrader 5 notification texts. Pure functions: no DOM, no network, never trades.
// Formats come from real LiteFinance MT5 notifications; any other wording is reported as unknown.
(function(root){
const N='(\\d+(?:\\.\\d+)?)', SYM='([A-Za-z0-9._#+\\-]+)', TYPE='(buy|sell)((?: stop limit| limit| stop)?)';
const SLTP='(?:,? +sl: *'+N+')?(?:,? +tp: *'+N+')?';
const R={
 order:new RegExp('^(added|canceled|cancelled|modified|expired) order #(\\d+) '+TYPE+' '+N+' '+SYM+' at (?:(market)|'+N+')(?: \\('+N+'\\))?'+SLTP,'i'),
 deal:new RegExp('^deal #(\\d+) (buy|sell) '+N+' '+SYM+' at '+N+' done(?:, profit: *(-?[\\d  ,]*\\d(?:\\.\\d+)?) *([A-Z]{3,4}))?(?:, based on order #(\\d+))?','i'),
 modify:new RegExp('^position (buy|sell) '+N+' '+SYM+' modified:(?: sl: *'+N+',?)?(?: tp: *'+N+',?)? *->(?: sl: *'+N+',?)?(?: tp: *'+N+')?','i')};
const num=x=>x===undefined?0:parseFloat(String(x).replace(/[  ,]/g,''));
const sg=d=>d==='Buy'?1:-1, D=x=>x.toLowerCase()==='buy'?'Buy':'Sell', same=(a,b)=>Math.abs(a-b)<1e-7;
function parse(text){
 const h=/^\s*'(\d+)'\s*:\s*([\s\S]+)$/.exec(String(text||''));if(!h)return null;
 const acct=h[1],body=h[2].replace(/\s+/g,' ').trim();let m;
 if((m=R.order.exec(body)))return{acct,kind:'order',op:m[1].toLowerCase().replace('cancelled','canceled'),order:m[2],dir:D(m[3]),pending:m[4].trim().toLowerCase(),vol:num(m[5]),sym:m[6],price:num(m[8]),sl:num(m[10]),tp:num(m[11])};
 if((m=R.deal.exec(body)))return{acct,kind:'deal',deal:m[1],dir:D(m[2]),vol:num(m[3]),sym:m[4],price:num(m[5]),profit:m[6]===undefined?null:num(m[6]),cur:m[7]||'',order:m[8]||''};
 if((m=R.modify.exec(body)))return{acct,kind:'modify',dir:D(m[1]),vol:num(m[2]),sym:m[3],osl:num(m[4]),otp:num(m[5]),sl:num(m[6]),tp:num(m[7])};
 return{acct,kind:'unknown'};
}
const fresh=()=>({open:[],pend:{},ord:{},wait:[],seen:[],log:[]});
const rank=p=>!p?9:p.kind==='order'?(p.op==='added'?0:4):p.kind==='deal'?(p.profit===null?1:3):p.kind==='modify'?2:5;
// items: [{title,text,time}] -> mutates st, returns closed trades
function apply(st,items){
 const closed=[];
 const list=items.map((x,i)=>({x,i,p:parse(x.text)})).sort((a,b)=>Math.floor(a.x.time/6e4)-Math.floor(b.x.time/6e4)||rank(a.p)-rank(b.p)||a.x.time-b.x.time||a.i-b.i);
 for(const{x,p}of list){
  if(!p)continue;
  const a4=p.acct.slice(-4),sig=p.kind==='deal'?a4+'|d|'+p.deal:p.kind==='order'&&p.op!=='modified'?a4+'|'+p.op+'|'+p.order:a4+'|'+String(x.text).replace(/^\s*'\d+'/,'').replace(/\s+/g,' ')+'|'+Math.floor(x.time/6e4);
  if(st.seen.includes(sig))continue;
  st.seen.push(sig);if(st.seen.length>3000)st.seen.splice(0,st.seen.length-3000);
  const tail=p.acct.slice(-4),mine=q=>q.acct===tail&&q.server===(x.title||'');
  const log=(ok,msg)=>{st.log.unshift({t:x.time,ok,msg,text:String(x.text).replace(/^\s*'\d+'/,"'…"+tail+"'")});st.log.length=Math.min(st.log.length,60)};
  const base={acct:tail,server:x.title||''};
  if(p.kind==='unknown'){log(0,'قالب ناشناخته');continue}
  if(p.kind==='order'){
   const key=tail+'#'+p.order;
   if(p.op==='canceled'||p.op==='expired'){delete st.pend[key];delete st.ord[key];log(1,'سفارش لغو شد: '+p.sym);continue}
   st.ord[key]={sl:p.sl,tp:p.tp};
   const pos=st.open.find(q=>mine(q)&&q.order===p.order);
   if(pos){if(!pos.sl0&&p.sl){pos.sl0=pos.sl=p.sl}if(!pos.tp0&&p.tp){pos.tp0=pos.tp=p.tp}log(1,'SL/TP سفارش به پوزیشن اضافه شد');continue}
   if(p.pending)st.pend[key]=Object.assign({order:p.order,sym:p.sym,dir:p.dir,type:p.pending,vol:p.vol,price:p.price,sl:p.sl,tp:p.tp,t:x.time},base);
   const keys=Object.keys(st.ord);if(keys.length>200)delete st.ord[keys[0]];
   log(1,(p.pending?'سفارش معلق ':'سفارش بازار ')+p.sym);continue}
  if(p.kind==='deal'&&p.profit===null){ // entry
   const o=st.ord[tail+'#'+p.order]||{};delete st.pend[tail+'#'+p.order];
   st.open.push(Object.assign({deal:p.deal,order:p.order,sym:p.sym,dir:p.dir,vol:p.vol,vol0:p.vol,en:p.price,sl:o.sl||0,tp:o.tp||0,sl0:o.sl||0,tp0:o.tp||0,t:x.time,moves:0,wide:0,flags:[]},base));
   log(1,'ورود ثبت شد: '+p.dir+' '+p.sym);continue}
  if(p.kind==='modify'){
   const c=st.open.filter(q=>mine(q)&&q.sym===p.sym&&q.dir===p.dir&&same(q.vol,p.vol));
   const exact=c.filter(q=>same(q.sl,p.osl)&&same(q.tp,p.otp)),near=c.filter(q=>(p.osl&&same(q.sl,p.osl))||(p.otp&&same(q.tp,p.otp)));
   const q=exact.length===1?exact[0]:exact.length>1?null:near.length===1?near[0]:near.length>1?null:c.length===1?c[0]:null;
   if(!q){log(0,c.length?'چند پوزیشن مشابه؛ تغییر اعمال نشد و نیازمند بررسی است':'پوزیشن این تغییر پیدا نشد');continue}
   const missed=!same(q.sl,p.osl)||!same(q.tp,p.otp);if(missed&&!q.flags.includes('یک تغییر قبلی دیده نشده'))q.flags.push('یک تغییر قبلی دیده نشده');
   if(!q.sl0){const first=p.osl||p.sl;if(first){q.sl0=first;q.flags.push('حد ضرر بعد از ورود گذاشته شد')}}
   if(!q.tp0)q.tp0=p.otp||p.tp;
   const wide=p.osl&&(!p.sl||sg(q.dir)*(p.sl-p.osl)<0);if(wide)q.wide=1;
   q.sl=p.sl;q.tp=p.tp;q.moves++;log(1,'SL/TP به‌روز شد'+(wide?' (حد ضرر دورتر شد!)':''));continue}
  // exit: a deal with profit closes a position of the opposite direction
  const pdir=p.dir==='Buy'?'Sell':'Buy';
  const fits=q=>p.profit===null||p.profit===0||Math.sign((p.price-q.en)*sg(q.dir))===Math.sign(p.profit)||same(q.en,p.price);
  let c=st.open.filter(q=>mine(q)&&q.sym===p.sym&&q.dir===pdir);
  const good=c.filter(fits);if(good.length)c=good; // profit sign is only a hint because commission may affect the final amount
  const exactVolume=c.filter(q=>same(q.vol,p.vol));
  const largerVolume=c.filter(q=>q.vol>p.vol+1e-9);
  const q=exactVolume.length===1?exactVolume[0]:exactVolume.length>1?null:largerVolume.length===1?largerVolume[0]:largerVolume.length>1?null:c.length===1?c[0]:null;
  const out={deal:p.deal,exit:p.price,profit:p.profit,cur:p.cur,tc:x.time,sym:p.sym,dir:pdir,vol:p.vol,acct:tail,server:x.title||''};
  if(!q){st.wait.push(out);log(0,c.length?'چند پوزیشن مشابه؛ خروج به بررسی دستی نیاز دارد و اعمال نشد':'خروج دیده شد ولی ورودش ثبت نشده؛ تکمیل کن');continue}
  const part=Math.min(p.vol,q.vol),flags=q.flags.slice();
  if(c.filter(z=>same(z.vol,p.vol)).length>1)flags.push('چند پوزیشن مشابه باز بود؛ بررسی کن');
  if(p.vol>q.vol+1e-9)flags.push('حجم خروج از پوزیشن بیشتر است؛ بررسی کن');
  if(part<q.vol-1e-9)flags.push('خروج بخشی');
  Object.assign(out,{vol:part,vol0:q.vol0,en:q.en,sl:q.sl0,tp:q.tp0,to:q.t,moves:q.moves,wide:q.wide,flags,openDeal:q.deal});
  q.vol=Math.round((q.vol-part)*1e8)/1e8;if(q.vol<=1e-9)st.open.splice(st.open.indexOf(q),1);
  if(out.sl&&out.sl!==out.en){closed.push(out);log(1,'خروج ثبت شد: '+p.sym+' '+p.profit+' '+p.cur)}
  else{st.wait.push(out);log(0,'بدون حد ضرر اولیه؛ R محاسبه نشد، تکمیل کن')}
 }
 return closed;
}
const rOf=t=>{const k=Math.abs(t.en-t.sl);return k?Math.round(sg(t.dir)*(t.exit-t.en)/k*100)/100:null};
const api={parse,apply,fresh,rOf};
if(typeof module!=='undefined')module.exports=api;else root.MT=api;
})(this);
