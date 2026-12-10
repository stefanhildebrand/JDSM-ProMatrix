package Datastructure;

import Util.*;
/**
 * Beschreiben Sie hier die Klasse DMM.
 * 
 * @author Stefan Hildebrand 
 * @version seit 0.4.7
 */
public class DMM extends Matrix
{
    private static final double defRel = Double.parseDouble(Conf.getConf().getEntry ("defRel"));

    protected DSM dsmInCols;
    protected DSM dsmInLines;

    /**
     * Es fehlen Prüfungen, ob Tabelle und Elementenliste (zumindest in der Länge) konsistent sind!!!
     */
    public DMM (DSM dsmInCols, DSM dsmInLines) //MatrixElement[] elementsInCols, MatrixElement[] elementsInLines)
    {
        if (dsmInCols == null || dsmInLines == null){
            table = new MatrixEntry[0][0];
        } else {
            this.dsmInCols = dsmInCols;
            this.dsmInLines = dsmInLines;
            table = new MatrixEntry[dsmInLines.getDimension()][dsmInCols.getDimension()];
            initialiseMiscData ();
        }
    }

    public DMM (MatrixEntry[][] table, DSM dsmInCols, DSM dsmInLines)
    {
        this(dsmInCols, dsmInLines);
        this.table = table;
    }

    private void initialiseMiscData ()
    {
        miscData = new MatrixData (MatrixData.MatrixTypes.DMM);
        miscData.setAlgoType (MatrixData.algorithmTypes.raw);
        miscData.setName(dsmInCols.getName() + " -- " + dsmInLines.getName());
    }


    public MatrixEntry getEntry (int line, int column)  {
        return table[dsmInLines.getElementIndices()[line]][dsmInCols.getElementIndices()[column]];
    }

    public MatrixEntry getEntryRaw (int line, int column) {
        return table[line][column];
    }
    /**
     * Gibt die Elemente in der Kopfzeile
     */
    public MatrixElement[] getElementsInCols () { return dsmInCols.getElements(); }

    public MatrixElement getElementInColumn(int col) {
        return dsmInCols.getElement(col);
    }

    /**
     * Gibt die Elemente in der Kopfspalte
     */
    public MatrixElement[] getElementsInLines () { return dsmInLines.getElements();   }

    public MatrixElement getElementInLine(int line) {
        return dsmInLines.getElement(line);
    }
    /**
     * Gibt die Anzahl der Spalten = Anzahl der Elemente in der Kopfzeile
     */
    public int getColumnCount ()
    {
        return dsmInCols.getDimension();
    }
    /**
     * Gibt die Anzahl der Zeilen = Anzahl der Elemente in der Kopfspalte
     */
    public int getLineCount()
    {
        return dsmInLines.getDimension();
    }

    /**
     * Übernimmt eine Referenz auf den Eintrag <code>table[line][column]</code>
     */
    public void setEntry (int line, int column, MatrixEntry entry)
    {
        //An solchen Stellen sollte man eigentlich eine Prüfung durchführen
        table[dsmInLines.getElementIndices()[line]][dsmInCols.getElementIndices()[column]] = entry;
    }

    /*public void setElementInLine (int line, MatrixElement element)
    {
        elementsInLines[line] = element;
    }
    public void setElementInColumn (int column, MatrixElement element)
    {
        elementsInCols[column] = element;
    }*/
    
    /**
     * Fügt eine neue Spalte ein, <code>element</code> wird in Spalte <code>col</code> in die Kopfzeile eingefügt
     * @param column Die Spaltenwerte, die zu <code>element</code> gehören.
     */
    /*public void updateInsertColumn (MatrixEntry[] column)
    {
        updateInsert();
        for (int i = 0; i < column.length; i++) {
            table[i][table[0].length-1] = column[i];
        }
    }*/
    /**
     * Fügt eine neue Zeile ein, <code>element</code> wird in Zeile <code>row</code> in die Kopfspalte eingefüg
     */
     /*public void updateInsertLine (MatrixEntry[] line)
    {
        updateInsert();
        for (int i = 0; i < line.length; i++) {
            table[table.length-1][0] = line[i];
        }
    }*/
    public void updateInsert ()
    {
        MatrixEntry[][] temp = new MatrixEntry[getLineCount()][getColumnCount()];
        for (int i = 0; i < table.length; ++i)
        {
            System.arraycopy(table[i], 0, temp[i], 0, table[i].length);
        }
        if (getLineCount() == table.length +1 ){
            for (int i = 0; i < getColumnCount(); i++) {
                temp[table.length][i] = new MatrixEntry(defRel);
            }
        }
        if (table.length > 0 && getColumnCount() == table[0].length +1 ){
            for (int i = 0; i < getLineCount(); i++) {
                temp[i][table[0].length] = new MatrixEntry(defRel);
            }
        }

        table = temp;
    }


    public void updateRemoveColumn (int rawcol)
    {
        if (rawcol >= table[0].length) return;
        MatrixEntry[][] temp = new MatrixEntry[getLineCount()][table[0].length-1];
        for (int i = 0; i < getLineCount(); i++){
            for (int j = 0; j < rawcol; j++) {
                temp[i][j] = table[i][j];
            }
            for (int j = rawcol + 1; j < table.length; j++) {
                temp[i][j-1] = table[i][j];
            }
        }
        table = temp;
    }

    public void updateRemoveLine (int rawline)
    {
        MatrixEntry[][] temp = new MatrixEntry[table.length-1][getColumnCount()];
        for (int i = 0; i < rawline; ++i)
        {
            System.out.println ("i = " + i);
            if (getColumnCount() >= 0) System.arraycopy(table[i], 0, temp[i], 0, getColumnCount());
        }
        for (int i = rawline+1; i < table.length; ++i)
        {
            if (getColumnCount() >= 0) System.arraycopy(table[i], 0, temp[i - 1], 0, getColumnCount());
        }
        table = temp;
    }
    

}
