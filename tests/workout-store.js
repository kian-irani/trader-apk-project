const Store=require('../app/src/main/assets/workout-store.js');
const W=require('../app/src/main/assets/workouts.js');
let failed=0;function test(name,fn){try{if(!fn())throw new Error('assertion failed');console.log('PASS '+name)}catch(e){failed++;console.error('FAIL '+name+' ['+e.message+']')}}
class MemoryStorage{
 constructor(seed,failKey){this.data=new Map(Object.entries(seed||{}));this.failKey=failKey||null;this.failOnce=!!failKey}
 getItem(k){return this.data.has(k)?this.data.get(k):null}
 setItem(k,v){if(this.failKey===k&&this.failOnce){this.failOnce=false;throw new Error('quota exceeded')}this.data.set(k,String(v))}
 removeItem(k){this.data.delete(k)}
}
const exercise={id:'push',name:'شنا',muscleGroup:'chest',type:'strength',equipment:'bodyweight'};
const plan={id:'plan-a',title:'قدرتی A',days:[0,2],items:[{exerciseId:'push',sets:3,reps:12,restSeconds:60,targetWeight:null}],enabled:true};
const session={id:'session-a',date:'2026-12-05',durationMinutes:30,entries:[{exerciseId:'push',type:'strength',sets:[{reps:12,weight:0}]}]};
const stores={exercises:[exercise],plans:[plan],sessions:[session]};
test('loads empty stores without writing an unnecessary version key',()=>{const s=new MemoryStorage(),r=Store.load(s,W);return r.ok&&!r.migrated&&r.stores.exercises.length===0&&s.getItem(Store.KEYS.version)===null});
test('saves and reloads all workout stores with schema version',()=>{const s=new MemoryStorage(),saved=Store.save(s,stores,W),loaded=Store.load(s,W);return saved.ok&&loaded.ok&&loaded.stores.exercises[0].id==='push'&&loaded.stores.plans.length===1&&loaded.stores.sessions.length===1&&s.getItem(Store.KEYS.version)==='1'});
test('migrates existing version-zero workout arrays to schema version one',()=>{const s=new MemoryStorage({exercises:JSON.stringify([exercise]),workoutPlans:'[]',workoutSessions:'[]'}),r=Store.load(s,W);return r.ok&&r.migrated&&s.getItem(Store.KEYS.version)==='1'});
test('does not overwrite corrupt JSON',()=>{const s=new MemoryStorage({exercises:'{broken','workoutPlans':'[]','workoutSessions':'[]'}),r=Store.load(s,W);return !r.ok&&r.error==='invalid_json'&&s.getItem('exercises')==='{broken'});
test('rejects invalid store shapes',()=>{const s=new MemoryStorage({exercises:'{}','workoutPlans':'[]','workoutSessions':'[]','workoutSchemaVersion':'1'}),r=Store.load(s,W);return !r.ok&&r.error==='invalid_shape'});
test('rejects plans and sessions with dangling exercise references',()=>{const bad={exercises:[exercise],plans:[{...plan,items:[{...plan.items[0],exerciseId:'missing'}]}],sessions:[]};return Store.normalizeStores(bad,W).error==='invalid_reference'});
test('rejects non-strength exercises in weekly strength plans',()=>{const cardio={...exercise,id:'walk',type:'walk'},bad={exercises:[cardio],plans:[{...plan,items:[{...plan.items[0],exerciseId:'walk'}]}],sessions:[]};return Store.normalizeStores(bad,W).error==='invalid_reference'});
test('rejects duplicate IDs in a store',()=>Store.normalizeStores({...stores,exercises:[exercise,exercise]},W).error==='duplicate_id');
test('rejects unsupported future schema versions without mutation',()=>{const s=new MemoryStorage({exercises:'[]',workoutPlans:'[]',workoutSessions:'[]',workoutSchemaVersion:'99'}),r=Store.load(s,W);return !r.ok&&r.error==='unsupported_version'&&s.getItem(Store.KEYS.version)==='99'});
test('rolls back earlier writes when a later localStorage write fails',()=>{const s=new MemoryStorage(),first=Store.save(s,stores,W);if(!first.ok)return false;const before=[...Object.values(Store.KEYS)].map(k=>s.getItem(k));s.failKey=Store.KEYS.plans;s.failOnce=true;const changed={...stores,exercises:[{...exercise,name:'شنا اصلاح‌شده'}]},r=Store.save(s,changed,W);const after=[...Object.values(Store.KEYS)].map(k=>s.getItem(k));return !r.ok&&!r.rollbackFailed&&before.every((v,i)=>v===after[i])});
test('rejects session entries whose type conflicts with the exercise catalog',()=>{const cardio={...exercise,id:'walk',type:'walk'},bad={exercises:[cardio],plans:[],sessions:[{...session,entries:[{exerciseId:'walk',type:'strength',sets:[{reps:10,weight:0}]}]}]};return Store.normalizeStores(bad,W).error==='invalid_reference'});
if(failed)process.exitCode=1;
