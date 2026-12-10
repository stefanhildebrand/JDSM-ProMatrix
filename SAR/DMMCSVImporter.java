package SAR;

import Datastructure.*;


import java.util.*;
import Util.*;

/**
 * Beschreiben Sie hier die Klasse CSVImporter.
 * 
 * @author (Ihr Name) 
 * @version (eine Versionsnummer oder ein Datum)
 */
public class DMMCSVImporter
{
    private String separator; 
    private char[] separators;
    
    private DSM matrix;
    private MatrixElement[] elementsInLines;
    private MatrixElement[] elementsInColumns;
    private MatrixEntry[][] entries;
    private Person[] persons;
    
    public DMMCSVImporter ()
    {
        separator = Conf.getConf().getEntry("CSVseparators");
        separators = separator.toCharArray();
    }
    
    public DMM openMatrix  (String[] fileText)
    {
        elementsInColumns = openElementsInColumns (fileText[0]);
        elementsInLines = openElementsInLines (fileText);
        int lineCount = elementsInLines.length;
        int colCount = elementsInColumns.length;
        
        openEntries (fileText, lineCount, colCount);
        DMM dmm = new DMM (entries, null, null);
        
        return dmm;
    }
    
    private MatrixElement[] openElementsInColumns (String elementString)
    {
        String[] elementNames = new String[0];        
        for (int s = 0; s < separators.length; ++s)
        {
            elementNames = elementString.split ("" + separators[s]);
            if (elementNames.length > 1)
                    break;
        }
        MatrixElement[] elements = new MatrixElement[elementNames.length-1];
        for (int i = 1; i < elementNames.length; ++i)
        {
            elements[i-1] = new MatrixElement(null, elementNames[i], "", null, null);
        }
        return elements;
    }

    /**
     * fileText[0] wird übergangen!
     */
    private MatrixElement[] openElementsInLines (String[] fileText)
    {
        ArrayList <MatrixElement> elemsInLines = new ArrayList<MatrixElement>();
        for (int i = 1; i < fileText.length; ++i)
        {
            String[] lineContents = null;        
            for (int s = 0; s < separators.length; ++s)
            {
                lineContents = fileText[i].split ("" + separators[s]);
                if (lineContents.length > 1)
                    break;
            }
            elemsInLines.add (new MatrixElement(null, lineContents[0], "", null, null));
        }
        return elemsInLines.toArray (new MatrixElement[0]);
    }
    
    private MatrixEntry[][] openEntries (String[] fileContent, int lineCount, int colCount)
    {
        entries = new MatrixEntry[lineCount][colCount];
        for (int i = 1; i < lineCount+1; ++i)
        {
            String[] entriesLine = new String[0];
            for (int s = 0; s < separators.length; ++s)
            {
                entriesLine = SAR.csvSplit (fileContent[i], separators[s]);
                if (entriesLine.length > 1)
                    break;
            }
            
            for (int j = 1; j < colCount + 1; ++j)
            {
                String name = "";
                double value = 0;
                if (entriesLine[j].equals ("x") || entriesLine[j].equals ("X"))
                {
                    value = 1;
                }
                else if (!entriesLine[j].equals (""))
                {
                    value = Double.parseDouble (entriesLine[j]);
                }
                String description = "";
                Person responsible = null;
                String[] annotations = null;
                /*if (i == j)
                {
                    value = Conf.getConf().getDoubleEntry("maxRel");
                }*/
                entries[i-1][j-1] = new MatrixEntry(value, name, description, responsible, annotations);
            }
        }
        return entries;
    }
}
