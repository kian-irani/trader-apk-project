// Validated, versioned and recoverable local backup/restore.
(function(root){
  const VERSION=2;
  const JOURNAL_KEY='backupRestoreJournal';
  const WORKOUT_KEYS=['exercises','workoutPlans','workoutSessions'];
  const WORKOUT_ALL=WORKOUT_KEYS.concat(['workoutSchemaVersion']);
  const KEY_PATTERN=/^(mt|journal|cfg|open|tp|nw|lp|rtc|tasks|taskOverrides|sleepLog|sleepSettings|habits|habitLog|rtst\\d{4}-\\d{2}-\\d{2}|c[12]|c[0345]\\d{4}-\\d\\d-\\d\\d|rtd\\d{4}-\\d\\d-\\d\\d|im\\d+_[01]|exercises|workoutPlans|workoutSessions|workoutSchemaVersion)$/;
  const fail=(error,details)=>Object.assign({ok:false,error},details||{});
  function storageKeys(storage){
    const out=[];
    for(let i=0;i<storage.length;i++){const key=storage.key(i);if(key&&KEY_PATTERN.test(key)&&key!==JOURNAL_KEY)out.push(key);}
    return out;
  }
  function parseValue(data,key,required){
    if(!Object.prototype.hasOwnProperty.call(data,key)){return required?fail('missing_key',{key}):{ok:true,present:false};}
    if(typeof data[key]!=='string')return fail('invalid_value',{key});
    try{return {ok:true,present:true,value:JSON.parse(data[key])};}catch(e){return fail('invalid_json',{key});}
  }
  function validateData(input,models){
    if(!input||typeof input!=='object'||Array.isArray(input))return fail('invalid_data');
    const data={};
    for(const key of Object.keys(input)){
      if(!KEY_PATTERN.test(key)||key===JOURNAL_KEY)return fail('unknown_key',{key});
      if(typeof input[key]!=='string')return fail('invalid_value',{key});
      try{JSON.parse(input[key]);}catch(e){return fail('invalid_json',{key});}
      data[key]=input[key];
    }
    const parse=(key,required)=>parseValue(data,key,required);
    let r=parse('journal',false);if(!r.ok)return r;if(r.present&&!Array.isArray(r.value))return fail('invalid_journal');
    r=parse('tasks',false);if(!r.ok)return r;
    if(r.present&&(!Array.isArray(r.value)||!r.value.every(t=>models&&models.Planner&&models.Planner.normalizeTask(t,t&&t.id))))return fail('invalid_tasks');
    r=parse('taskOverrides',false);if(!r.ok)return r;
    if(r.present&&(!r.value||Array.isArray(r.value)||typeof r.value!=='object'||!Object.entries(r.value).every(([day,v])=>/^\\d{4}-\\d{2}-\\d{2}$/.test(day)&&v&&typeof v==='object'&&!Array.isArray(v)&&Object.values(v).every(x=>x&&typeof x==='object'&&Number.isInteger(Number(x.start))&&Number(x.start)>=0&&Number(x.start)<=1439))))return fail('invalid_task_overrides');
    r=parse('sleepLog',false);if(!r.ok)return r;
    if(r.present&&(!r.value||Array.isArray(r.value)||typeof r.value!=='object'||!Object.entries(r.value).every(([day,e])=>/^\\d{4}-\\d{2}-\\d{2}$/.test(day)&&models&&models.Sleep&&models.Sleep.normalizeEntry(e))))return fail('invalid_sleep_log');
    r=parse('sleepSettings',false);if(!r.ok)return r;
    if(r.present&&(!r.value||Array.isArray(r.value)||typeof r.value!=='object'||! [0,15,30,45,60].includes(Number(r.value.bedReminder))))return fail('invalid_sleep_settings');
    r=parse('habits',false);if(!r.ok)return r;
    if(r.present&&(!Array.isArray(r.value)||!r.value.every(h=>models&&models.Habits&&models.Habits.normalizeHabit(h,h&&h.id))))return fail('invalid_habits');
    r=parse('habitLog',false);if(!r.ok)return r;
    if(r.present&&(!models||!models.Habits||!models.Habits.validateLog(r.value)))return fail('invalid_habit_log');
    const hasWorkout=WORKOUT_ALL.some(k=>Object.prototype.hasOwnProperty.call(data,k));
    if(hasWorkout){
      for(const key of WORKOUT_KEYS){r=parse(key,true);if(!r.ok)return r;if(!Array.isArray(r.value))return fail('invalid_workout_store',{key});}
      r=parse('workoutSchemaVersion',false);if(!r.ok)return r;
      const version=r.present?r.value:0;
      const Store=models&&models.WorkoutStore,W=models&&models.Workouts;
      if(!Number.isInteger(version)||version<0)return fail('invalid_workout_version');
      if(!Store||!W)return fail('workout_validator_unavailable');
      if(version>Store.VERSION)return fail('unsupported_workout_version',{version,current:Store.VERSION});
      const normalized=Store.normalizeStores({exercises:JSON.parse(data.exercises),plans:JSON.parse(data.workoutPlans),sessions:JSON.parse(data.workoutSessions)},W);
      if(!normalized.ok)return fail('invalid_workout_data',{cause:normalized.error,details:normalized});
      data.exercises=JSON.stringify(normalized.stores.exercises);
      data.workoutPlans=JSON.stringify(normalized.stores.plans);
      data.workoutSessions=JSON.stringify(normalized.stores.sessions);
      data.workoutSchemaVersion=JSON.stringify(version);
    }
    return {ok:true,data,version:VERSION,hasWorkout:hasWorkout};
  }
  function recover(storage){
    if(!storage||typeof storage.getItem!=='function')return fail('storage_unavailable');
    let raw;try{raw=storage.getItem(JOURNAL_KEY);}catch(e){return fail('journal_read_failed');}
    if(raw===null)return {ok:true,recovered:false};
    let journal;
    try{journal=JSON.parse(raw);}catch(e){return fail('invalid_restore_journal');}
    if(!journal||journal.version!==1||!journal.snapshot||typeof journal.snapshot!=='object'||Array.isArray(journal.snapshot))return fail('invalid_restore_journal');
    for(const [key,value] of Object.entries(journal.snapshot))if(!KEY_PATTERN.test(key)||key===JOURNAL_KEY||(value!==null&&typeof value!=='string'))return fail('invalid_restore_journal');
    const restored=writeSnapshot(storage,journal.snapshot);
    if(!restored.ok){try{storage.setItem(JOURNAL_KEY,raw);}catch(e){}return fail('restore_recovery_failed');}
    return {ok:true,recovered:true};
  }
  function writeSnapshot(storage,snapshot){
    try{
      storageKeys(storage).forEach(key=>storage.removeItem(key));
      storage.removeItem(JOURNAL_KEY);
      Object.entries(snapshot).forEach(([key,value])=>{if(value!==null)storage.setItem(key,value);});
      return {ok:true};
    }catch(e){return fail('snapshot_write_failed');}
  }
  function create(storage,models){
    const recovered=recover(storage);if(!recovered.ok)return recovered;
    const Store=models&&models.WorkoutStore,W=models&&models.Workouts;
    if(!Store||!W)return fail('workout_validator_unavailable');
    const loaded=Store.load(storage,W);if(!loaded.ok)return fail('workout_store_invalid',{cause:loaded.error});
    const data={};
    storageKeys(storage).forEach(key=>{if(!WORKOUT_ALL.includes(key))data[key]=storage.getItem(key);});
    data.exercises=JSON.stringify(loaded.stores.exercises);
    data.workoutPlans=JSON.stringify(loaded.stores.plans);
    data.workoutSessions=JSON.stringify(loaded.stores.sessions);
    data.workoutSchemaVersion=JSON.stringify(Store.VERSION);
    const checked=validateData(data,models);if(!checked.ok)return checked;
    return {ok:true,backup:{app:'trader-journal',v:VERSION,data:checked.data}};
  }
  function validateBackup(backup,models){
    if(!backup||backup.app!=='trader-journal'||!Number.isInteger(backup.v)||backup.v<1)return fail('invalid_backup');
    if(backup.v>VERSION)return fail('unsupported_backup_version',{version:backup.v,current:VERSION});
    return validateData(backup.data,models);
  }
  function restore(storage,backup,models){
    const recovered=recover(storage);if(!recovered.ok)return recovered;
    const checked=validateBackup(backup,models);if(!checked.ok)return checked;
    const previous={};storageKeys(storage).forEach(key=>{previous[key]=storage.getItem(key);});
    const next=Object.assign({},checked.data);
    // Legacy backups predate workout storage. Preserve current workouts rather than deleting them.
    if(!checked.hasWorkout)WORKOUT_ALL.forEach(key=>{const value=storage.getItem(key);if(value!==null)next[key]=value;});
    let journal;
    try{journal=JSON.stringify({version:1,snapshot:previous});storage.setItem(JOURNAL_KEY,journal);}catch(e){return fail('journal_write_failed');}
    try{
      storageKeys(storage).forEach(key=>storage.removeItem(key));
      Object.entries(next).forEach(([key,value])=>storage.setItem(key,value));
      storage.removeItem(JOURNAL_KEY);
      return {ok:true,restoredKeys:Object.keys(next).length};
    }catch(e){
      const rollback=writeSnapshot(storage,previous);
      if(!rollback.ok){try{storage.setItem(JOURNAL_KEY,journal);}catch(journalError){}return fail('restore_failed_rollback_pending');}
      return fail('restore_failed_rolled_back');
    }
  }
  const api={VERSION,JOURNAL_KEY,KEY_PATTERN,WORKOUT_KEYS,WORKOUT_ALL,storageKeys,validateData,validateBackup,create,restore,recover};
  if(typeof module!=='undefined'&&module.exports)module.exports=api;else root.Backup=api;
})(typeof window!=='undefined'?window:this);
