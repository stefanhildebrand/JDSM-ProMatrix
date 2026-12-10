package SAR;

import Datastructure.*;


import Datastructure.DSMAlgo.DSMCluster;
import Util.*;

/**
 * Beschreiben Sie hier die Klasse CSVImporter.
 * 
 * @author (Ihr Name) 
 * @version (eine Versionsnummer oder ein Datum)
 */
public class CSVImporter
{
    private String separator; 
    private char[] separators; 
    
    int count;
    
    private DSM matrix;
    private MatrixElement[] elements;
    private MatrixEntry[][] entries;
    private int[] elementIndices;
    private Person[] persons;
    private DSMCluster[] clusters;
    
    
    public CSVImporter ()
    {
        separator = Conf.getConf().getEntry("CSVseparators");
        separators = separator.toCharArray();
    }
    
    public DSM openMatrix  (String[] fileText)
    {
        openElements (fileText[0]);
        openElementIndices (fileText[1]);
        openEntries (fileText);


        DSM matrix = new DSM(entries, elements, elementIndices);
        matrix.setClusters(clusters);
        
        return matrix;
    }

    private int[] openElementIndices (String elementIndicesString) {
        String[] elementIndicesStrings = new String[0];
        for (char c : separators) {
            elementIndicesStrings = elementIndicesString.split("" + c);
            if (elementIndicesStrings.length > 1)
                break;
        }
        int[] elementIndices = new int[elementIndicesStrings.length - 1];
        for (int i = 0; i < elementIndices.length; ++i)
        {
            elementIndices[i] = Integer.parseInt(elementIndicesStrings[i+1]);
        }
        return elementIndices;
    }

    private MatrixElement[] openElements (String elementString)
    {
        String[] elementNames = new String[0];
        for (char c : separators) {
            elementNames = elementString.split("" + c);
            if (elementNames.length > 1)
                break;
        }
        elements = new MatrixElement[elementNames.length-1];
        for (int i = 0; i < elements.length; ++i)
        {
            elements[i] = new MatrixElement(null, elementNames[i+1], "", null, null);
        }
        return elements;
    }

    private MatrixEntry[][] openEntries (String[] fileContent)
    {
        int startline = 1;
        count = fileContent.length-startline;
        entries = new MatrixEntry[count][count];
        for (int i = 0; i < count; ++i)
        {
            String[] entriesLine = new String[0];
            for (char c : separators) {
                entriesLine = SAR.csvSplit(fileContent[startline + i], c);
                if (entriesLine.length > 1)
                    break;
            }
            
            for (int j = 0; j < count; ++j)
            {
                String name = "";
                double value = 0;
                if (entriesLine[j+1].equals ("x") || entriesLine[j+1].equals ("X"))
                {
                    value = 1;
                }
                else if (!entriesLine[j + 1].isEmpty())
                {
                    value = Double.parseDouble (entriesLine[j+1]);
                }
                String description = "";
                Person responsible = null;
                String[] annotations = null;
                if (i == j)
                {
                    value = Conf.getConf().getDoubleEntry("maxRel");
                }
                entries[i][j] = new MatrixEntry(value, name, description, responsible, annotations);
            }
        }
        return entries;
    }
}
