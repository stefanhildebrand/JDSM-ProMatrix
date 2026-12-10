package Datastructure;

/**
 * Abstrakte Klasse CommonMatrix - beschreiben Sie hier die Klasse
 * 
 * @author Stefan Hildebrand
 * @version seit 0.4.7.1
 */
public abstract class Matrix
{
    protected MatrixData miscData;
    /**Daten im double-Feld: Werte von 0-1 direkt eingetragen,
    * Vermeidung numerischer Fehler, keine Abstraktion (0-100 o.ä.)
    */
    protected MatrixEntry[][] table;

    public String getName()
    {
        return miscData.getName();
    }
    public void setName (String name)
    {
        miscData.setName(name);
    }
    public void setResponsible (Person responsible)
    {
        miscData.setResponsible(responsible);
    }
    public Person getResponsible ()
    {
        return miscData.getResponsible();
    }
    
    public MatrixData getMiscData ()
    {
        return miscData;
    }
    public void setMiscData (MatrixData miscData)
    {
        this.miscData = miscData;
    }

    //======================================//
    //Sektion Getters
    //======================================//
    /*public MatrixEntry[][] getTable ()
    {
        return table;
    }*/

    public abstract int getLineCount();
    public abstract int getColumnCount();
    public abstract MatrixEntry getEntry (int line, int column); //   { return table[line][column];    }

    public double[] getLine (int index)
    {
        double[] out = new double[getColumnCount()];
        for (int i = 0; i < out.length; ++i)
        {
            out[i] = getEntry(index, i).getValue();
        }
        return out;
    }

    public double[] getColumn (int index)
    {
        double[] out = new double[getLineCount()];
        for (int i = 0; i < out.length; ++i)
        {
            out[i] = getEntry(i, index). getValue();
        }
        return out;
    }



    public abstract MatrixElement getElementInLine(int elemIndex) ;
    public abstract MatrixElement getElementInColumn(int elemIndex) ;
}
