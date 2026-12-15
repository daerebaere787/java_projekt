"""Original instrumental arrangements for Guitar Empire 8, offline renderer.
Requires Python/numpy and libfluidsynth only to regenerate; not required to play.
Uses the included TimGM6mb soundfont. No external recordings or melodies.
"""
import ctypes as C, ctypes.util, pathlib, wave
import numpy as np
ROOT=pathlib.Path(__file__).resolve().parents[1]
lib=C.CDLL(ctypes.util.find_library('fluidsynth'))
def fn(name,ret,args):
    f=getattr(lib,name); f.restype=ret; f.argtypes=args; return f
P=C.c_void_p; I=C.c_int; D=C.c_double; S=C.c_char_p
settings=fn('new_fluid_settings',P,[])(); fn('fluid_settings_setnum',I,[P,S,D])(settings,b'synth.sample-rate',44100.)
fn('fluid_settings_setnum',I,[P,S,D])(settings,b'synth.gain',.7)
synth=fn('new_fluid_synth',P,[P])(settings)
font=fn('fluid_synth_sfload',I,[P,S,I])(synth,str(ROOT/'licenses/soundfont-source/TimGM6mb.sf2').encode(),1)
assert font>=0
select=fn('fluid_synth_program_select',I,[P,I,I,I,I]); on=fn('fluid_synth_noteon',I,[P,I,I,I]); off=fn('fluid_synth_noteoff',I,[P,I,I]); cc=fn('fluid_synth_cc',I,[P,I,I,I]); write=fn('fluid_synth_write_s16',I,[P,I,P,I,I,P,I,I]); reset=fn('fluid_synth_system_reset',I,[P]);
# Em7, Cmaj7, Gadd9, Dsus2. New themes, different timbre and dynamics.
arr=[('menu',88,27,4, [55,52,59,57],True),('training',66,24,0,[55,59,57,54],False),('studio',70,26,4,[59,55,62,57],False),('club',74,27,4,[52,55,59,57],True),('stadium',80,26,0,[59,64,62,57],True)]
chords=[(40,[52,55,59,62]),(36,[52,55,59,60]),(43,[50,55,57,59]),(38,[50,54,57,64])]
for name,bpm,guitar,keys,melody,drums in arr:
    reset(synth)
    for c,p in [(0,guitar),(1,33),(2,keys),(3,25)]:select(synth,c,font,0,p)
    select(synth,9,font,128,0)
    for c,vol,pan in [(0,83,42),(1,78,64),(2,58,85),(3,52,74),(9,58,64)]:cc(synth,c,7,vol);cc(synth,c,10,pan)
    events=[]; beat=44100*60/bpm; total=round(16*beat)
    def note(ch,p,t,d,v):
        events.append((round(t*beat),1,ch,p,v));events.append((round((t+d)*beat),0,ch,p,0))
    for loop in range(3):
        for bar,(root,chord) in enumerate(chords):
            t=loop*16+bar*4
            for k,idx in enumerate([0,2,1,3,0,2,1,2]):note(0,chord[idx],t+k*.5,.86,68 if k%2==0 else 54)
            note(1,root,t,1.7,67);note(1,root+7,t+2, .85,54);note(1,root,t+3, .7,60)
            for pitch in chord:note(2,pitch+12,t,3.65,40)
            note(3,melody[bar]+12,t+1.5,1.25,57);note(3,chord[2]+12,t+3,.8,47)
            if drums:
                for k in range(4):
                    note(9,36 if k%2==0 else 38,t+k,.12,57 if k%2==0 else 43)
                    note(9,42,t+k+.5,.10,35)
            else:
                note(9,36,t,.12,38);note(9,42,t+2,.10,27)
    events.sort(); out=np.zeros((total*3+4,2),np.int16); pos=0
    for at,kind,ch,p,v in events:
        if at>len(out):break
        if at>pos:
            chunk=out[pos:at]; ptr=C.c_void_p(chunk.ctypes.data);write(synth,len(chunk),ptr,0,2,ptr,1,2);pos=at
        (on(synth,ch,p,v) if kind else off(synth,ch,p))
    if pos<len(out):
        chunk=out[pos:];ptr=C.c_void_p(chunk.ctypes.data);write(synth,len(chunk),ptr,0,2,ptr,1,2)
    a=out[total:total*2].astype(np.float64);a-=a.mean(axis=0);peak=np.max(abs(a));a*=12500/max(peak,1)
    # very short fade at the seam, no discontinuity on looping
    n=220;a[:n]*=np.linspace(0,1,n)[:,None];a[-n:]*=np.linspace(1,0,n)[:,None]
    with wave.open(str(ROOT/'assets/music'/f'{name}.wav'),'wb') as w:w.setnchannels(2);w.setsampwidth(2);w.setframerate(44100);w.writeframes(a.astype('<i2').tobytes())
    print(name,bpm,round(total/44100,2), 's', 'RMS',round(np.sqrt(np.mean(a*a))))
