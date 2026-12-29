import argparse, pathlib, json
import numpy as np
from scipy.io import wavfile
from scipy.signal import welch
from sklearn.model_selection import GroupShuffleSplit
from sklearn.linear_model import LogisticRegression
from sklearn.preprocessing import StandardScaler
from sklearn.pipeline import make_pipeline
from sklearn.metrics import classification_report
import joblib
p=argparse.ArgumentParser()
p.add_argument("dataset",type=pathlib.Path)
p.add_argument("--kind",choices=["heart","lung"],default="heart")
a=p.parse_args()
def features(x,fs):
    x=np.asarray(x,dtype=float)
    if x.ndim>1:x=x.mean(axis=1)
    if len(x)<fs//2:return None
    x=x-x.mean()
    f,s=welch(x,fs,nperseg=min(len(x),1024))
    bands=[(25,60),(60,120),(120,250),(250,500),(500,1000),(1000,1800)]
    total=s.sum()+1e-20
    return [float(np.log10((s[(f>=lo)&(f<hi)].sum()+1e-20)/total)) for lo,hi in bands]
X=[];Y=[];G=[]
for w in sorted(a.dataset.rglob("*.wav")):
    fs,x=wavfile.read(w)
    patient=w.stem.split("_")[0]
    if a.kind=="heart":
        meta=w.parent/(patient+".txt")
        if not meta.exists():continue
        label=next((l.split(":",1)[1].strip() for l in meta.read_text().splitlines() if l.startswith("#Murmur:")),"")
        if label not in ("Present","Absent"):continue
        v=features(x,fs)
        if v is not None:X.append(v);Y.append(label);G.append(patient)
    else:
        meta=w.with_suffix(".txt")
        if not meta.exists():continue
        for line in meta.read_text().splitlines():
            t=line.split()
            if len(t)!=4:continue
            start,end,c,wheeze=map(float,t)
            v=features(x[int(start*fs):int(end*fs)],fs)
            if v is not None:X.append(v);Y.append(str(int(c))+str(int(wheeze)));G.append(patient)
if len(set(G))<10:raise RuntimeError("Insufficient patient groups")
X=np.asarray(X);Y=np.asarray(Y);G=np.asarray(G)
tr,te=next(GroupShuffleSplit(n_splits=1,test_size=.25,random_state=42).split(X,Y,G))
assert not set(G[tr]) & set(G[te])
m=make_pipeline(StandardScaler(),LogisticRegression(max_iter=1000,class_weight="balanced"))
m.fit(X[tr],Y[tr])
report=classification_report(Y[te],m.predict(X[te]),output_dict=True,zero_division=0)
pathlib.Path("research-output").mkdir(exist_ok=True)
pathlib.Path("research-output/report.json").write_text(json.dumps({"kind":a.kind,"train_patients":len(set(G[tr])),"test_patients":len(set(G[te])),"metrics":report,"warning":"Research only; no phone validation"},indent=2))
joblib.dump(m,"research-output/model.joblib")

sc,lr=m.steps[0][1],m.steps[1][1]
pathlib.Path("research-output/model.json").write_text(json.dumps({"mean":sc.mean_.tolist(),"scale":sc.scale_.tolist(),"coef":lr.coef_[0].tolist(),"intercept":float(lr.intercept_[0]),"classes":lr.classes_.tolist(),"all_coef":lr.coef_.tolist(),"all_intercept":lr.intercept_.tolist()}))
