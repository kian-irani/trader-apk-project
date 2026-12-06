// UI adapter for the pure workout model. Keeps DOM work separate from workout rules.
(function(root){
  function asciiDigits(value){return String(value===undefined?'':value).replace(/[۰-۹]/g,ch=>String('۰۱۲۳۴۵۶۷۸۹'.indexOf(ch))).replace(/[٠-٩]/g,ch=>String('٠١٢٣٤٥٦٧٨٩'.indexOf(ch))).replace(/٫/g,'.').replace(/٬/g,'');}
  function numberList(value,min,max){
    const parts=asciiDigits(value).split(/[,،]/).map(x=>x.trim());
    if(!parts.length||parts.some(x=>x===''))return null;
    const values=parts.map(Number);
    if(values.some(x=>!Number.isFinite(x)||x<min||x>max))return null;
    return values;
  }
  function parseStrengthSets(repsValue,weightValue){
    const reps=numberList(repsValue,1,500),weights=numberList(weightValue===''||weightValue===undefined?'0':weightValue,0,10000);
    if(!reps||!weights)return null;
    const expanded=weights.length===1?reps.map(()=>weights[0]):weights;
    if(expanded.length!==reps.length||reps.some(x=>!Number.isInteger(x)))return null;
    return reps.map((r,i)=>({reps:r,weight:expanded[i]}));
  }
  function buildSessionEntry(exerciseId,type,fields){
    const id=String(exerciseId||'').trim();
    if(!id)return null;
    if(type==='strength'){
      const sets=parseStrengthSets(fields&&fields.reps,fields&&fields.weights);
      return sets?{exerciseId:id,type,sets}:null;
    }
    const minutes=Number(asciiDigits(fields&&fields.minutes)),distance=Number(asciiDigits(fields&&fields.distance||0));
    if(!Number.isInteger(minutes)||minutes<1||minutes>1440||!Number.isFinite(distance)||distance<0||distance>1000)return null;
    return {exerciseId:id,type,sets:[],durationMinutes:minutes,distanceKm:distance};
  }

  function init(deps){
    const $=deps.$,sto=deps.sto,mk=deps.mk,fa=deps.fa,dk=deps.dk;
    const Store=deps.store||root.WorkoutStore,storage=deps.storage||root.localStorage;
    const repository=Store&&storage&&typeof Store.createRepository==='function'?Store.createRepository(storage,root.Workouts):null;
    let storeReady=!!repository,lastStoreError=null;
    if(!$('wExerciseList')||!root.Workouts)return;
    const W=root.Workouts,DAYS=['شنبه','یکشنبه','دوشنبه','سه‌شنبه','چهارشنبه','پنجشنبه','جمعه'];
    let exercises=[],plans=[],sessions=[],editingExerciseId=null,editingPlanId=null,planDraft=[],sessionDraft=[];
    const id=prefix=>prefix+Date.now().toString(36)+Math.random().toString(36).slice(2,7);
    const weekday=date=>(new Date(date+'T00:00:00Z').getUTCDay()+1)%7;
    const read=()=>{
      if(!repository)return null;
      const result=repository.load();
      if(!result.ok){storeReady=false;lastStoreError=result;return null}
      storeReady=true;lastStoreError=null;return result.stores;
    };
    function storeErrorText(result){
      const code=result&&result.error;
      if(code==='invalid_json'||code==='invalid_shape'||code==='invalid_data'||code==='duplicate_id'||code==='invalid_reference')return 'داده‌های تمرین معتبر نیستند؛ برای جلوگیری از حذف اطلاعات، ذخیره‌سازی متوقف شد.';
      if(code==='unsupported_version')return 'نسخه داده تمرین جدیدتر از این برنامه است؛ تا به‌روزرسانی برنامه هیچ تغییری انجام نمی‌شود.';
      if(code==='recovery_failed'||code==='invalid_journal')return 'بازیابی امن داده تمرین کامل نشد؛ اطلاعات فعلی دست‌نخورده نگه داشته شد.';
      return 'خواندن یا ذخیره داده تمرین ممکن نشد؛ فضای ذخیره‌سازی را بررسی کن.';
    }
    function persist(key,value,msgId){
      if(!storeReady||!repository){message(msgId,storeErrorText(lastStoreError));return false}
      const field={exercises:'exercises',workoutPlans:'plans',workoutSessions:'sessions'}[key];
      if(!field){message(msgId,'کلید ذخیره‌سازی تمرین ناشناخته است.');return false}
      const next={exercises:exercises,plans:plans,sessions:sessions};next[field]=value;
      const result=repository.save(next);
      if(!result.ok){message(msgId,storeErrorText(result));return false}
      exercises=result.stores.exercises;plans=result.stores.plans;sessions=result.stores.sessions;lastStoreError=null;
      return true;
    }
    function refresh(){
      const d=read();
      if(!d){const text=storeErrorText(lastStoreError);['wExerciseMsg','wPlanMsg','wSessionMsg'].forEach(id=>{const el=$(id);if(el)el.textContent=text});return false}
      exercises=d.exercises;plans=d.plans;sessions=d.sessions;renderExerciseOptions();render();return true
    }
    function field(parent,label,id,type,value,attrs){
      const wrap=mk('div',attrs&&attrs.full?'full':'');const l=mk('label','',label);l.htmlFor=id;const input=mk(type==='select'?'select':type==='textarea'?'textarea':'input');
      input.id=id;
      if(type==='select'){(attrs.options||[]).forEach(o=>{const op=mk('option','',o.label);op.value=o.value;input.appendChild(op)})}
      else if(type==='textarea'){input.rows=2;input.maxLength=attrs&&attrs.maxLength||240}
      else {input.type=type||'text';if(attrs&&attrs.min!==undefined)input.min=attrs.min;if(attrs&&attrs.max!==undefined)input.max=attrs.max;if(attrs&&attrs.step)input.step=attrs.step}
      if(value!==undefined)input.value=value;
      wrap.appendChild(l);wrap.appendChild(input);parent.appendChild(wrap);return input;
    }
    function button(parent,label,fn,primary){
      const b=mk('button',primary?'pri':'',label);b.type='button';b.addEventListener('click',()=>fn(b));parent.appendChild(b);return b;
    }
    function card(title,meta,actions){
      const c=mk('div','habit-card'),head=mk('div','habit-head');head.appendChild(mk('strong','',title));c.appendChild(head);
      if(meta)c.appendChild(mk('div','habit-meta',meta));
      if(actions){const a=mk('div','habit-actions');actions(a);c.appendChild(a)}
      return c;
    }
    function message(id,text){$(id).textContent=text||''}
    const exName=$('wExerciseName'),exGroup=$('wExerciseGroup'),exType=$('wExerciseType'),exEquipment=$('wExerciseEquipment'),exNotes=$('wExerciseNotes');
    function resetExercise(){editingExerciseId=null;exName.value='';exGroup.value='chest';exType.value='strength';exEquipment.value='bodyweight';exNotes.value='';$('wExerciseSave').textContent='افزودن حرکت';$('wExerciseCancel').hidden=true}
    function renderExercises(){
      const box=$('wExerciseList');box.textContent='';
      if(!exercises.length){box.appendChild(mk('div','box','هنوز حرکتی ثبت نشده است؛ اولین حرکت را اضافه کن.'));return}
      const groups={chest:'سینه',back:'پشت',shoulders:'سرشانه',arms:'بازو',legs:'پا',core:'میان‌تنه',full_body:'کل بدن',cardio:'هوازی',mobility:'انعطاف و تحرک',other:'سایر'};
      const types={strength:'قدرتی',cardio:'هوازی',walk:'پیاده‌روی',mobility:'تحرک'};
      const equipment={bodyweight:'وزن بدن',dumbbell:'دمبل',barbell:'هالتر',band:'کش',machine:'دستگاه',other:'سایر'};
      exercises.forEach(e=>{
        const used=plans.some(p=>p.items.some(i=>i.exerciseId===e.id))||sessions.some(s=>s.entries.some(i=>i.exerciseId===e.id));
        const c=card(e.name,(groups[e.muscleGroup]||'سایر')+' · '+(types[e.type]||e.type)+' · '+(equipment[e.equipment]||e.equipment)+(e.archived?' · بایگانی‌شده':''),a=>{
          button(a,'ویرایش',()=>editExercise(e));
          button(a,e.archived?'فعال‌سازی':'بایگانی',()=>toggleExercise(e));
          if(!used)button(a,'حذف',btn=>removeExercise(e,btn));
        });box.appendChild(c);
      });
    }
    function editExercise(e){
      editingExerciseId=e.id;exName.value=e.name;exGroup.value=e.muscleGroup;exType.value=e.type;exEquipment.value=e.equipment;exNotes.value=e.notes||'';
      $('wExerciseSave').textContent='ذخیره تغییرات';$('wExerciseCancel').hidden=false;exName.focus();
    }
    function saveExercise(){
      const e=W.normalizeExercise({id:editingExerciseId||id('ex'),name:exName.value,muscleGroup:exGroup.value,type:exType.value,equipment:exEquipment.value,notes:exNotes.value});
      if(!e){message('wExerciseMsg','نام حرکت را وارد کن.');return}
      const next=exercises.slice(),i=next.findIndex(x=>x.id===e.id);if(i<0)next.push(e);else next[i]=e;
      if(!persist('exercises',next,'wExerciseMsg'))return;
      message('wExerciseMsg',i<0?'حرکت اضافه شد.':'حرکت به‌روزرسانی شد.');resetExercise();refresh();
    }
    function toggleExercise(e){
      const next=exercises.map(x=>x.id===e.id?Object.assign({},x,{archived:!x.archived}):x);
      if(persist('exercises',next,'wExerciseMsg'))refresh();
    }
    function removeExercise(e,btn){
      if(plans.some(p=>p.items.some(i=>i.exerciseId===e.id))||sessions.some(s=>s.entries.some(i=>i.exerciseId===e.id))){message('wExerciseMsg','این حرکت در برنامه یا جلسه ثبت‌شده استفاده شده؛ ابتدا ارجاع‌ها را حذف یا حرکت را بایگانی کن.');return}
      if(btn.dataset.armed!=='1'){btn.dataset.armed='1';btn.textContent='برای حذف دوباره بزن';return}const next=exercises.filter(x=>x.id!==e.id);if(persist('exercises',next,'wExerciseMsg'))refresh();
    }
    function renderExerciseOptions(){
      ['wPlanExercise','wEntryExercise'].forEach(id_=>{
        const el=$(id_);if(!el)return;const previous=el.value;el.textContent='';
        const first=mk('option','','انتخاب حرکت');first.value='';el.appendChild(first);
        exercises.filter(e=>!e.archived&&(id_!=='wPlanExercise'||e.type==='strength')).forEach(e=>{const o=mk('option','',e.name);o.value=e.id;el.appendChild(o)});
        if(exercises.some(e=>e.id===previous&&!e.archived))el.value=previous;
      });
    }

    const planTitle=$('wPlanTitle'),planNotes=$('wPlanNotes');
    function resetPlan(){editingPlanId=null;planTitle.value='';planNotes.value='';for(let i=0;i<7;i++)$('wPlanDay'+i).checked=i<6;planDraft=[];renderPlanDraft();$('wPlanSave').textContent='ذخیره برنامه';$('wPlanCancel').hidden=true}
    function renderPlanDraft(){
      const box=$('wPlanDraft');box.textContent='';
      if(!planDraft.length){box.appendChild(mk('p','nt','هنوز حرکتی به برنامه اضافه نشده است.'));return}
      planDraft.forEach((item,i)=>{const ex=exercises.find(x=>x.id===item.exerciseId);const c=card((ex&&ex.name)||'حرکت حذف‌شده',fa(item.sets)+' ست × '+fa(item.reps)+' تکرار · استراحت '+fa(item.restSeconds)+' ثانیه'+(item.targetWeight===null?'':' · '+fa(item.targetWeight)+' کیلوگرم'),a=>button(a,'حذف',()=>{planDraft.splice(i,1);renderPlanDraft()}));box.appendChild(c)});
    }
    function addPlanItem(){
      const exerciseId=$('wPlanExercise').value,sets=Number($('wPlanSets').value),reps=Number($('wPlanReps').value),restSeconds=Number($('wPlanRest').value),raw=$('wPlanWeight').value,targetWeight=raw===''?null:Number(raw);
      const item={exerciseId,sets,reps,restSeconds,targetWeight};
      const valid=W.normalizePlan({id:'check',title:'check',days:[0],items:[item]});
      if(!valid){message('wPlanMsg','حرکت، تعداد ست/تکرار، استراحت و وزنه را بررسی کن.');return}
      planDraft.push(valid.items[0]);renderPlanDraft();message('wPlanMsg','حرکت به برنامه اضافه شد.');
    }
    function savePlan(){
      const days=[];for(let i=0;i<7;i++)if($('wPlanDay'+i).checked)days.push(i);
      const p=W.normalizePlan({id:editingPlanId||id('wp'),title:planTitle.value,days,items:planDraft,notes:planNotes.value,enabled:true});
      if(!p){message('wPlanMsg','عنوان، حداقل یک روز و حداقل یک حرکت معتبر لازم است.');return}
      const next=plans.slice(),i=next.findIndex(x=>x.id===p.id);if(i<0)next.push(p);else next[i]=p;
      if(!persist('workoutPlans',next,'wPlanMsg'))return;
      message('wPlanMsg','برنامه هفتگی ذخیره شد.');resetPlan();refresh();
    }
    function editPlan(p){
      editingPlanId=p.id;planTitle.value=p.title;planNotes.value=p.notes||'';for(let i=0;i<7;i++)$('wPlanDay'+i).checked=p.days.includes(i);
      planDraft=p.items.map(x=>Object.assign({},x));renderPlanDraft();$('wPlanSave').textContent='ذخیره تغییرات';$('wPlanCancel').hidden=false;
    }
    function renderPlans(){
      const box=$('wPlanList');box.textContent='';
      if(!plans.length){box.appendChild(mk('div','box','هنوز برنامه هفتگی ثبت نشده است.'));return}
      plans.forEach(p=>{
        const names=p.items.map(i=>{const e=exercises.find(x=>x.id===i.exerciseId);return (e?e.name:'حرکت حذف‌شده')+' '+fa(i.sets)+'×'+fa(i.reps)}).join('، ');
        const c=card(p.title,p.days.map(i=>DAYS[i]).join('، ')+' · '+names+(p.enabled?'':' · غیرفعال'),a=>{
          button(a,'ویرایش',()=>editPlan(p));
          button(a,p.enabled?'غیرفعال‌سازی':'فعال‌سازی',()=>{const next=plans.map(x=>x.id===p.id?Object.assign({},x,{enabled:!x.enabled}):x);if(persist('workoutPlans',next,'wPlanMsg'))refresh()});
          button(a,'حذف',btn=>{if(btn.dataset.armed!=='1'){btn.dataset.armed='1';btn.textContent='برای حذف دوباره بزن';return}if(persist('workoutPlans',plans.filter(x=>x.id!==p.id),'wPlanMsg'))refresh()});
        });box.appendChild(c);
      });
    }

    const sessionDate=$('wSessionDate'),sessionDuration=$('wSessionDuration'),sessionNote=$('wSessionNote');
    function renderSessionDraft(){
      const box=$('wSessionDraft');box.textContent='';
      if(!sessionDraft.length){box.appendChild(mk('p','nt','هنوز حرکتی به جلسه اضافه نشده است.'));return}
      sessionDraft.forEach((entry,i)=>{
        const ex=exercises.find(x=>x.id===entry.exerciseId),detail=entry.type==='strength'?entry.sets.map(s=>fa(s.reps)+'×'+fa(s.weight)).join('، '):fa(entry.durationMinutes)+' دقیقه · '+fa(entry.distanceKm)+' کیلومتر';
        const c=card((ex&&ex.name)||'حرکت',detail,a=>button(a,'حذف',()=>{sessionDraft.splice(i,1);renderSessionDraft()}));box.appendChild(c);
      });
    }
    function addSessionEntry(){
      const exercise=exercises.find(x=>x.id===$('wEntryExercise').value&&!x.archived);
      if(!exercise){message('wSessionMsg','ابتدا یک حرکت انتخاب کن.');return}
      const entry=buildSessionEntry(exercise.id,exercise.type,{reps:$('wEntryReps').value,weights:$('wEntryWeights').value,minutes:$('wEntryMinutes').value,distance:$('wEntryDistance').value});
      if(!entry){message('wSessionMsg',exercise.type==='strength'?'تکرارها و وزنه‌ها را بررسی کن؛ مثال: تکرار ۱۲،۱۰،۸ و وزنه ۰ یا ۱۰،۱۰،۱۲.':'مدت و مسافت فعالیت را بررسی کن.');return}
      sessionDraft.push(entry);renderSessionDraft();message('wSessionMsg','حرکت به جلسه اضافه شد.');
    }
    function saveSession(){
      const s=W.normalizeSession({id:id('ws'),date:sessionDate.value,durationMinutes:Number(sessionDuration.value),entries:sessionDraft,note:sessionNote.value});
      if(!s){message('wSessionMsg','تاریخ، مدت جلسه و حداقل یک حرکت معتبر لازم است.');return}
      const next=sessions.concat(s);if(!persist('workoutSessions',next,'wSessionMsg'))return;
      message('wSessionMsg','جلسه ذخیره شد؛ انجام فعالیت فقط با همین ثبت کاربر محسوب می‌شود.');
      sessionDraft=[];sessionNote.value='';sessionDuration.value='30';renderSessionDraft();refresh();
    }
    function renderSessions(){
      const box=$('wSessionList');box.textContent='';
      if(!sessions.length){box.appendChild(mk('div','box','هنوز جلسه‌ای ثبت نشده است.'));return}
      sessions.slice().sort((a,b)=>b.date.localeCompare(a.date)).slice(0,30).forEach(s=>{
        const names=s.entries.map(e=>{const ex=exercises.find(x=>x.id===e.exerciseId);return (ex?ex.name:'حرکت')+(e.type==='strength'?' · '+fa(e.sets.length)+' ست': ' · '+fa(e.durationMinutes)+' دقیقه')}).join('، ');
        const c=card(s.date,fa(s.durationMinutes)+' دقیقه · '+names+(s.note?' · '+s.note:''),a=>button(a,'حذف جلسه',()=>{if(persist('workoutSessions',sessions.filter(x=>x.id!==s.id),'wSessionMsg'))refresh()}));box.appendChild(c);
      });
    }
    function render(){
      const today=dk(Date.now()),from=new Date(Date.parse(today+'T00:00:00Z')-6*86400000).toISOString().slice(0,10),stats=W.sessionStats(sessions,from,today);
      $('wStatSessions').textContent=fa(stats.sessions);$('wStatMinutes').textContent=fa(stats.minutes);$('wStatSets').textContent=fa(stats.strengthSets);
      $('wTodayPlans').textContent='';
      const todayPlans=W.weeklyPlans(plans,weekday(today));
      if(!todayPlans.length)$('wTodayPlans').appendChild(mk('div','box','برای امروز برنامه تمرینی ثبت نشده است.'));
      todayPlans.forEach(p=>$('wTodayPlans').appendChild(card(p.title,p.items.map(i=>{const e=exercises.find(x=>x.id===i.exerciseId);return (e?e.name:'حرکت')+' · '+fa(i.sets)+'×'+fa(i.reps)}).join('، '))));
      renderExercises();renderPlans();renderSessions();
    }
    function bind(){
      $('wExerciseSave').addEventListener('click',saveExercise);$('wExerciseCancel').addEventListener('click',()=>{resetExercise();message('wExerciseMsg','')});
      $('wPlanAddItem').addEventListener('click',addPlanItem);$('wPlanSave').addEventListener('click',savePlan);$('wPlanCancel').addEventListener('click',()=>{resetPlan();message('wPlanMsg','')});
      $('wSessionAddEntry').addEventListener('click',addSessionEntry);$('wSessionSave').addEventListener('click',saveSession);
      $('wEntryExercise').addEventListener('change',()=>{const e=exercises.find(x=>x.id===$('wEntryExercise').value);$('wStrengthFields').hidden=!e||e.type!=='strength';$('wActivityFields').hidden=!e||e.type==='strength'});
    }
    refresh();resetExercise();resetPlan();sessionDate.value=dk(Date.now());renderSessionDraft();bind();
    return {render,refresh};
  }
  const api={asciiDigits,numberList,parseStrengthSets,buildSessionEntry,init};
  if(typeof module!=='undefined'&&module.exports)module.exports=api;else root.WorkoutUI=api;
})(typeof window!=='undefined'?window:this);
