package UI.Common;

import Datastructure.*;

/**
 * Beschreiben Sie hier die Klasse CoreInterface.
 * 
 * @author (Ihr Name) 
 * @version (eine Versionsnummer oder ein Datum)
 */
public interface CoreInterface
{
    public MatrixObject getEntry (int row, int col);
    
    //public DSMElement getElement (int row);
    
    public MatrixElement getElementInColumn (int col);
    public MatrixElement getElementInLine (int line);
}
