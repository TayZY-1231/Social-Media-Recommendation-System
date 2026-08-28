package socialmedia;

import java.util.List;

public interface Graph<V> {
    
    public int getSize();
   
    public List<V> getVertices();
    
    public V getVertex(int index);
    
    public int getIndex(V v);
    
    public List<Integer> getNeighbors(int index);
    
    public int getDegree(int v);
    
    public void printEdges();
    
    public void clear();
    
    public boolean addVertex(V vertex);
    
    public boolean addEdge(int u, int v);
    //obtain dfs tree starting from v
    public AbstractGraph<V>.Tree dfs(int v);
    //obtain a bfs tree starting from v
    public AbstractGraph<V>.Tree bfs(int v);
    
}