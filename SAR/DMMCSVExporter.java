package SAR;

import Datastructure.*;

import Util.*;

/**
 * Beschreiben Sie hier die Klasse CSVExporter.
 * 
 * @author Stefan Hildebrand
 * @version 0.4.4
 */
public class DMMCSVExporter
{
    private final String separator = "" + Conf.getConf().getEntry("CSVseparators").charAt(0);

    public DMMCSVExporter()
    {
        
    }
    
    public String[] getSaveString (DMM dmm)
    {
        int lineCount = dmm.getLineCount();
        int columnCount = dmm.getColumnCount();
        
        MatrixElement[] ElementsInLines = dmm.getElementsInLines();
        MatrixElement[] ElementsInColumns = dmm.getElementsInCols();
        MatrixEntry[][] entries = dmm.getTable();
        
        String[] elementLineNames = new String [lineCount];
        for (int i = 0; i < lineCount; ++i)
        {
            elementLineNames[i] = ElementsInLines[i].getName();
        }
        String[] elementColNames = new String [columnCount];
        for (int i = 0; i < columnCount; ++i)
        {
            elementColNames[i] = ElementsInColumns[i].getName();
        }
        
        
        StringBuffer firstLineBuf = new StringBuffer();
        for (int i = 0; i < elementColNames.length; ++i)
        {
            firstLineBuf.append (separator);
            firstLineBuf.append (elementColNames[i]);
        }
        String firstLine = firstLineBuf.toString();
        
        
        String[] lines = new String[lineCount+1];
        lines[0] = firstLine;
        for (int i = 0; i < lines.length-1; ++i)
        {
            StringBuffer Line = new StringBuffer ();
            Line.append (elementLineNames[i]);
            for (int j = 0; j < entries[i].length; ++j)
            {
                Line.append (separator);
                Line.append (entries[i][j].getValue());
            }
            lines[i+1] = Line.toString();
        }
        
        return lines;
    }

}
