// Pure dashboard helpers shared by Android WebView and Node tests.
(function(root){
  function getNextActivity(schedule, nowMinutes){
    const rows=Array.isArray(schedule)?schedule:[];
    const now=Number(nowMinutes);
    const activeIndex=rows.findIndex(x=>Array.isArray(x)&&Number.isFinite(+x[0])&&Number.isFinite(+x[4])&&
      ((now>=+x[0]&&now<+x[4])||(now+1440>=+x[0]&&now+1440<+x[4])));
    const nextIndex=activeIndex>=0?rows.findIndex((x,i)=>i>activeIndex):rows.findIndex(x=>Array.isArray(x)&&+x[0]>now);
    return {activeIndex,nextActivity:rows[nextIndex>=0?nextIndex:0]||null};
  }
  function getSessionLabel(index,names,marketClosed){
    if(marketClosed)return 'تعطیل';
    const list=Array.isArray(names)?names:[];
    return list[index]||list[3]||'خارج از پنجره';
  }
  function getSummary(data){
    const d=data||{};
    const raw=d.plannedSleepHours;
    const sleepHours=raw===null||raw===undefined||raw===''?null:Number(raw);
    const rawCount=Number(d.activityCount);
    const activityCount=Number.isFinite(rawCount)?Math.max(0,Math.floor(rawCount)):0;
    return {
      sleepHours:Number.isFinite(sleepHours)?sleepHours:null,
      activityCount,
      sessionLabel:getSessionLabel(d.sessionIndex,d.sessionNames,d.marketClosed)
    };
  }
  const api={getNextActivity,getSessionLabel,getSummary};
  if(typeof module!=='undefined'&&module.exports)module.exports=api;
  else root.Dashboard=api;
})(typeof window!=='undefined'?window:this);
