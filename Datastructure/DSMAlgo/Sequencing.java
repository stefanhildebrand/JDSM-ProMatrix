package Datastructure.DSMAlgo;

import Datastructure.*;
import Datastructure.MatrixElement;
import Datastructure.MatrixEntry;
import Util.*;

import java.util.ArrayList;


/**
 * Beschreiben Sie hier die Klasse Sequencing.
 * 
 * @author (Ihr Name) 
 * @version (eine Versionsnummer oder ein Datum)
 */
public class Sequencing
{
    private DSM oldDSM;
    private DSM dsm;
    private DSM cycleFreeDSM;
    private DSM sequencedDSM;
        
    public Sequencing (DSM dsm)
    {
        dsm.removeCluster();
        this.oldDSM = dsm;
        this.dsm = dsm.getClusteringCopy();
        this.dsm.createColumnSums();
        this.cycleFreeDSM = extractCyclefreeMatrix (this.dsm, extractCycles (this.dsm));
    }
        
    /*
     * Sequencing-Algorithmus nach RWTH Aachen:
     * Schritt 1:   Identifiziere eine unabhängige Aktivität, d.h. leere Zeile oder Spalte.
     *              Leere Zeile --> weit nach oben einordnen
     *              Leere Spalte --> weit nach unten einordnen
     *              Wiederhole Schritt 1, bis keine leere Zeile/ Spalte mehr zu finden
     * Schritt 2:   Identifiziere gekoppelte Aktivitäten. Fasse diese zusammen.
     *              
     * Schritt 3:   Wiederhole 1 und 2 für den inneren Teil Block (ohne die außen neu angeordneten Aktivitäten),
     *              bis alle Aktivitäten gekoppelt oder sequenziert wurden.
     */
    
    public DSM sequence ()
    {
        sequencedDSM = sequencing();
        MatrixElement[] sequencedOrder = unpackCycle (sequencedDSM);
        this.oldDSM.groupByList(sequencedOrder);
        for (int i = 0; i < oldDSM.getDimension(); ++i)
        {
            oldDSM.getElements()[i].setCycle(sequencedOrder[i].getCycle());
        }
        this.oldDSM.setMiscData(new MatrixData(MatrixData.MatrixTypes.DSM));
        this.oldDSM.getMiscData().setAlgoType(MatrixData.algorithmTypes.sequenced);
        return this.oldDSM;
    }
    
    private MatrixElement[] unpackCycle (DSM seqDSM)
    {
        MatrixElement[] boxedElem = seqDSM.getElements();
        ArrayList<MatrixElement> unboxed = new ArrayList<MatrixElement>();
        for (int i = 0; i < boxedElem.length; ++i)
        {
            if (boxedElem[i] instanceof MatrixCycle)
            {
                /*for (int y = 0; y < ((DSMCycle) boxedElem[i]).getOriginElements().length; ++y)
                {
                    unboxed.add (((DSMCycle) boxedElem[i]).getOriginElements()[y]);
                }*/
                //NEU: auch Zykel sortieren
                unboxed.addAll (orderCycle ((MatrixCycle) boxedElem[i]));
            }
            else
            {
                unboxed.add (boxedElem[i]);
            }
        }
        return unboxed.toArray (new MatrixElement[0]);
    }
     
    /*
     * Sortiere auch Zykel nach Interface-Drivers und Anzahl beeinflusster Elemente
     * (zuerst die Driver, dann nach Zahl)
     */
    private ArrayList<MatrixElement> orderCycle (MatrixCycle cycle)
    {
        MatrixElement[] unboxed = cycle.getOriginElements();
        ArrayList<MatrixElement> drivers = new ArrayList <MatrixElement>();
        ArrayList<MatrixElement> nondrivers = new ArrayList <MatrixElement>();
        
        for (int i = 0; i < unboxed.length; ++i)
        {
            if (unboxed[i].getInterfaceDriver())
            {
                drivers.add(unboxed[i]);
            }
            else
            {
                nondrivers.add(unboxed[i]);
            }
        }
        
        ArrayList<MatrixElement> orderedDrivers = orderListByColSum (drivers);
        ArrayList<MatrixElement> orderedNonDrivers = orderListByColSum (nondrivers);
        
        ArrayList <MatrixElement> orderedCycleElems = new ArrayList<MatrixElement>();
        orderedCycleElems.addAll(orderedDrivers);
        orderedCycleElems.addAll(orderedNonDrivers);
        
        return orderedCycleElems;//.toArray(new DSMElement[0]);
    }
    
    /*
     * Sortiert eine Liste von DSMElements nach der Spaltensumme, d.h. der Anzahl anderer beeinflusster Elemente
     */  
    private ArrayList<MatrixElement> orderListByColSum (ArrayList<MatrixElement> elementList)
    {
        ArrayList<MatrixElement> ordered = new ArrayList<MatrixElement>();
        
        while (elementList.size() > 0)
        {
            int highestColSumInd = highestColSumInd (elementList);
            ordered.add(elementList.get(highestColSumInd));
            elementList.remove(highestColSumInd);
        }
        
        return ordered;
    }
    
    /*
     * Sucht aus einer Liste von Elementen das heraus,
     * das die höchste Spaltensumme (Anzahl beeinflusster Elemente) hat
     */
    private int highestColSumInd (ArrayList<MatrixElement> elList)
    {
        double highestSum = -1;
        int highestSumInd = -1;
        
        for (int i = 0; i < elList.size(); ++i)
        {
            if (elList.get(i).getColumnSum() > highestSum)
            {
                highestSum = elList.get(i).getColumnSum();
                highestSumInd = i;
            }
        }
        
        return highestSumInd;
    }
    
    /*
     * Hauptschleife für eigentliches Sequencing
     * Legt Reihenfolge der Elemente in der cycleFreeMatrix fest
     * - im Gegensatz zu Literatur: gehe nicht von außen nach innen vor,
     *   sondern nur von oben nach unten
     * - Suche jeweils eine Zeile, die nur von bereits festgelegten, vorher einsortierten Elementen abhängt,
     *   d.h. ab der Spalte, die der aktuellen Zeile entspricht, nach rechts nur leer ist (bis auf die 1.0-Beziehung zu sich selbst)
     *   --> emptyLineIndex (i)
     * - Suche unter den Zeilen, die passen würden, diejenige raus, die am meisten PA-Drived bzw. am meisten Elemente beeinflusst
     */
    private DSM sequencing ()
    {
        for (int i = 0; i < cycleFreeDSM.getDimension()-1; ++i)
        {
            cycleFreeDSM.swapElement(i, fullestColumnIndex(emptyLineIndex(i)));//get(0).intValue());
        }
        return cycleFreeDSM;
    }
    
    /*
     * Sucht die jeweils einzusortierende Zeile für das Sequencing heraus
     * - Ab Startindex werden alle noch nicht einsortierten Zeilen abgefragt
     *   - Ab Startindex dürfen keine Beziehungen mehr enthalten sein (außer der zu sich selbst)
     *     alles andere wären Abhängigkeiten von späteren Elementen
     * 
     * Gibt ggf. mehrere passende Zeilen aus
     */
    private ArrayList<Integer> emptyLineIndex (int startIndex)
    {
        ArrayList <Integer> emptyLines = new ArrayList <Integer>();
        
        for (int i = startIndex; i < cycleFreeDSM.getDimension(); ++i)
        {
            double[] line = cycleFreeDSM.getLine(i);
            double count = 0;
            for (int y = startIndex; y < line.length; ++y)
            {
                count += Math.abs (line[y]);
            }
            if (count <= 1)
            {
                //return i;
                emptyLines.add (new Integer (i));
            }
        }
        return emptyLines;//fullestColumnIndex (emptyLines);
    }
    
    /*
     * Sucht aus den möglichen Zeilen diejenige raus, die am besten ist
     * -> berücksichtigt PA-Driver
     * -> und die Anzahl beeinflusster Elemente
     */
    private int fullestColumnIndex (ArrayList <Integer> indices)
    {
        if (Conf.getConf().isTesting())
        {
            System.out.println ("cycleFreeMatrix: ");
            System.out.println (cycleFreeDSM);
        }
        
        ArrayList <Integer> bestOptions = new ArrayList<Integer>();

        //NEU: Sammle alle Elemente mit PA-Driver (falls existiert)
        //und bewerte dann erst die Spaltensummen
        
        //Sammle PA-Driver:
        for (int i = 0; i < indices.size(); ++i)
        {
            if (cycleFreeDSM.getElements()[indices.get(i)].getInterfaceDriver())
            {
                bestOptions.add (indices.get(i));
            }
        }
        
        //Falls keine PA-Driver vorhanden: Füge die anderen Elemente hinzu
        if (bestOptions.size() < 1)
        {
            for (int i = 0; i < indices.size(); ++i)
            {
                bestOptions.add (indices.get(i));
            }
        }
        
        //Suche nun das Element heraus, das die höchste Spaltensumme aufweist:
        
        //Berechne Anzahl beeinflusster Elemente
        //UND
        //Errechne maximale Anzahl beeinflusster Elemente
        //und den Index dieser Zeile im cols-Array
        
        Integer[] cols = bestOptions.toArray(new Integer[0]);
        double[] colValCount = new double[cols.length];
        double maxColValCount = Double.NEGATIVE_INFINITY;
        int maxColValInd = -1;
        
        for (int i = 0; i < colValCount.length; ++i)
        {
            colValCount[i] += cycleFreeDSM.getElements()[cols[i].intValue()].getColumnSum();
            if (colValCount[i] > maxColValCount)
            {
                maxColValCount = colValCount[i];
                maxColValInd = i;
                /*if (maxColValInd < 0)
                {
                    System.err.println ("Schleife betreten");
                    System.err.println ("maxColValInd = " + maxColValInd);
                    System.err.println ("maxColValCount" + maxColValCount);
                    System.err.println ("i" + i);
                }*/
            }
        }
        
        return cols[maxColValInd].intValue();
    }
    
    private DSM extractCyclefreeMatrix (DSM DSM, MatrixElement[][] cycles)
    {
        DSM cycleFreeDSM = DSM;//.getClusteringCopy();
        DSM.orderByCycles(cycles);
        MatrixCycle[] matrixCycles = new MatrixCycle[cycles.length]; //Liste der zusammengefassten Zykel-Elemente
        int cycleElementCount = 0; //Wie viele einzelne Elemente sind in den Zyklen enthalten?
        for (int i = 0; i < cycles.length; ++i) //Erzeuge die zusammengefassten Zykel-Elemente
        {
            double[][] cycleLine = new double[cycles[i].length][DSM.getDimension()];
            double[][] cycleColumn = new double[cycles[i].length][DSM.getDimension()];
            MatrixElement[][] originPatrons = new MatrixElement[cycles[i].length][0];
            MatrixElement[][] originClients = new MatrixElement[cycles[i].length][0];
            boolean driver = false;
            for (int y = 0; y < cycles[i].length; ++y)
            {
                cycleLine[y] = cycleFreeDSM.getLine (cycles[i][y]);
                cycleColumn[y] = cycleFreeDSM.getColumn(cycles[i][y]);
                originPatrons[y] = cycleFreeDSM.getPatrons(cycles[i][y]);
                originClients[y] = cycleFreeDSM.getClients(cycles[i][y]);
                if (cycles[i][y].getInterfaceDriver()) driver = true;
            }
            matrixCycles[i] = new MatrixCycle(cycles[i], cycleLine, cycleColumn, originPatrons, originClients);
            matrixCycles[i].setInterfaceDriver(driver);
            cycleElementCount += cycles[i].length; //Zähle dabei die enthaltenen Elemente
            cycleFreeDSM.insertElement(matrixCycles[i], MatrixEntry.convert(matrixCycles[i].getLine()), MatrixEntry.convert(matrixCycles[i].getColumn()));
        }
        
        if (Conf.getConf().isTesting())
        {
            System.out.println ("Ausgangs-Matrix:    " + DSM.getDimension() + " Elemente");
            System.out.println ("Ermittelte Zykel:   " + cycles.length);
            System.out.println ("Elemente in Zykeln: " + cycleElementCount);
            System.out.println ("Hilfsmatrix:        " + cycleFreeDSM.getDimension() + " Elemente");
            System.out.println ("\n\n" + DSM.toString());
            System.out.println ("\n\n--------------------------------------------\n\n" + cycleFreeDSM.toString());
        }
        
        for (int i = 0; i < cycles.length; ++i)
        {
            for (int y = 0; y < cycles[i].length; ++y)
            {
                cycleFreeDSM.removeElement (cycles[i][y]);
            }
        }
        
        if (Conf.getConf().isTesting())
        {
            System.out.println ("Ausgangs-Matrix:    " + DSM.getDimension() + " Elemente");
            System.out.println ("Ermittelte Zykel:   " + cycles.length);
            System.out.println ("Elemente in Zykeln: " + cycleElementCount);
            System.out.println ("Hilfsmatrix:        " + cycleFreeDSM.getDimension() + " Elemente");
            System.out.println ("\n\n" + DSM.toString());
            System.out.println ("\n\n--------------------------------------------\n\n" + cycleFreeDSM.toString());
        }
        return cycleFreeDSM;
    }
    
    
    /**
     * Erzeugt eine Übersicht über die zyklisch verbundenen DSMElements.
     * Baut dazu aus den int-basierten, sortierungsabhängigen SCycles Listen zusammengehöriger DSMElements 
     * @param DSM Die Matrix, deren Zykel verarbeitet werden sollen.
     * @return Ein Array von Arrays zyklisch verbundener DSMElements - DSMElement[i][n] ^= i Zykel mit n Mitgliedern
     */
    private MatrixElement[][] extractCycles (DSM DSM)
    {
        SCycle[] scycles = new Cycleutil().findSCycles(DSM);
        MatrixElement[][] cycles = new MatrixElement[scycles.length][0];
        for (int i = 0; i < scycles.length; ++i)
        {
            MatrixElement[] cycle = new MatrixElement[scycles[i].getMembers().length];
            for (int y = 0; y < cycle.length; ++y)
            {
                cycle[y] = DSM.getElements()[scycles[i].getMembers()[y]];
            }
            cycles[i] = cycle;
        }
        return cycles;
    }
    
    public DSM getCycleFreeMatrix ()
    {
        return cycleFreeDSM;
    }
}
