package Datastructure.DSMAlgo;


/**
 * Datenstruktur, die einen Sequencingzykel repräsentiert.
 * 
 * @author Stefan Hildebrand
 * @version seit 0.4.0
 */
public class SCycle
{
    private int[] knots;
    
    public SCycle (int[] knots)
    {
        this.knots = knots;
    }
    
    /**
     * Gibt die zum Zykel gehörigen Knoten zurück
     */
    public int[] getMembers ()
    {
        return knots;
    }
     
    /**
     * Fügt mehrere Knoten zum Zykel hinzu
     */
    public void addKnots (int[] knot)
    {
        for (int i = 0; i < knot.length; ++i)
        {
            addKnot (knot[i]);
        }
    }
    
    /**
     * Fügt einen Knoten zum Zykel hinzu, falls noch nicht vorhanden
     */
    public void addKnot (int knot)
    {
        if (!contains (knot))
        {
            bufferKnots();
            knots[knots.length-1] = knot;
        }
    }
    
    /*
     * Vergrößert das Knoten-Array 
     */
    private void bufferKnots ()
    {
        int[] temp = new int[knots.length+1];
        for (int i = 0; i < knots.length; ++i)
        {
            temp[i] = knots[i];
        }
        knots = temp;
    }
    
    /**
     * Enthält der Zykel den angefragten Knoten?
     */
    public boolean contains (int knot)
    {
        for (int i = 0; i < knots.length; ++i)
        {
            if (knots[i] == knot) return true;
        }
        return false;
    }
    
    /**
     * Gibt einen NEUEN SCycle zurück, der die Knoten von diesem SCycle und partner enthält.
     */
    public SCycle unite (SCycle partner)
    {
        SCycle out = new SCycle (this.knots);
        out.addKnots (partner.getMembers());
        return out;
    }
    
    /**
     * Enthalten dieser SCycle und partner mindestens einen gemeinsamen Knoten? 
     */
    public boolean belongsTo (SCycle partner)
    {
        for (int knot : this.knots)
        {
            if (partner.contains (knot))
            {
                return true;
            }
        }
        return false;
    }
    
    public String toString ()
    {
        StringBuffer out = new StringBuffer();
        for (int knot : knots)
        {
            out.append("" + knot + ";");
        }
        return out.toString();        
    }
}
