package Datastructure;


/**
 * Beschreiben Sie hier die Klasse MatrixData.
 * 
 * @author Stefan Hildebrand 
 * @version seit 0.4.7.1
 */
public class MatrixData
{
    private MatrixTypes type;
    
    private String elementType;
    
    private algorithmTypes algoType;
    
    private String name;
    
    private Person responsible;
    
    private double powec, powbid, powdep;
    
    public enum MatrixTypes
    {
        DSM, DMM;
    }
    public enum algorithmTypes
    {
        raw, clustered, sequenced, banded, partitioned, sorted;
    }
    
    public MatrixData (MatrixTypes type)
    {
        this.type = type;
        elementType = "";
        algoType = algorithmTypes.raw;
        name = "";
    }
    
    public void setType (MatrixTypes type)
    {
        this.type = type;
    }
    public void setElementType (String elementType)
    {
        this.elementType = elementType;
    }
    public void setAlgoType (algorithmTypes algoType)
    {
        this.algoType = algoType;
    }
    public void setName (String name)
    {
        this.name = name;
    }
    public void setResponsible (Person responsible)
    {
        this.responsible = responsible;
    }
    
    public MatrixTypes getType ()
    {
        return type;
    }
    public String getElementType()
    {
        return elementType;
    }
    public algorithmTypes getAlgoType ()
    {
        return algoType;
    }
    public String getName ()
    {
        return name;
    }
    public Person getResponsible ()
    {
        return responsible;
    }
    
    
    public double getPowec ()
    {
        return powec;
    }
    public double getPowbid ()
    {
        return powbid;
    }
    public double getPowdep()
    {
        return powdep;
    }
    
    public void setClusterParams (double powec, double powbid, double powdep)
    {
        this.powec = powec;
        this.powbid = powbid;
        this.powdep = powdep;
    }
}
