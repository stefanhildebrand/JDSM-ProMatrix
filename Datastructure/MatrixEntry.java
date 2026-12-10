package Datastructure;

/**
 * Dies ist ein Eintrag für die DSM, anpassbar an individuelle Wünsche und Bedürfnisse.
 * 
 * @author Stefan Hildebrand
 * @version v0.2
 */
public class MatrixEntry extends MatrixObject
{
    private double value;
    
    public MatrixEntry(double value, String name,
                       String description, Person responsible, String[] annotations)
    {
        super (name, description, responsible, annotations);
        this.value = value;
    }
    
    public MatrixEntry(double value)
    {
        super ("null", "null", null, null);
        this.value = value;
    }
    
    public static MatrixEntry[] convert (double[] values)
    {
        MatrixEntry[] out = new MatrixEntry[values.length];
        for (int i = 0; i < out.length; ++i)
        {
            out[i] = new MatrixEntry(values[i]);
        }
        return out;
    }
    
    public MatrixEntry copy()
    {
    	//TODO
    	//Achtung!!! Vorsicht! Tiefe Kopie nicht gewährleistet für Vervielfältigung von DSMs
    	//Änderung an einer DSM (egal ob sequenced, clustered, raw, ...) kann alle anderen beeinflussen!
    	return this;
        //return new DSMEntry (value, name, description, responsible, Util.arrayCopy(annotations));
    }
    
    public double getValue ()
    {
        return value;
    }
    
    public void setValue (double value)
    {
        this.value = value;
    }
   
    public String toString()
    {
        return "" + value;
    }
    public String getStringRepresentation ()
    {
        try{        return (/*name + " \n" +*/ ""+ value /*+ " \n" + responsible.getInitials()*/);}
        catch (NullPointerException NPE)
        {
            return "";
        }
    }
}
