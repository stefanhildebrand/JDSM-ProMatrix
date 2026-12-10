package Datastructure;
import Datastructure.DSMAlgo.DSMCluster;
import Datastructure.DSMAlgo.MatrixCycle;
import Util.*;


/**
 * Beschreiben Sie hier die Klasse DSMName.
 * 
 * @author (Ihr Name) 
 * @version (eine Versionsnummer oder ein Datum)
 */
public class MatrixElement extends MatrixObject
{
    private DSMCluster cluster;
    private MatrixCycle cycle;
    
    private boolean interfaceDriver = false;
    
    private double columnSum = 0;
    
    public MatrixElement(DSMCluster cluster, String name, String description, Person responsible, String[] annotations)
    {
        super (name, description, responsible, annotations);
        this.cluster = cluster;        
    }
    public MatrixElement(DSMCluster cluster, String name, String description, boolean interfaceDriver, Person responsible, String[] annotations)
    {
        this (cluster, name, description, responsible, annotations);
        this.interfaceDriver = interfaceDriver;
    }
    public MatrixElement()
    {        
    }
    public MatrixElement(String name)
    {
        this.name = name;
    }

    
    public MatrixElement copy ()
    {
        return new MatrixElement(cluster, name, description, interfaceDriver, responsible, Util.arrayCopy(annotations));
    }
   
    public DSMCluster getCluster ()
    {
        return cluster;
    }
    public MatrixCycle getCycle()
    {
        return cycle;
    }
   
    public void setCluster (DSMCluster cluster)
    {
        this.cluster = cluster;
    }
    public void setCycle (MatrixCycle cycle)
    {
        this.cycle = cycle;
    }
    public void removeCluster ()
    {
        this.cluster = null;
    }
    public void removeCycle ()
    {
        this.cycle = null;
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
        return columnSum;
    }
    public void setColumnSum (double columnSum)
    {
        this.columnSum = columnSum;
    }
    public void incremColumnSum(double amount)
    {
        columnSum += amount;
    }
        
    public String toString()
    {
        if (cluster != null) 
        {
            return name + "; Cluster: " + cluster.getID();
        }
        if (cycle != null)
        {
            return name + "; in Zykel";
        }
        return name; //+ "; Cluster=null";
    }
    public String getStringRepresentation ()
    {
        String rep = name;
        if (cluster != null) rep += "  \n" + cluster.getID();
        if (cycle != null) rep += " \n" + "in Zykel";
        //if (responsible != null) rep += responsible.getInitials();
        return rep;
    }
}
