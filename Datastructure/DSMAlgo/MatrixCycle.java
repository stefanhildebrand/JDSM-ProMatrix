package Datastructure.DSMAlgo;

import Datastructure.MatrixElement;
import Datastructure.Person;
import Util.*;
/**
 * Zusammenfassung mehrerer DSMElemente, die zu einem Zykel gehören
 * 
 * @author Stefan Hildebrand
 * @version seit 0.4.2
 */
public class MatrixCycle extends MatrixElement
{
    //Daten für Unboxing
    private MatrixElement[] originElements;
    private MatrixElement[][] originPatrons;
    private MatrixElement[][] originClients;
    
    private double[][] originLines;
    private double[][] originColumns;
    
    // Daten für Verhalten in Matrix
    private double[] cycleLine;
    private double[] cycleColumn;
    
    private boolean interfaceDriver = false;
    
    public MatrixCycle(MatrixElement[] elements, double[][] originLines, double[][] originColumns, MatrixElement[][] originPatrons, MatrixElement[][] originClients)
    {
        originElements = elements;
        for (MatrixElement dsmElem : elements)
        {
            if (dsmElem.getInterfaceDriver())
            {
                this.interfaceDriver = true;
            }
            dsmElem.setCycle(this);
        }
        this.originLines = originLines;
        this.originColumns = originColumns;
        
        this.originPatrons = originPatrons;
        this.originClients = originClients;
        
        initialiseCycleEntries (originLines, originColumns);
    }

    public double[] getLine ()
    {
        return cycleLine;
    }
    public double[] getColumn()
    {
        return cycleColumn;
    }
    
    public boolean getInterfaceDriver ()
    {
        return interfaceDriver;
    }
    public void setInterfaceDriver(boolean iDriver)
    {
        interfaceDriver = iDriver;
    }
    
    public double getColumnSum ()
    {
        double maxColumnSum = Double.MIN_VALUE;
        for (int i = 0; i < originElements.length; ++i)
        {
            if (originElements[i].getColumnSum() > maxColumnSum)
            {
                maxColumnSum = originElements[i].getColumnSum();
            }
        }
        
        return maxColumnSum;//-originElements.length;
    }

    private void initialiseCycleEntries (double[][] originLines, double[][] originColumns)
    {
        cycleLine = new double [originLines[0].length];
        cycleColumn = new double [originColumns[0].length];
        for (int y = 0; y < originLines[0].length; ++y)
        {
            double lineEntry = 0;
            double columnEntry = 0;
            for (int i = 0; i < originLines.length; ++i)
            {
                lineEntry += originLines[i][y];
                columnEntry += originColumns[i][y];
            }
            cycleLine[y] = Math.min(lineEntry, Double.parseDouble(Conf.getConf().getEntry ("maxRel")));
            cycleColumn[y] = Math.min (columnEntry, Double.parseDouble(Conf.getConf().getEntry ("maxRel")));
        }
    }
    
    public MatrixElement copy ()
    {
        MatrixElement[] copyOrigins = new MatrixElement[originElements.length];
        for (int i = 0; i < originElements.length; ++i)
        {
            copyOrigins[i] = originElements[i];
        }
        double[][] copyLines = new double[originLines.length][originLines[0].length];
        double[][] copyColumns = new double[originColumns.length][originColumns[0].length];
        for (int i = 0; i < copyLines.length; ++i)
        {
            for (int y = 0; y < copyLines[i].length; ++y)
            {
                copyLines[i][y] = originLines[i][y];
                copyColumns[i][y] = originColumns[i][y];
            }
        }
        MatrixElement[][] copyPatrons = new MatrixElement[originPatrons.length][0];
        for (int i = 0; i < copyPatrons.length; ++i)
        {
            copyPatrons[i] = new MatrixElement[originPatrons[i].length];
            for (int y = 0; y < copyPatrons[i].length; ++y)
            {
                copyPatrons[i][y] = originPatrons[i][y];
            }
        }
        MatrixElement[][] copyClients = new MatrixElement[originClients.length][0];
        for (int i = 0; i < copyClients.length; ++i)
        {
            copyClients[i] = new MatrixElement[originClients[i].length];
            for (int y = 0; y < copyClients[i].length; ++y)
            {
                copyClients[i][y] = originClients[i][y];
            }
        }
        
        return new MatrixCycle(originElements, copyLines, copyColumns, copyPatrons, copyClients);
    }
    
    public DSMCluster getCluster ()
    {
        return null;
    }
    public void setCluster (DSMCluster cluster)
    {
    }
    
    public String toString ()
    {
        String out = "Zykel: ";
        for (int i = 0; i < originElements.length; ++i)
        {
            out += originElements[i].getStringRepresentation() + "; ";
        }
        return out;
    }
    public String getStringRepresentation ()
    {
        return toString();
    }
    
    public MatrixElement[] getOriginElements ()
    {
        return originElements;
    }


    public String getName ()
    {
        return null;
    }
    public String getDescription ()
    {
        return null;
    }
    public Person getResponsible ()
    {
        return null;
    }
    public String[] getAnnotations ()
    {
        return null;
    }
    public String getAnnotationAt (int index) throws ArrayIndexOutOfBoundsException
    {
        return "null";
    }
    public int getAnnotationsCount ()
    {
        return 0;
    }
    

    public void setName (String name)
    {
    }
    public void setDescription (String description)
    {
    }
    public void setResponsible (Person responsible)
    {
    }
    public void setAnnotations (String[] annotations)
    {
    }
    public void setAnnotationsAt (String annotation, int index) throws ArrayIndexOutOfBoundsException
    {
    }
}
