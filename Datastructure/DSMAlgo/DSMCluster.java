package Datastructure.DSMAlgo;

import Datastructure.MatrixElement;

/**
 * Beschreiben Sie hier die Klasse DSMCluster.
 * 
 * @author (Ihr Name) 
 * @version (eine Versionsnummer oder ein Datum)
 */
public class DSMCluster
{
    private MatrixElement[] Elements;
    private String ID;
   
    public DSMCluster (MatrixElement[] Elements, String ID)
    {
        this.Elements = Elements;
        this.ID = ID;
    }
    public DSMCluster (MatrixElement element, String ID)
    {
        Elements = new MatrixElement[1];
        Elements[0] = element;
        this.ID = ID;
    }
    public DSMCluster (String ID)
    {
        Elements = new MatrixElement[0];
        this.ID = ID;
    }
    public DSMCluster ()
    {
    }
    
    public DSMCluster copy()
    {
        return new DSMCluster (this.ID);
    }

    public MatrixElement[] getElements()
    {
       return Elements;
    }
    public MatrixElement getElementAt (int index)
    {
       return Elements[index];
    }
    public int getElementLength ()
    {
       return Elements.length;
    }
    public String getID ()
    {
       return ID;
    }
        
    public void setElements (MatrixElement[] Elements)
    {
        this.Elements = Elements;
    }

    public void addElement (MatrixElement element)
    {
        MatrixElement[] elementTemp = new MatrixElement[Elements.length + 1];
        for (int i = 0; i < Elements.length; ++i)
        {
            elementTemp[i] = Elements[i];
        }
        elementTemp[Elements.length] = element;
        this.Elements = elementTemp;
    }

    public DSMCluster unite (DSMCluster clusterB)
    {
        MatrixElement[] elementsB = clusterB.getElements();
        for (int i = 0; i < elementsB.length; ++i)
        {
            elementsB[i].setCluster(this);
            this.addElement (elementsB[i]);
        }
        return this;
    }
    
    public int getSize ()
    {
        return Elements.length;
    }
}
