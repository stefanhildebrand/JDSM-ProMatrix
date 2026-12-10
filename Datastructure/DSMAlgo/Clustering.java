package Datastructure.DSMAlgo;

import Datastructure.DSM;
import Datastructure.MatrixElement;
import Datastructure.MatrixData;
import Util.*;

import java.util.*;

/**import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
/**
 * Diese Klasse enthält die benötigten Methoden, um eine gegebene DSM zu clustern.
 * 
 * @author Stefan Hildebrand 
 * @version v0.3
 */
public class Clustering
{
    private DSM DSM;
    private DSMCluster[] cluster;
    private MatrixElement[] elements;
    
    private double powec, powdep, powbid;
    

    
    public Clustering (DSM DSM, double powec, double powdep, double powbid)
    {
        this.DSM = DSM;
        this.DSM.removeCycles();
        cluster = new DSMCluster [DSM.getDimension()];
        elements = DSM.getElements();
        
        this.powec = powec;
        this.powdep = powdep;
        this.powbid = powbid;
    }
    /*
     * Clustering nach RWTH Aachen (Idicula, Fernandez, Thebeau)
     * 
     * Schritt 1: Erfasse alle Daten in DSM. Jedes Element bildet seinen eigenen Cluster.
     * 
     * Schritt 2: Berechne die Kosten für jeden Cluster und die kumulierten Gesamtkosten für die DSM
     * 
     * Schritt 3: Wähle zufällig einen Cluster aus.
     * Schritt 4: Berechne die Angebote der übrigen Cluster.
     * ========================================================================================
     * Schritt 5: Berechne die Gesamtkosten der DSM, wenn der ausgewählte Cluster 
     *            mit dem höchstbietenden Cluster zusammengelegt wird.
     * Schritt 6: Lege beide Cluster tatsächlich zusammen, falls die Gesamtkosten dann sinken
     * 
     * Schritt 7: Wiederhole Schritt 3-6 für eine vorher bestimmte Anzahl Durchläufe oder bis
     *            über einen bestimmten Zeitraum keine Verbesserungen erzielt werden können.
     */
    
    public DSM cluster (int steps)
    {
        cluster = DSM.singleCluster ();
        for (int i = 0; i < steps; ++i)
        {
            if (Conf.getConf().isTesting()) System.out.println ("steps = " + i);
            int clusterToUnite = (int) (cluster.length*Math.random());
            double[] bids = bidsFor (clusterToUnite);
            int highestBidInd = highestBidIndex (bids);
            if (clusterToUnite != highestBidInd)
            {
                uniteClusters (clusterToUnite, highestBidInd);
            }
        }
        DSM.setMiscData(new MatrixData(MatrixData.MatrixTypes.DSM));
        DSM.getMiscData().setAlgoType(MatrixData.algorithmTypes.clustered);
        DSM.getMiscData().setClusterParams(powec, powdep, powbid);
        return DSM;
    }
    
    /*
     * Erweitertes Clustering nach Stefan
     * Solange, wie eine Verbesserung erreicht wird (das sollten maximal n mal sein)
     *      Suche optimale Vereinigung:
     *          For all existing clusters
     *              For all other clusters
     *                  Suche höchstes Angebot
     *              Ermittle Kosten der vereinigten DSM
     *          Führe beste Vereinigung durch, falls besser als Ist-Zustand
     */
    public DSM clusterOptimal ()
    {
        cluster = DSM.singleCluster();
        double currentCosts;
        while (true)
        {
            currentCosts = totalCosts();
            double bestCosts = Double.MAX_VALUE;
            int bestI = -1;
            int bestHighestBidInd = -1;
            for (int i = 0; i < cluster.length; ++i)
            {
                double[] bids = bidsFor (i);
                int highestBidInd = highestBidIndex (bids);
                DSM possibleUniteDSM = shouldUniteClusters (i, highestBidInd);
                double uniteCosts = Double.MAX_VALUE;
                if (possibleUniteDSM != null && (uniteCosts = possibleUniteDSM.getTotalCost (powec)) < bestCosts)
                {
                    bestI = i;
                    bestHighestBidInd = highestBidInd;
                    bestCosts = uniteCosts;
                }
            }
            if (bestCosts < currentCosts)
            {
                uniteClusters (bestI, bestHighestBidInd);
            }
            else
            {
                DSM.setMiscData(new MatrixData (MatrixData.MatrixTypes.DSM));
                DSM.getMiscData().setAlgoType(MatrixData.algorithmTypes.clustered);
                DSM.getMiscData().setClusterParams(powec, powbid, powdep);
                return DSM;
            }
            //Abbruchbedingung
        }
    }
    
    public double totalCosts ()
    {
        return DSM.getTotalCost(powec);
    }
    
    private double[] bidsFor (int index)
    {
        double[] bids = new double[cluster.length];
        for (int i = 0; i < cluster.length; ++i)
        {
            if (i != index)
            {
                bids[i] = DSM.getClusterBid(cluster[i], cluster[index], powdep, powbid);
            }
        }
        bids[index] = Double.MIN_VALUE;
        return bids;
    }

    
    /**
     * Bevorzugt kleinere Cluster, falls Optimum nicht verletzt
     */
    private int highestBidIndex (double[] bids)
    {
        double max = bids[0];
        ArrayList <Integer> maxIndices = new ArrayList <Integer>();
        for (int i = 1; i < bids.length; ++i)
        {
            if (bids[i] > max)
            {
                max = bids[i];
            }
        }
        for (int i = 0; i < bids.length; ++i)
        {
            if (bids[i] >= max)
            {
                maxIndices.add (new Integer (i));
            }
        }
        int leastClusterSize = Integer.MAX_VALUE;
        Integer bestIndex = -1;
        Integer[] MaxIndexes = maxIndices.toArray(new Integer[0]);
        for (int i = 0; i < MaxIndexes.length; ++i)
        {
            if (DSM.getClusters()[MaxIndexes[i]].getSize() < leastClusterSize)
            {
                bestIndex = MaxIndexes[i];
                leastClusterSize = DSM.getClusters()[MaxIndexes[i]].getSize();
            }
        }
        return bestIndex;
    }
    
    private DSM shouldUniteClusters (int indA, int indB)
    {
        if (indA == indB)
            return null;
            
        DSM uniteDSM = DSM.getClusteringCopy();
        DSMCluster[] copyClusters = uniteDSM.getClusters();
        DSMCluster[] uniteCluster = new DSMCluster[copyClusters.length -1];
        
        int lowInd = Math.min(indA, indB);
        int upInd = Math.max(indA, indB);
        
        for (int i = 0; i < upInd; ++i)
        {
            try
            {
                uniteCluster[i] = copyClusters[i];
            }
            catch (Exception Exc)
            {
                if (Conf.getConf().isTesting())
                {
                    System.err.println ("upInd = " + upInd + "\t" + "i = " + i + "\t" + "uniteCluster.length = " + uniteCluster.length);
                    Exc.printStackTrace();
                }
            }
        }
        
        for (int i = upInd; i < copyClusters.length-1; ++i)
        {
            uniteCluster[i] = copyClusters[i+1];
        }
        
        
        //@Debug
        if (Conf.getConf().isTesting())
        {
            int uniteClusterlength = uniteCluster.length;
            int copyClusterslength = copyClusters.length;
        
            assert (copyClusterslength >= this.cluster.length); 
            System.out.println ("indA = " + indA);
            System.out.println ("indB = " + indB);
            System.out.println ("copyClusters.length: " + copyClusters.length);
        }
        
        uniteCluster[lowInd] = copyClusters[indA].unite(copyClusters[indB]);
        copyClusters[upInd] = null;
        uniteDSM.setClusters(uniteCluster);
        
        //Vertauschen hier nötig?
        uniteDSM.groupByClusters();
        if (uniteDSM.getTotalCost(powec) < DSM.getTotalCost(powec))
        {
            return uniteDSM;
        }
        return null;
    }
    
    /**
     * Prüft, ob Vereinigung sinnvoll; wenn ja wird diese beibehalten, sonst bleibt die alte Matrix erhalten
     */
    private void uniteClusters (int indA, int indB)
    {
        DSM uniteDSM = DSM.getClusteringCopy();
        DSMCluster[] copyClusters = uniteDSM.getClusters();
        DSMCluster[] uniteCluster = new DSMCluster[copyClusters.length -1];
        
        int lowInd = Math.min(indA, indB);
        int upInd = Math.max(indA, indB);
        
        for (int i = 0; i < upInd; ++i)
        {
            try
            {
                uniteCluster[i] = copyClusters[i];
            }
            catch (Exception Exc)
            {
                if (Conf.getConf().isTesting())
                {
                    System.err.println ("upInd = " + upInd + "\t" + "i = " + i + "\t" + "uniteCluster.length = " + uniteCluster.length);
                    Exc.printStackTrace();
                }
            }
        }
        
        for (int i = upInd; i < copyClusters.length-1; ++i)
        {
            uniteCluster[i] = copyClusters[i+1];
        }
        
        
        //@Debug
        if (Conf.getConf().isTesting())
        {
            int uniteClusterlength = uniteCluster.length;
            int copyClusterslength = copyClusters.length;
        
            assert (copyClusterslength >= this.cluster.length); 
            System.out.println ("indA = " + indA);
            System.out.println ("indB = " + indB);
            System.out.println ("copyClusters.length: " + copyClusters.length);
        }
        
        uniteCluster[lowInd] = copyClusters[indA].unite(copyClusters[indB]);
        copyClusters[upInd] = null;
        uniteDSM.setClusters(uniteCluster);
        
        //Vertauschen hier nötig?
        uniteDSM.groupByClusters();
        if (uniteDSM.getTotalCost(powec) < DSM.getTotalCost(powec))
        {
            this.DSM = uniteDSM;
            this.cluster = uniteCluster;
            this.elements = uniteDSM.getElements();
            //@Debug
            if (Conf.getConf().isTesting())
            {
                System.out.println ("Swapped ;-)");
                System.out.println ("===========================================================");
                System.out.println (DSM);
                System.out.println ("===========================================================");
            }
        }
    }
}
