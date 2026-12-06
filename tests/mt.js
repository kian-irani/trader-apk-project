const MT=require('../app/src/main/assets/mt.js');const res=[],ok=(n,v,d)=>res.push((v?'PASS ':'FAIL ')+n+(d!==undefined?'  ['+d+']':''));
const A="'00000000' : ",S='LiteFinance-MT5-Demo',T=Date.parse('2026-12-05T20:25:00+03:30');
// real notifications from the user's phone (account number replaced), oldest first, in arrival order
const L=['added order #396926377 sell 0.02 BTCUSD at market sl: 43877.70 tp: 41452.12',
'deal #316076180 sell 0.02 BTCUSD at 42808.53 done, based on order #396926377 sell 0.02 BTCUSD at market',
'position sell 0.02 BTCUSD modified: sl: 43877.70, tp: 40822.16 -> sl: 43560.57, tp: 40822.16',
'position sell 0.02 BTCUSD modified: sl: 43560.57, tp: 40822.16 -> sl: 43560.57, tp: 42673.48',
'deal #316076209 buy 0.02 BTCUSD at 42869.29 done, profit: -1.22 USD, based on order #396926408 buy 0.02 BTCUSD at market',
'added order #396926408 buy 0.02 BTCUSD at market',
'added order #396926427 sell limit 0.02 BTCUSD at 43042.03 sl: 43984.83 tp: 41477.83',
'canceled order #396926427 sell limit 0.02 BTCUSD at 43042.03 sl: 43984.83 tp: 42120.65'];
const items=L.map((t,i)=>({title:S,text:A+t,time:T+i*1000+(i>5?60000:0)}));
ok('all 8 recognised',items.every(x=>MT.parse(x.text).kind!=='unknown'),items.map(x=>MT.parse(x.text).kind).join());
for(const[name,feed]of[['one batch',[items]],['one by one',items.map(x=>[x])],['reversed batch',[items.slice().reverse()]]]){
 const st=MT.fresh(),c=[];feed.forEach(f=>c.push(...MT.apply(st,f)));
 ok(name+': one closed trade, nothing left open or pending',c.length===1&&!st.open.length&&!Object.keys(st.pend).length&&!st.wait.length,[c.length,st.open.length,Object.keys(st.pend).length,st.wait.length].join());
 const t=c[0]||{};ok(name+': entry/exit/initial SL/R/profit',t.en===42808.53&&t.exit===42869.29&&t.sl===43877.7&&MT.rOf(t)===-0.06&&t.profit===-1.22&&t.dir==='Sell',[t.en,t.sl,t.exit,t.profit,t.en&&MT.rOf(t)].join());
 if(name==='one batch'){ok('two SL/TP updates, tightening not flagged wide',t.moves===2&&!t.wide);ok('missed modification is flagged',t.flags.includes('یک تغییر قبلی دیده نشده'))}
 MT.apply(st,items).length;ok(name+': re-delivery adds nothing',MT.apply(st,items).length===0&&!st.open.length&&!st.wait.length);
 ok(name+': account number not kept',!JSON.stringify(st).includes('00000000'));
}
let st=MT.fresh();MT.apply(st,items.slice(6,7));ok('pending order listed',Object.keys(st.pend).length===1);
st=MT.fresh();MT.apply(st,[items[4]]);ok('exit without entry waits for completion',st.wait.length===1&&st.wait[0].dir==='Sell');
const mk=(t,i)=>({title:S,text:A+t,time:T+i*60000});
st=MT.fresh();MT.apply(st,[mk('deal #1 buy 0.10 XAUUSD at 2000.00 done, based on order #9 buy 0.10 XAUUSD at market',0)]);
let c=MT.apply(st,[mk('position buy 0.10 XAUUSD modified: sl: 0.00, tp: 0.00 -> sl: 1990.00, tp: 2020.00',1),mk('position buy 0.10 XAUUSD modified: sl: 1990.00, tp: 2020.00 -> sl: 1985.00, tp: 2020.00',2),mk('deal #2 sell 0.04 XAUUSD at 2010.00 done, profit: 40.00 USD',3)]);
ok('late SL, widened SL, partial close',c.length===1&&c[0].sl===1990&&c[0].wide===1&&c[0].vol===0.04&&st.open[0].vol===0.06&&MT.rOf(c[0])===1,JSON.stringify([c[0]&&c[0].sl,c[0]&&c[0].wide,st.open[0]&&st.open[0].vol]));
ok('thousands separator in profit',MT.parse(A+'deal #3 sell 1 US30 at 40000 done, profit: 1 234.50 USD').profit===1234.5);
ok('unrelated text ignored, unknown MT text reported',MT.parse('hello')===null&&MT.parse(A+'something new').kind==='unknown');

st=MT.fresh();
MT.apply(st,[mk('deal #101 buy 0.10 XAUUSD at 2000.00 done, based on order #901 buy 0.10 XAUUSD at market',0),
             mk('deal #102 buy 0.10 XAUUSD at 2001.00 done, based on order #902 buy 0.10 XAUUSD at market',1)]);
c=MT.apply(st,[mk('deal #103 sell 0.10 XAUUSD at 2010.00 done, profit: 10.00 USD',2)]);
ok('ambiguous exact-volume close is held for review',c.length===0&&st.open.length===2&&st.wait.length===1,JSON.stringify([c.length,st.open.length,st.wait.length]));
st=MT.fresh();
MT.apply(st,[mk('deal #111 buy 0.10 XAUUSD at 2000.00 done',0),
             mk('deal #112 buy 0.10 XAUUSD at 2001.00 done',1)]);
c=MT.apply(st,[mk('position buy 0.10 XAUUSD modified: sl: 0.00, tp: 0.00 -> sl: 1990.00, tp: 2020.00',2)]);
ok('ambiguous position modification mutates neither candidate',c.length===0&&st.open.length===2&&st.open.every(q=>q.sl===0&&q.tp===0));
st=MT.fresh();
MT.apply(st,[mk('deal #121 buy 0.20 XAUUSD at 2000.00 done',0),
             mk('deal #122 buy 0.30 XAUUSD at 2001.00 done',1)]);
c=MT.apply(st,[mk('deal #123 sell 0.10 XAUUSD at 2010.00 done, profit: 10.00 USD',2)]);
ok('ambiguous partial close is held for review',c.length===0&&st.open.length===2&&st.wait.length===1);
st=MT.fresh();
MT.apply(st,[mk('added order #931 buy 0.10 XAUUSD at market sl: 1990.00',0),
             mk('deal #131 buy 0.10 XAUUSD at 2000.00 done, based on order #931 buy 0.10 XAUUSD at market',1)]);
c=MT.apply(st,[mk('deal #132 sell 0.10 XAUUSD at 2000.00 done, profit: 0.00 USD',2)]);
ok('unique zero-profit close reconciles without false sign filtering',c.length===1&&st.open.length===0&&MT.rOf(c[0])===0);

st=MT.fresh();
MT.apply(st,[mk('deal #141 buy 0.10 XAUUSD at 2000.00 done',0)]);
c=MT.apply(st,[mk('deal #142 sell 0.20 XAUUSD at 2010.00 done, profit: 20.00 USD',1)]);
ok('exit volume larger than the only open position is held for review',c.length===0&&st.open.length===1&&st.open[0].vol===0.10&&st.wait.length===1);


console.log(res.join('\n'))
if(res.some(r=>r.startsWith('FAIL')))process.exit(1);
