package Datastructure.DSMAlgo;

import Datastructure.DSM;
import Datastructure.MatrixEntry;

import java.util.*;

/**
 * Enthält Methoden zur Suche von Sequencing-Zyklen.
 * 
 * @author Stefan Hildebrand
 * @version seit 0.4.0
 */
public class Cycleutil
{
    /**
     * Gibt die beim Sequencing untrennbaren Elemente von matrix aus.
     * Die Datenstruktur SCycle enthält die Indizes einer Gruppe untrennbarer Elemente.
     */
    /*
     * Gibt die Sequencing-Zyklen für die gegebene Matrix aus.
     */
    public SCycle[] findSCycles (DSM DSM)
    {
        //return findElementarySCycles(matrix);
        return uniteSCycles (findElementarySCycles (DSM));
    }
    
    /*
     * Vereint eine gegebene Liste von unfertigen Cycles zu einer fertigen Liste ohne Dopplungen.
     * Alle Zykel, die gemeinsame Knoten haben, werden zusammengefasst.
     */
    private SCycle[] uniteSCycles (SCycle[] cycles)
    {
        ArrayList <SCycle> unitedCycles = new ArrayList <SCycle>();
        
        for (int i = 0; i < cycles.length; ++i)
        {
            if (cycles[i] != null)
            {
                for (int y = i+1; y < cycles.length; ++y)
                {
                    if ((cycles[i] != null) && (cycles[y] != null) && (cycles[i].belongsTo (cycles[y])))
                    {
                        cycles[i] = cycles[i].unite(cycles[y]);
                        cycles[y] = null;
                    }
                }
            }
        }
        
        for (int i = 0; i < cycles.length; ++i)
        {
            if (cycles[i] != null && cycles[i].getMembers().length > 0)
            {
                unitedCycles.add(cycles[i]);
            }
        }
        return unitedCycles.toArray (new SCycle[0]);
    }
    
    /*
     * Findet unfertige oder elementare Sequencing-Zykel:
     * Erzeugt Zykel für jeden Knoten.
     * In diesen Zykel werden alle cyclePartners, 
     *  also alle direkten oder indirekten Kinder gespeichert, 
     *  die gleichzeitig (direkter oder indirekter) Vater dieses Knotens sind.
     */
    private SCycle[] findElementarySCycles (DSM DSM)
    {
        SCycle[] elementaryCycles = new SCycle[DSM.getDimension()];
        for (int i = 0; i < elementaryCycles.length; ++i)
        {
            elementaryCycles[i] = new SCycle (new int[0]);
            for (int y = 0; y < elementaryCycles.length; ++y)
            {
                if ((i != y) && (cyclePartners (i, y, DSM)))
                {
                    elementaryCycles[i].addKnot (i);
                    elementaryCycles[i].addKnot(y);
                    elementaryCycles[y] = null;
                }
            }
        }
        return elementaryCycles;
    }
    
    /*
     * true heißt, es gibt einen Zykel, der A und B enthält.
     * false heißt aber noch nicht, dass A und B nicht zu einem Sequencing-Cluster gehören
     */
    private boolean cyclePartners (int indA, int indB, DSM DSM)
    {
        if (isAfatherofB (indA, indB, DSM) && isAfatherofB (indB, indA, DSM)) return true;
        return false;
    }
    
    /*
     * Führt ein Weg von A nach B?
     */
    private boolean isAfatherofB (int indA, int indB, DSM DSM)
    {
        boolean[] visited = new boolean[DSM.getDimension()];
        for (boolean v : visited) v = false;
        
        return isAfatherofB (indA, indB, DSM, visited);
    }
    
    /*
     * Ist A ein Vater von B?
     * Oder anders:
     * Ist B ein Kind von A?
     */
    private boolean isAfatherofB (int indA, int indB, DSM DSM, boolean[] visited)
    {
        Integer[] childrenOfA = directChildrenOf (indA, DSM);
        for (int i = 0; i < childrenOfA.length; ++i)
        {
            if (childrenOfA[i] == indB) return true;
        }
        for (int i = 0; i < childrenOfA.length; ++i)
        {
            if (!visited[childrenOfA[i]])
            {
                visited[childrenOfA[i]] = true;
                if (isAfatherofB (childrenOfA[i], indB, DSM, visited))
                {
                    return true;
                }
            }
        }
        return false;
    }
    
    /*
     * Welche Knoten hängen direkt von fatherIndex ab?
     */
    private Integer[] directChildrenOf (int fatherIndex, DSM dsm)
    {
        //MatrixEntry[][] table = DSM.getTable();
        
        ArrayList <Integer> children = new ArrayList<Integer>();
        
        for (int i = 0; i < dsm.getDimension(); ++i)
        {
            if (dsm.getEntry(i, fatherIndex).getValue()>0)
            {
                children.add(new Integer (i));
            }
        }
        
        return children.toArray (new Integer[0]);
    }
}
