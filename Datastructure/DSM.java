package Datastructure;

import Datastructure.DSMAlgo.*;
import Util.*;

import java.util.ArrayList;

/**
 * Eine Datenstruktur für die Matrix, auf der später die Operationen ausgeführt werden.
 * 
 * @author Stefan Hildebrand
 * @version 0.3
 */
public class DSM extends Matrix
{
    /** Liste der Bezeichnungen für die Elemente (Zeilen-/ Spaltennamen).
     *  Sortiert nach Reihenfolge der Tabelle 
     */
    private MatrixElement[] elements;
    private DSMCluster[] clusters;

    /** elements[elementIndices[i]] gives element i according to the current sorting.
        elements and table raw data (in arrays) stay in the order in which they are created.
     */
    private int[] elementIndices;
    
    private static final double maxRel = Double.parseDouble(Conf.getConf().getEntry ("maxRel"));
    private static final double defRel = Double.parseDouble(Conf.getConf().getEntry ("defRel"));

    protected ArrayList<DMM> dmmsInCols;
    protected ArrayList<DMM> dmmsInLines;
    
    public DSM()
    {
        table = new MatrixEntry[0][0];
        elements = new MatrixElement[0];
        elementIndices = new int[0];
        initialiseMiscData ();
        dmmsInCols = new ArrayList<DMM>();
        dmmsInLines = new ArrayList<DMM>();
    }
    public DSM(MatrixElement[] elements)
    {
        this.elements = elements;
        elementIndices = new int[elements.length];
        for (int i = 0; i < elements.length; i++){
            elementIndices[i] = i;
        }

        table = new MatrixEntry[elements.length][elements.length];
        for (int i = 0; i < getDimension(); ++i)
        {
            for (int j = 0; j < getDimension(); ++j)
            {
                if (i != j)
                {
                    table[i][j] = new MatrixEntry(Conf.getConf().getDoubleEntry("defRel"));
                }
                else
                {
                    table[i][j] = new MatrixEntry(Conf.getConf().getDoubleEntry("maxRel"));
                }
            }
        }
        initialiseMiscData ();
        dmmsInCols = new ArrayList<DMM>();
        dmmsInLines = new ArrayList<DMM>();
    }
    public DSM(MatrixEntry[][] table, MatrixElement[] elements, int[] elementIndices)
    {
        this.table = table;
        this.elements = elements;
        this.elementIndices = elementIndices;
        initialiseMiscData ();
        dmmsInCols = new ArrayList<DMM>();
        dmmsInLines = new ArrayList<DMM>();
    }
    
    private void initialiseMiscData ()
    {
        miscData = new MatrixData (MatrixData.MatrixTypes.DSM);
        miscData.setAlgoType (MatrixData.algorithmTypes.raw);        
    }

    public MatrixElement[] getElements ()
    {
        MatrixElement[] sortedElements = new MatrixElement[getDimension()];
        for (int i = 0; i < getDimension(); i++){
            sortedElements[i] = elements[elementIndices[i]];
        }
        return sortedElements;
    }

    public int[] getElementIndices ()
    {
        return elementIndices;
    }

    @Override
    public MatrixElement getElementInLine(int elemIndex) {
        return elements[elementIndices[elemIndex]];
    }

    @Override
    public MatrixElement getElementInColumn(int elemIndex) {
        return getElementInLine(elemIndex);
    }

    public MatrixElement getElement (int elemIndex) {return getElementInLine(elemIndex);}

    public int getLineCount() {return elements.length; }
    public  int getColumnCount()  {return elements.length; }
    public int getDimension() {return elements.length; }
    public MatrixEntry getEntry (int line, int column)
    {
        return table[elementIndices[line]][elementIndices[column]];
    }
    public MatrixEntry getEntryRaw (int line, int column) {
        return table[line][column];
    }

    public MatrixEntry[][] getTableToDisplay () {
        MatrixEntry[][] displayTable = new MatrixEntry[getDimension()][getDimension()];
        for (int i = 0; i < getDimension(); i++){
            for (int j = 0; j < getDimension(); j++){
                displayTable[i][j] = getEntry(i, j);
            }
        }
        return displayTable;
    }

    public DSMCluster[] getClusters()
    {
        return clusters;
    }
    public DSM getClusteringCopy()
    {
        MatrixEntry[][] newtable = new MatrixEntry[getDimension()][getDimension()];
        MatrixElement[] newelements = new MatrixElement[getDimension()];
        int[] newelementIndices = new int[getDimension()];
        DSMCluster[] newclusters = null;
        if (clusters != null)
        {
            newclusters = new DSMCluster[clusters.length];
        }
        for (int i = 0; i < getDimension(); ++i)
        {
            for (int j = 0; j < getDimension(); ++j)
            {
                newtable[i][j] = table[i][j].copy();
            }
            newelements[i] = getElement(i).copy(); //Kopie, aber Cluster wird übernommen!
            newelementIndices[i] = elementIndices[i];
            
            if (newclusters != null)
            {
                int index;
                if ((index = Util.contains (newclusters, newelements[i].getCluster().getID())) > -1) //Wurde das Cluster bereits kopiert?
                {
                    newclusters[index].addElement(newelements[i]); //Elementkopie bei Clusterkopie anmelden
                    newelements[i].setCluster(newclusters[index]); //Clusterkopie bei Elementkopie anmelden
                }
                else //Hier Cluster kopieren
                {
                    index = Util.firstNullEntry(newclusters); //Wo kann die neue Clusterkopie hin?
                    newclusters[index] = newelements[i].getCluster().copy(); //Clusterkopie dorthin speichern
                    newclusters[index].addElement(newelements[i]); //Elementkopie bei der Clusterkopie anmelden
                    newelements[i].setCluster(newclusters[index]); //Clusterkopie bei Elementkopie anmelden
                }
            }
        }
       
        DSM newDSM = new DSM(newtable, newelements, newelementIndices);
        newDSM.setClusters(newclusters);

        newDSM.dmmsInLines = this.dmmsInLines;
        newDSM.dmmsInCols = this.dmmsInCols;

        return newDSM;
    }


    public void setEntry (int row, int col, MatrixEntry entry)
    {
        table[elementIndices[row]][elementIndices[col]] = entry;
    }
    public void setClusters (DSMCluster[] clusters)
    {
        this.clusters = clusters;
    }
        
    
    //=========================================//
    //Sektion normale Datenstruktur-operationen
    //=========================================//
    
    /** Methode zum Einsortieren eines komplett neuen Elementes
     *  (neue Zeile und neue Spalte)
     *  @param index An welcher Stelle soll das neue Element eingefügt werden? Das neue Element bekommt den Index index
     *  @param element Das einzusortierende Element
     *  @param line Die Werte für die Zeile des neuen Elementes
     *  @param column Die Werte für die Spalte des neuen Elementes
     */
    public void insertElement (int index, MatrixElement element, MatrixEntry[] line, MatrixEntry[] column)
    {
        MatrixElement[] elementTemp = new MatrixElement[elements.length + 1];

        System.arraycopy(elements, 0, elementTemp, 0, getDimension());
        elementTemp[getDimension()] = element;

        int[] elementIndicesTemp = new int[elements.length + 1];
        System.arraycopy(elementIndices, 0, elementIndicesTemp, 0, index);
        elementIndicesTemp[index] = getDimension();
        System.arraycopy(elementIndices, index, elementIndicesTemp, index + 1, elements.length - index);

        MatrixEntry[][] tableTemp = new MatrixEntry[getDimension() + 1][getDimension() + 1];
        for (int i = 0; i < getDimension(); ++i)
        {
            System.arraycopy(table[i], 0, tableTemp[i], 0, getDimension());
        }
        
        for (int i = 0; i < getDimension() + 1; ++i)
        {
            tableTemp[elementIndicesTemp[i]][elementIndicesTemp[index]] = column[i];
            tableTemp[elementIndicesTemp[index]][elementIndicesTemp[i]] = line[i];
        }

        tableTemp[getDimension()][getDimension()] = new MatrixEntry(maxRel, "", "", element.getResponsible(), null);
        
        elements = elementTemp;
        table = tableTemp;
        elementIndices = elementIndicesTemp;

        for (DMM dmm : dmmsInLines){
            dmm.updateInsert();
        }
        for (DMM dmm : dmmsInCols){
            dmm.updateInsert();
        }
    }
    
    /**
     * Fügt ein neues Element an der Stelle index hinzu.
     * @param index An welcher Stelle soll das neue Element eingefügt werden? Das neue Element bekommt den Index index
     * @param element Das einzusortierende Element
     */
    public void insertElement (int index, MatrixElement element)
    {
        MatrixEntry[] line = new MatrixEntry[getDimension() +1];
        MatrixEntry[] column = new MatrixEntry[getDimension() +1];
        for (int i = 0; i < line.length; ++i)
        {
            line[i] = new MatrixEntry(defRel, "", "", element.getResponsible(), null);
            column[i] = new MatrixEntry(defRel, "", "", element.getResponsible(), null);
        }

        insertElement (index, element, line, column);
    }


    /** Methode zum Einsortieren eines komplett neuen Elementes
     *  (neue Zeile und neue Spalte)
     *  Das neue Element wird ganz am Ende der Matrix einsortiert.
     *  @param element Das einzusortierende Element
     *  @param line Die Werte für die Zeile des neuen Elementes
     *  @param column Die Werte für die Spalte des neuen Elementes
     */
    public void insertElement (MatrixElement element, MatrixEntry[] line, MatrixEntry[] column)
    {
        insertElement (this.getDimension(), element, line, column);
    }
    
    public void swapElement (int indA, int indB)
    {
        int temp = elementIndices[indA];
        elementIndices[indA] = elementIndices[indB];
        elementIndices[indB] = temp;
    }
    
    /** Methode zum Entfernen eines kompletten Elementes
     *  @param index Nullbasiert, hier wird entfernt.
     */
    public void removeElement (int index)
    {
        int rawIndex = elementIndices[index];
        MatrixElement[] elementTemp = new MatrixElement[getDimension()-1];
        MatrixEntry[][] tableTemp = new MatrixEntry[getDimension() -1][getDimension()-1];
        int[] elementIndicesTemp = new int[getDimension()-1];

        System.arraycopy(elementIndices, 0, elementIndicesTemp, 0, index);
        if (elementIndices.length - (index + 1) >= 0)
            System.arraycopy(elementIndices, index + 1, elementIndicesTemp, index + 1 - 1, elementIndices.length - (index + 1));

        for (int i = 0; i < elementIndicesTemp.length; i++){
            if (elementIndicesTemp[i] > rawIndex) {
                elementIndicesTemp[i] -= 1;
            }
        }


        for (int i = 0; i < rawIndex; ++i)
        {
            elementTemp[i] = elements[i];
            System.arraycopy(table[i], 0, tableTemp[i], 0, rawIndex);
            if (getDimension() - (rawIndex + 1) >= 0)
                System.arraycopy(table[i], rawIndex + 1, tableTemp[i], rawIndex, getDimension() - (rawIndex + 1));
        }
        for (int i = rawIndex+1; i < elements.length; ++i)
        {
            elementTemp [i-1] = elements[i];
            System.arraycopy(table[i], 0, tableTemp[i - 1], 0, rawIndex);
            if (getDimension() - (rawIndex + 1) >= 0)
                System.arraycopy(table[i], rawIndex + 1, tableTemp[i - 1], rawIndex, getDimension() - (rawIndex + 1));
        }
        
        elements = elementTemp;
        table = tableTemp;
        elementIndices = elementIndicesTemp;

        //new Exception().printStackTrace();

        //System.out.println("dmmsInLines Size: " + dmmsInLines.size());

        for (DMM dmm : dmmsInLines){
            System.out.println ("line: " + dmm.getMiscData().getName());
            dmm.updateRemoveLine(rawIndex);
        }
        for (DMM dmm : dmmsInCols){
            System.out.println ("col: " + dmm.getMiscData().getName());
            dmm.updateRemoveColumn(rawIndex);
        }
    }
    
    public void removeElement (MatrixElement element)
    {
        int index = this.getIndex(element);
        removeElement (index);
    }
    
    
    //============================================//
    //Sektion Clustering-Algo
    //===========================================//
    
    public DSMCluster[] singleCluster ()
    {
        DSMCluster[] initialClusters = new DSMCluster[getDimension()];
        for (int i = 0; i < initialClusters.length; ++i)
        {
            initialClusters[i] = new DSMCluster(getElement(i), "Cluster " + i);
            getElement(i).setCluster(initialClusters[i]);
        }
        this.setClusters (initialClusters);
        return initialClusters;
    }
    
    public void removeCluster ()
    {
        if (clusters != null)
        {
            for (int i = 0; i < getDimension(); ++i)
            {
                getElement(i).removeCluster();
            }
            clusters = null;
        }
    }
    
    public void removeCycles ()
    {
        for (int i = 0; i < getDimension(); ++i)
        {
            getElement(i).removeCycle();
        }
    }
    
    public double getExtraClusterCosts (double powec)
    {
        double extraClusterCost = 0;
        for (int i = 0; i < getDimension(); ++i)
        {
            for (int j = 0; j < getDimension(); ++j)
            {
                if (!getElement(i).getCluster().getID().equals(getElement(j).getCluster().getID())) //element i und j aus verschiedenen Clustern
                {
                    extraClusterCost += getEntry(i, j).getValue()*Math.pow(getDimension(), powec);
                }
            }
        }
        return extraClusterCost;
    }
    public double getIntraClusterCosts(double powec)
    {
        double intraClusterCost = 0;
        for (int i = 0; i < getDimension(); ++i)
        {
            for (int j = 0; j < getDimension(); ++j)
            {
                if (getElement(i).getCluster().getID().equals(getElement(j).getCluster().getID())) //Cluster ist gleich
                {
                    intraClusterCost += getEntry(i, j).getValue()*(Math.pow(getElement(i).getCluster().getSize(), powec));
                }
            }
        }
        return intraClusterCost;
    }
    public double getTotalCost (double powec)
    {
        return (getExtraClusterCosts(powec) + getIntraClusterCosts(powec));
    }
    /**
     * Angebot von a an b
     */
    public double getClusterBid (DSMCluster ca, DSMCluster cb, double powdep, double powbid)
    {
        double clusterBid = 0;
        for (int i = 0; i < getDimension(); ++i)
        {
            for (int j = 0; j < getDimension(); ++j)
            {
                if ((getElement(i).getCluster().getID().equals(ca.getID()) && getElement(j).getCluster().getID().equals(cb.getID())) ||
                (getElement(i).getCluster().getID().equals(cb.getID()) && getElement(j).getCluster().getID().equals(ca.getID())) ) //Nur clusterübergreifende Einträge aus den gewählten Clustern
                {
                    clusterBid += getEntry(i, j).getValue();
                }
            }
        }
        clusterBid = Math.pow (clusterBid, powdep);
        double BidDivide = Math.pow(ca.getSize(), powbid);
        return (clusterBid/BidDivide);
    }
    
    private MatrixElement[] listElementsByClusters ()
    {
        /* Zuerst mal eine Liste machen */
        MatrixElement[] list = new MatrixElement[getDimension()];
        int listplace = 0;
        for (int c = 0; c < clusters.length; c++)
        {
            if (clusters[c] != null) //Durchsuche alle Cluster, die noch nicht entfernt wurden
            {
                for (int e = 0; e < clusters[c].getElementLength(); ++e) //Nimm die Elemente eines jeden Clusters
                {
                    if (!Util.contains (list, clusters[c].getElementAt(e))) //Wenn wir dieses Element nicht schon einmal haben (sollte aber nicht vorkommen)
                    {
                        list[listplace] = clusters[c].getElementAt(e); //Füge es ein
                        listplace++;
                    }
                }
            }
        }
        return list;
    }   
    public void groupByClusters ()
    {
        MatrixElement[] list = listElementsByClusters();
        groupByList (list);
    }   
    
    public void groupByList (MatrixElement[] list)
    {
        for (int i = 0; i < list.length; ++i)
        {
            if (Conf.getConf().isTesting())
            {
                if (list[i] == null)
                {
                    System.out.println ("list[" + i + "] == null!");
                }
            }
            int curInd = Util.searchInd(elements, list[i]);
            if (Conf.getConf().isTesting())
            {
                if (curInd < 0) 
                {
                    System.out.println ("Ha! =======================");
                }
            }
            if (curInd != i)
            {
                swapElement(i, curInd);
            }
        }
    }

    //=========================================//
    //Sektion Sequencing-Algorithmus
    //========================================//
    public void orderByCycles (MatrixElement[][] cycles)
    {
        MatrixElement[] list = listElementsByCycles (cycles);
        groupByList (list);
    }
    private MatrixElement[] listElementsByCycles(MatrixElement[][] cycles)
    {
        MatrixElement[] elementCopy = new MatrixElement[getDimension()];
        for (int i = 0; i < getDimension(); ++i)
        {
            elementCopy[i] = getElement(i);
        }
        
        MatrixElement[] list = new MatrixElement[getDimension()];
        MatrixElement[] clusterList = flattenCycleList (cycles);
        for (int i = 0; i < clusterList.length; ++i)
        {
            list[i] = clusterList[i];
            for (int y = 0; y < elementCopy.length; ++y)
            {
                if (list[i].equals (elementCopy[y]))
                {
                    elementCopy[y] = null;
                }
            }
        }
        
        int position = clusterList.length;
        for (int i = 0; i < elementCopy.length; ++i)
        {
            if (elementCopy[i] != null)
            {
                list[position] = elementCopy[i];
                ++position;
            }
        }
        
        return list;
    }
    private MatrixElement[] flattenCycleList (MatrixElement[][] cycles)
    {
        int length = 0;
        for (int i = 0; i < cycles.length; ++i)
        {
            for (int y = 0; y < cycles[i].length; ++y)
            {
                ++length;
            }
        }
        MatrixElement[] list = new MatrixElement[length];
        int position = 0;
        for (int i = 0; i < cycles.length; ++i)
        {
            for (int y = 0; y < cycles[i].length; ++y)
            {
                list[position] = cycles[i][y];
                ++position;
            }
        }
        return list;
    }
    
    public void createColumnSums ()
    {
        for (int i = 0; i < getDimension(); ++i)
        {
            for (int y = 0; y < getDimension(); ++y)
            {
                getElement(i).incremColumnSum(getEntry(y, i).getValue());
            }
        }
    }


    public double[] getLine (MatrixElement element)
    {
        return getLine (getIndex (element));
    }
    
    public double[] getColumn (MatrixElement element)
    {
        int index = getIndex (element);
        return getColumn (index);
    }

    private int getIndex (MatrixElement element)
    {
        for (int i = 0; i < getDimension(); ++i)
        {
            if (element.equals(getElement(i))) return i;
        }
        return -1;
    }

    public MatrixElement[] getPatrons (MatrixElement element)
    {
        double[] line = getLine(element);
        return getElements (line);
    }
    public MatrixElement[] getClients (MatrixElement element)
    {
        double[] column = getColumn (element);
        return getElements (column);
    }
    private MatrixElement[] getElements (double[] indices)
    {
        int count = 0;
        for (int i = 0; i < indices.length; ++i)
        {
            if (indices[i] > 0) ++count;
        }
        MatrixElement[] clients = new MatrixElement[count];
        int pos = 0;
        for (int i = 0; i < indices.length; ++i)
        {
            if (indices[i] > 0)
            {
                clients[pos] = getElement(i);
                ++pos;
            }
        }
        return clients;
    }
    
    //=========================================//
    //Sektion DSM-Algorithmen
    //=========================================//
    public double whitneyIndex ()
    {
        double sumOfInteractions = 0;
        for (int i = 0; i < getDimension(); ++i)
        {
            for (int j = 0; j < getDimension(); ++j)
            {
                sumOfInteractions += getEntry(i, j).getValue();
            }
        }
        double whitneyIndex = sumOfInteractions/((double) getDimension());
        return whitneyIndex;
    }


    public double maxDeviation()
    {
        if (clusters == null || clusters.length == 0)
        {
            return Double.POSITIVE_INFINITY;
        }
        double averageClusterSize = ((double) getDimension())/((double)clusters.length);
        double maxDeviation = 0;
        for (int i = 0; i < clusters.length; ++i)
        {
            if (Math.abs (clusters[i].getSize() - averageClusterSize) > maxDeviation)
            {
                maxDeviation = Math.abs (clusters[i].getSize() - averageClusterSize);
            }
        }
        return maxDeviation;
    }
    
    public double clusterSizeDeviation ()
    {
        return maxDeviation();
    }

    public double positiveDeviation ()
    {
        if (clusters == null || clusters.length == 0)
        {
            return Double.POSITIVE_INFINITY;
        }
        double averageClusterSize = ((double) getDimension())/((double)clusters.length);

        return maxClusterSize()-averageClusterSize;
    }    
    public double negativeDeviation ()
    {
        if (clusters == null || clusters.length == 0)
        {
            return Double.POSITIVE_INFINITY;
        }
        double averageClusterSize = ((double) getDimension())/((double)clusters.length);

        return Math.abs(minClusterSize()-averageClusterSize);
    }
    
    public double maxClusterSize()
    {
        if (clusters == null || clusters.length == 0)
        {
            return Double.NEGATIVE_INFINITY;
        }
        double maxCSize = 0;
        for (DSMCluster cluster : clusters) {
            if (cluster.getSize() > maxCSize) {
                maxCSize = cluster.getSize();
            }
        }
        return maxCSize;
    }
    public double minClusterSize()
    {
        if (clusters == null || clusters.length == 0)
        {
            return Double.POSITIVE_INFINITY;
        }
        double minCSize = Double.POSITIVE_INFINITY;
        for (DSMCluster cluster : clusters) {
            if (cluster.getSize() < minCSize) {
                minCSize = cluster.getSize();
            }
        }
        return minCSize;
    }


    //@Debug???
    public double getCosts (double powec)
    {
        Clustering clustering = new Clustering (getClusteringCopy(), powec, 0, 0);
        double costs;
        try
        {
            costs = clustering.totalCosts();
        }
        catch (Exception Exc)
        {
            singleCluster();
            costs = clustering.totalCosts();
        }
        return costs;
    }

    public DSM cluster (double powec, double powdep, double powbid, int steps)
    {
        DSM clusterDSM = getClusteringCopy();
        Clustering clusterer = new Clustering(clusterDSM, powec, powdep, powbid);
        clusterDSM = clusterer.cluster (steps);
        if (Conf.getConf().isTesting()) System.out.println ("Normale Kosten:\t" + clusterDSM.getTotalCost (powec));
        return clusterDSM;
    }

    public DSM clusterOptimal (double powec, double powdep, double powbid)
    {
        DSM clusterDSM = getClusteringCopy();
        Clustering clusterer = new Clustering (clusterDSM, powec, powdep, powbid);
        clusterDSM = clusterer.clusterOptimal();
        if (Conf.getConf().isTesting()) System.out.println ("Optimale Kosten:\t" + clusterDSM.getTotalCost (powec));
        return clusterDSM;
    }

    //@Debug
    public void testCycles ()
    {
        System.out.println ("**********************");
        System.out.println ("SCycles");
        SCycle[] cycles = new Cycleutil().findSCycles(this);
        for (SCycle cycle : cycles)
        {
            System.out.println (cycle+"§§§");
        }
        System.out.println ("**********************");
    }

    //@Debug
    public DSM testCyclefree ()   { return new Sequencing(this).getCycleFreeMatrix(); }

    public DSM testSequencing ()    { return new Sequencing(getClusteringCopy()).sequence(); }


    public void initRandom(int n) {
        Person r1 = new Person("", "", "");

        for (int i = n-1; i >= 0; --i)
        {
            insertElement (0, new MatrixElement(null, "N"+i, "", r1, null));
        }
        for (int i = 0; i < n; ++i)
        {
            for (int j = 0; j < n; ++j)
            {
                MatrixEntry e = new MatrixEntry (((int)(Math.random()*10))/10.0, "", "", r1, null);
                if (i==j) e = new MatrixEntry (1, "", "", r1, null);
                setEntry (i, j, e);
            }
        }

    }


    //=========================================//
    //Sektion objektorientierter Krimskrams
    //=========================================//
    
    public String toString ()
    {
        String firstline = "   \t\t\t|";
        for (int i = 0; i < getDimension(); ++i)
        {
            firstline += getElement(i).getStringRepresentation() + "\t|";
        }

        String ret = firstline + "\n";
        for (int i = 0; i < getDimension(); ++i)
        {
            String linei = getElement(i).toString() + "\t|";
            for (int j = 0; j < getDimension(); ++j)
            {
                if (getEntry(i, j) != null)
                {
                    linei += getEntry(i, j).toString() + "\t|";
                }
                else
                {
                    linei += "nl\t|";
                }
            }
            ret += linei + "\n";
        }

        return ret;
    }


}
