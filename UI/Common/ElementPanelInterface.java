package UI.Common;

import Datastructure.*;


/**
 * Beschreiben Sie hier die Klasse EditPanel.
 *
 * @author (Ihr Name)
 * @version (eine Versionsnummer oder ein Datum)
 */
public abstract class ElementPanelInterface extends ObjectPanel
{
    public ElementPanelInterface (GUIInterface gui, Matrix matrix, int row, int col, MatrixObject object)
    {
        super (gui, matrix, row, col, object);
    }
    
    public abstract void update ();
    public abstract void edit();
}