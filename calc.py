import heapq, collections, json
edges=[]; adj=collections.defaultdict(list)
for line in open('mapData.txt'):
    line=line.strip()
    if not line or line.startswith('#'): continue
    s,d,w=line.split(); w=int(w)
    edges.append((w,s,d)); adj[s].append((d,w)); adj[d].append((s,w))
nodes=sorted(adj)
def dij(start,end):
    dist={n:float('inf') for n in nodes}; dist[start]=0; prev={}
    pq=[(0,start)]
    while pq:
        du,u=heapq.heappop(pq)
        if du>dist[u]: continue
        for v,w in adj[u]:
            if du+w<dist[v]: dist[v]=du+w; prev[v]=u; heapq.heappush(pq,(dist[v],v))
    path=[]; at=end
    while at is not None: path.insert(0,at); at=prev.get(at)
    return ' -> '.join(path), dist[end]
parent={n:n for n in nodes}
def find(x):
    while parent[x]!=x: parent[x]=parent[parent[x]]; x=parent[x]
    return x
tot=0; used=0
for w,s,d in sorted(edges):
    if find(s)!=find(d): parent[find(s)]=find(d); tot+=w; used+=1
res={
 "node_count":len(nodes),
 "road_count":len(edges),
 "connected":used==len(nodes)-1,
 "Mimsin":dij('Meydan','Mimsin'),
 "Anbar":dij('Meydan','Anbar'),
 "Gesi":dij('Meydan','Gesi'),
 "MST_total":tot,
}
open('calc_result.json','w').write(json.dumps(res,indent=2))
