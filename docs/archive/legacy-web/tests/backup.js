'use strict';
const assert=require('node:assert/strict');
const Backup=require('../web/backup.js');
const Store=require('../web/workout-store.js');
const W=require('../web/workouts.js');
const models={WorkoutStore:Store,Workouts:W};
class MemoryStorage{
  constructor(seed,failKey){this.data=new Map(Object.entries(seed||{}));this.failKey=failKey||null;this.failOnce=!!failKey;}
  get length(){return this.data.size;}
  key(i){return [...this.data.keys()][i]??null;}
  getItem(k){return this.data.has(k)?this.data.get(k):null;}
  setItem(k,v){if(this.failKey===k&&this.failOnce){this.failOnce=false;throw new Error('quota exceeded');}this.data.set(k,String(v));}
  removeItem(k){this.data.delete(k);}
}
function json(value){return JSON.stringify(value);}
const exercise={id:'push',name:'شنا',muscleGroup:'chest',type:'strength',equipment:'bodyweight'};
const plan={id:'plan-a',title:'قدرتی A',days:[0],items:[{exerciseId:'push',sets:3,reps:12,restSeconds:60,targetWeight:0}]};
const session={id:'session-a',date:'2026-12-06',durationMinutes:30,entries:[{exerciseId:'push',type:'strength',sets:[{reps:12,weight:0}]}]};
const seed={
  cfg:json({name:'Kian'}),
  journal:json([]),
  exercises:json([exercise]),
  workoutPlans:json([plan]),
  workoutSessions:json([session]),
  workoutSchemaVersion:json(1)
};
let failed=0;
function test(name,fn){try{assert.equal(fn(),true);console.log('PASS '+name);}catch(e){failed++;console.error('FAIL '+name+' ['+e.message+']');}}
function same(a,b){return json(a)===json(b);}
test('creates a versioned backup with workout data',()=>{const s=new MemoryStorage(seed);const r=Backup.create(s,models);return r.ok&&r.backup.v===2&&JSON.parse(r.backup.data.exercises).length===1&&JSON.parse(r.backup.data.workoutSchemaVersion)===1;});
test('does not export internal recovery journals',()=>{const s=new MemoryStorage({...seed,workoutStoreJournal:json({exercises:seed.exercises,workoutPlans:seed.workoutPlans,workoutSessions:seed.workoutSessions,workoutSchemaVersion:seed.workoutSchemaVersion})});const r=Backup.create(s,models);return r.ok&&!('workoutStoreJournal'in r.backup.data)&&!('backupRestoreJournal'in r.backup.data);});
test('accepts a legacy v1 backup without workout keys',()=>Backup.validateBackup({app:'trader-journal',v:1,data:{cfg:json({name:'old'}),journal:json([])}},models).ok);
test('rejects a future backup version',()=>Backup.validateBackup({app:'trader-journal',v:999,data:{}},models).error==='unsupported_backup_version');
test('rejects malformed JSON without changing storage',()=>{const s=new MemoryStorage(seed);const r=Backup.restore(s,{app:'trader-journal',v:2,data:{cfg:'{' }},models);return r.error==='invalid_json'&&s.getItem('cfg')===seed.cfg;});
test('rejects unknown keys',()=>Backup.validateBackup({app:'trader-journal',v:2,data:{evil:json(1)}},models).error==='unknown_key');
test('rejects partial workout stores',()=>Backup.validateBackup({app:'trader-journal',v:2,data:{exercises:json([])}},models).error==='missing_key');
test('rejects unsupported future workout schema',()=>Backup.validateBackup({app:'trader-journal',v:2,data:{exercises:json([]),workoutPlans:json([]),workoutSessions:json([]),workoutSchemaVersion:json(999)}},models).error==='unsupported_workout_version');
test('rejects dangling workout references',()=>{const data={exercises:json([exercise]),workoutPlans:json([{...plan,items:[{...plan.items[0],exerciseId:'missing'}]}]),workoutSessions:json([]),workoutSchemaVersion:json(1)};return Backup.validateBackup({app:'trader-journal',v:2,data},models).error==='invalid_workout_data';});
test('restores a full backup round-trip',()=>{const source=new MemoryStorage(seed),made=Backup.create(source,models),target=new MemoryStorage({cfg:json({name:'new'}),journal:json([{id:1}])});const result=Backup.restore(target,made.backup,models);const exercises=JSON.parse(target.getItem('exercises')||'null'),plans=JSON.parse(target.getItem('workoutPlans')||'null'),sessions=JSON.parse(target.getItem('workoutSessions')||'null');return result.ok&&target.getItem('cfg')===seed.cfg&&exercises[0].name==='شنا'&&plans[0].title==='قدرتی A'&&sessions[0].id==='session-a'&&target.getItem('workoutSchemaVersion')===json(1)&&target.getItem('backupRestoreJournal')===null;});
test('legacy restore preserves existing workout records',()=>{const s=new MemoryStorage({...seed,cfg:json({name:'before'})});const r=Backup.restore(s,{app:'trader-journal',v:1,data:{cfg:json({name:'legacy'})}},models);return r.ok&&s.getItem('cfg')===json({name:'legacy'})&&s.getItem('exercises')===seed.exercises&&s.getItem('workoutPlans')===seed.workoutPlans&&s.getItem('workoutSessions')===seed.workoutSessions;});
test('failed import rolls back every previous key',()=>{const s=new MemoryStorage(seed,'cfg');const before=Object.fromEntries([...s.data]);const backup={app:'trader-journal',v:2,data:{cfg:json({name:'after'}),journal:json([])}};const r=Backup.restore(s,backup,models);return r.error==='restore_failed_rolled_back'&&same(Object.fromEntries([...s.data]),before);});
test('journal write failure leaves storage untouched',()=>{const s=new MemoryStorage(seed,'backupRestoreJournal');const before=Object.fromEntries([...s.data]);const r=Backup.restore(s,{app:'trader-journal',v:2,data:{cfg:json({name:'after'})}},models);return r.error==='journal_write_failed'&&same(Object.fromEntries([...s.data]),before);});
test('recovers an interrupted restore from its journal',()=>{const snapshot={cfg:seed.cfg,exercises:seed.exercises,workoutPlans:seed.workoutPlans,workoutSessions:seed.workoutSessions,workoutSchemaVersion:seed.workoutSchemaVersion};const s=new MemoryStorage({cfg:json({name:'partial'}),backupRestoreJournal:json({version:1,snapshot})});const r=Backup.recover(s);return r.ok&&r.recovered&&s.getItem('cfg')===seed.cfg&&s.getItem('exercises')===seed.exercises&&s.getItem('backupRestoreJournal')===null;});
test('rejects invalid restore journal without touching records',()=>{const s=new MemoryStorage({cfg:seed.cfg,backupRestoreJournal:'{' });const r=Backup.recover(s);return r.error==='invalid_restore_journal'&&s.getItem('cfg')===seed.cfg;});
if(failed)process.exitCode=1;
