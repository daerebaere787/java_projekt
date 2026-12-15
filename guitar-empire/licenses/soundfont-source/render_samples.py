import ctypes as c, numpy as np, pathlib,sys
lib=c.CDLL('libfluidsynth.so.3')
def fn(name,restype,args):
 f=getattr(lib,name);f.restype=restype;f.argtypes=args;return f
P=c.c_void_p;I=c.c_int;S=c.c_char_p;D=c.c_double
settings=fn('new_fluid_settings',P,[])();fn('fluid_settings_setnum',I,[P,S,D])(settings,b'synth.sample-rate',44100.0);fn('fluid_settings_setnum',I,[P,S,D])(settings,b'synth.gain',0.85)
fn('fluid_settings_setint',I,[P,S,I])(settings,b'synth.reverb.active',0);fn('fluid_settings_setint',I,[P,S,I])(settings,b'synth.chorus.active',0)
synth=fn('new_fluid_synth',P,[P])(settings);sfid=fn('fluid_synth_sfload',I,[P,S,I])(synth,sys.argv[1].encode(),1);assert sfid>=0
program=fn('fluid_synth_program_select',I,[P,I,I,I,I]);noteon=fn('fluid_synth_noteon',I,[P,I,I,I]);noteoff=fn('fluid_synth_noteoff',I,[P,I,I]);off=fn('fluid_synth_all_sounds_off',I,[P,I]);write=fn('fluid_synth_write_s16',I,[P,I,P,I,I,P,I,I]);out=pathlib.Path(sys.argv[2]);out.mkdir(parents=True,exist_ok=True)
# 0-index GM programs: clean electric, overdriven guitar, distortion guitar.
for mode,pr in enumerate((27,29,30)):
 for midi in range(40,89):
  off(synth,0);program(synth,0,sfid,0,pr);noteon(synth,0,midi,95)
  n=33075;st=np.zeros((n,2),dtype=np.int16);hold=25000
  write(synth,hold,st.ctypes.data,0,2,st.ctypes.data,1,2);noteoff(synth,0,midi)
  write(synth,n-hold,st.ctypes.data,hold*2,2,st.ctypes.data,hold*2+1,2)
  mono=st.astype(np.float64).mean(axis=1);peak=max(1,np.max(np.abs(mono)));mono*=min(12,22500/peak)
  mono*=np.minimum(1,np.arange(n)/64)*np.minimum(1,np.arange(n,0,-1)/1600)
  (out/f'{mode}-{midi}.pcm').write_bytes(np.clip(mono,-32767,32767).astype('<i2').tobytes())
fn('delete_fluid_synth',None,[P])(synth);fn('delete_fluid_settings',None,[P])(settings)
