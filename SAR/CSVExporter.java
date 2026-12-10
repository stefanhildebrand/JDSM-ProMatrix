package SAR;

import Datastructure.*;

import Util.*;

/**
 * Beschreiben Sie hier die Klasse CSVExporter.
 * 
 * @author Stefan Hildebrand
 * @version 0.4.4
 */
public class CSVExporter
{
    private final String separator = "" + Conf.getConf().getEntry("CSVseparators").charAt(0);

    public CSVExporter()
    {
        
    }
    
    public String[] getSaveString (DSM matrix)
    {
        int count = matrix.getDimension();
        
        MatrixElement[] elements = matrix.getElements();
        MatrixEntry[][] entries = matrix.getTableToDisplay();
        
        
        String[] elementNames = new String [count];
        for (int i = 0; i < elementNames.length; ++i)
        {
            elementNames[i] = elements[i].getName();
        }
        
        StringBuilder firstLineBuf = new StringBuilder();
        for (int i = 0; i < elementNames.length; ++i)
        {
            firstLineBuf.append (separator);
            firstLineBuf.append (elementNames[i]);
        }
        String firstLine = firstLineBuf.toString();
        
        
        String[] lines = new String[count+1];
        lines[0] = firstLine;
        for (int i = 0; i < lines.length-1; ++i)
        {
            StringBuilder Line = new StringBuilder();
            Line.append (elementNames[i]);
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
